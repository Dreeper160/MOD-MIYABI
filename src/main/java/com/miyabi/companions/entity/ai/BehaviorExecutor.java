package com.miyabi.companions.entity.ai;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;

import com.miyabi.companions.entity.EntityCompanion;
import com.miyabi.companions.lifecycle.CompanionLifecycleHandler;
import com.miyabi.companions.lifecycle.HomeLocation;
import com.miyabi.companions.lifecycle.SimulationHandler;
import com.miyabi.companions.sim.behavior.BehaviorAction;
import com.miyabi.companions.sim.intent.ActiveIntent;
import com.miyabi.companions.sim.intent.IntentArbiter;
import com.miyabi.companions.sim.intent.IntentKind;

/**
 * Traduit l'intention courante en au plus une tâche active.
 *
 * <p>
 * L'exécuteur ne décide pas : il lit {@link IntentArbiter}, choisit l'action
 * ({@link BehaviorAction#forIntent}), installe la tâche correspondante et la met à jour. Une seule
 * tâche est active à la fois, ce qui rend les mutex triviaux et évite les conflits de pathfinding.
 * </p>
 *
 * <p>
 * Cycle d'une tâche : {@code shouldExecute()} (la tâche peut-elle démarrer ?), {@code startExecuting()},
 * puis chaque tick {@code continueExecuting()} / {@code updateTask()}, et enfin {@code resetTask()} au
 * remplacement ou à l'arrêt. C'est le contrat de {@link EntityAIBase}, réutilisé ici sans passer par
 * {@code EntityAITasks} — inutile pour une tâche unique, et plus facile à déboguer.
 * </p>
 *
 * <p>
 * Deux natures d'échec, deux traitements. Une tâche <b>installable plus tard</b> (suivre : gardien
 * trop proche) est retentée à chaque tick. Un ordre <b>à cible</b> (venir, rentrer) est armé une
 * seule fois puis devient terminal : sa cible ne se met pas à jour, et la retenter reviendrait à
 * relancer un calcul de chemin impossible à chaque tick.
 * </p>
 *
 * <p>
 * Côté serveur uniquement : {@link #tick()} sort immédiatement si le monde est distant. Aucune
 * référence client.
 * </p>
 */
public final class BehaviorExecutor {

    /**
     * Multiplicateur de vitesse transmis aux tâches, volontairement neutre (1,0).
     *
     * <p>
     * Il ne règle pas la vitesse : {@code EntityMoveHelper} le multiplie par l'attribut
     * {@code movementSpeed} de l'entité, fixé une seule fois par
     * {@code EntityCompanion#MOVE_SPEED} (0,35). Changer cette constante ne rendrait donc pas un
     * compagnon plus rapide, seulement plus rapide pour une entité dont l'attribut serait plus élevé.
     * </p>
     */
    private static final double WALK_SPEED = 1.0D;

    private final EntityCompanion companion;
    private final EntityAIFollowGuardian follow;
    private final EntityAIGoToPoint goToPoint;
    private final EntityAIStay stay;
    private final EntityAIWanderAroundAnchor wander;
    private final EntityAIFleeDanger flee;

    private EntityAIBase activeTask;
    private BehaviorAction activeAction = BehaviorAction.NONE;
    private IntentKind activeIntent;
    /** Numéro du dernier ordre pris en compte ; 0 pour une intention autonome ou un réflexe. */
    private long activeOrderSequence;
    /** Vrai quand l'ordre d'aller à un point est terminal : arrivé, cible absente ou abandon. */
    private boolean goToPointFinished;

    public BehaviorExecutor(EntityCompanion companion) {
        this.companion = companion;
        this.follow = new EntityAIFollowGuardian(companion, WALK_SPEED);
        this.goToPoint = new EntityAIGoToPoint(companion, WALK_SPEED);
        this.stay = new EntityAIStay(companion);
        this.wander = new EntityAIWanderAroundAnchor(companion, WALK_SPEED);
        this.flee = new EntityAIFleeDanger(
            companion,
            WALK_SPEED,
            () -> SimulationHandler.INSTANCE.dangerSnapshot(companion.getProfileUuid()),
            SimulationHandler.INSTANCE::currentTicks);
    }

    /** Appelé chaque tick serveur par l'entité. */
    public void tick() {
        if (this.companion.worldObj == null || this.companion.worldObj.isRemote) {
            return;
        }

        ActiveIntent current = currentActiveIntent();
        IntentKind intent = current == null ? null : current.getKind();
        long orderSequence = current == null ? 0L : current.getOrderSequence();
        BehaviorAction action = BehaviorAction.forIntent(intent);
        if (requiresRestart(
            this.activeAction,
            this.activeIntent,
            this.activeOrderSequence,
            action,
            intent,
            orderSequence)) {
            stopActive();
            this.activeAction = action;
            this.activeIntent = intent;
            this.activeOrderSequence = orderSequence;
            this.goToPointFinished = false;
            if (action == BehaviorAction.GO_TO_POINT) {
                armGoToPoint(intent);
            }
        }

        // Une installation peut échouer : gardien trop proche (suivre). L'échec ne doit pas être
        // définitif — on retente à chaque tick tant qu'aucune tâche n'est active. En revanche la
        // cible d'un « aller à un point » n'est jamais recalculée : elle est armée une seule fois,
        // puis l'ordre est terminal (arrivé, cible absente ou abandon), sinon un foyer injoignable
        // relancerait un calcul de chemin indéfiniment.
        if (shouldAttemptStart(action, this.activeTask != null, this.goToPointFinished)) {
            start(action, intent);
        }

        if (this.activeTask == null) {
            return;
        }
        if (!this.activeTask.continueExecuting()) {
            this.activeTask.resetTask();
            this.activeTask = null;
            if (action == BehaviorAction.GO_TO_POINT) {
                this.goToPointFinished = true;
            }
            return;
        }
        this.activeTask.updateTask();
    }

    /** Action en cours, pour le diagnostic. */
    public BehaviorAction getActiveAction() {
        return this.activeAction;
    }

    /** Vrai si une tâche est réellement installée (et pas seulement une intention). */
    public boolean isTaskActive() {
        return this.activeTask != null;
    }

    /**
     * Décide s'il faut réinstaller la tâche.
     *
     * <p>
     * Comparer la seule action ne suffit pas : {@code ORDER_COME} et {@code ORDER_GO_HOME} partagent
     * {@link BehaviorAction#GO_TO_POINT} mais n'ont pas la même cible. Sans la comparaison
     * d'intention, un ordre « venir » suivi d'un ordre « rentrer » laisserait la cible précédente en
     * place, et le compagnon continuerait vers le gardien au lieu du foyer.
     * </p>
     *
     * <p>
     * Le numéro d'ordre tranche le dernier cas : un ordre <b>identique réémis</b> (« viens » deux
     * fois de suite) doit redémarrer l'exécuteur, sinon l'état terminal du premier ordre avalerait
     * le second. L'arbitre attribue un numéro nouveau à chaque ordre accepté ; les intentions
     * autonomes et les réflexes gardent 0.
     * </p>
     *
     * <p>
     * Méthode pure, extraite pour être testable sans monde ni entité.
     * </p>
     */
    static boolean requiresRestart(BehaviorAction currentAction, IntentKind currentIntent, long currentOrderSequence,
        BehaviorAction nextAction, IntentKind nextIntent, long nextOrderSequence) {
        return currentAction != nextAction || currentIntent != nextIntent || currentOrderSequence != nextOrderSequence;
    }

    /**
     * Vrai s'il faut tenter d'installer une tâche maintenant.
     *
     * <p>
     * Condition volontairement minimale : aucune tâche active, et une action à jouer. La tentative
     * peut échouer (la tâche elle-même décide via {@code shouldExecute()}), auquel cas elle sera
     * refaite au tick suivant. C'est ce qui rend l'ordre « suivre » effectif dès que le gardien
     * s'éloigne, même s'il était trop proche au moment de l'ordre.
     * </p>
     */
    static boolean shouldAttemptStart(BehaviorAction action, boolean hasActiveTask, boolean goToPointFinished) {
        if (hasActiveTask || action == BehaviorAction.NONE) {
            return false;
        }
        return action != BehaviorAction.GO_TO_POINT || !goToPointFinished;
    }

    private ActiveIntent currentActiveIntent() {
        return IntentArbiter.INSTANCE.current(this.companion.getProfileUuid());
    }

    private void start(BehaviorAction action, IntentKind intent) {
        switch (action) {
            case FOLLOW:
                this.activeTask = this.follow;
                break;
            case STAY:
                this.activeTask = this.stay;
                break;
            case WANDER:
                this.activeTask = this.wander;
                break;
            case FLEE:
                this.activeTask = this.flee;
                break;
            case GO_TO_POINT:
                // La cible a été armée au changement d'intention ; ici on n'installe que si elle
                // existe encore (resetTask l'efface après une arrivée ou un abandon).
                this.activeTask = this.goToPoint.hasTarget() ? this.goToPoint : null;
                break;
            default:
                this.activeTask = null;
                return;
        }

        if (this.activeTask == null) {
            return;
        }
        if (!this.activeTask.shouldExecute()) {
            this.activeTask.resetTask();
            this.activeTask = null;
            return;
        }
        this.activeTask.startExecuting();
    }

    private void stopActive() {
        if (this.activeTask != null) {
            this.activeTask.resetTask();
            this.activeTask = null;
        }
        this.goToPoint.clearTarget();
    }

    /**
     * Arme la cible de l'ordre « aller à un point », une seule fois par intention.
     *
     * <p>
     * Trois issues, toutes terminales jusqu'au prochain ordre : cible résolue et tâche jouable, cible
     * résolue mais déjà atteinte (rien à faire), ou cible absente (gardien introuvable, foyer dans
     * une autre dimension, stockage inactif). Aucune n'est retentée : une cible ne se met pas à jour
     * toute seule, et réessayer un calcul de chemin impossible coûterait cher sans jamais aboutir.
     * </p>
     */
    private void armGoToPoint(IntentKind intent) {
        if (!prepareGoToPoint(intent) || !this.goToPoint.shouldExecute()) {
            this.goToPointFinished = true;
        }
    }

    /**
     * Résout la cible de l'ordre « aller à un point ».
     *
     * <p>
     * {@code COME} vise la position actuelle du gardien ; {@code GO_HOME} vise le foyer du profil,
     * lu <b>via le cycle de vie</b> ({@link CompanionLifecycleHandler#findHome}), jamais dans les
     * données du monde directement. Un foyer dans une autre dimension, ou un stockage inactif,
     * échoue proprement : la tâche n'est pas installée, l'intention reste visible mais rien ne se
     * déplace.
     * </p>
     */
    private boolean prepareGoToPoint(IntentKind intent) {
        if (intent == null) {
            return false;
        }
        if (intent == IntentKind.ORDER_COME) {
            EntityPlayer guardian = guardian();
            if (guardian == null) {
                return false;
            }
            this.goToPoint.setTarget(floor(guardian.posX), floor(guardian.posY), floor(guardian.posZ));
            return true;
        }
        if (intent != IntentKind.ORDER_GO_HOME) {
            return false;
        }

        HomeLocation home = CompanionLifecycleHandler.INSTANCE
            .findHome(this.companion.getProfileUuid(), this.companion.dimension);
        if (home == null) {
            return false;
        }
        this.goToPoint.setTarget(home.getX(), home.getY(), home.getZ());
        return true;
    }

    private EntityPlayer guardian() {
        if (this.companion.getOwnerUuid() == null || this.companion.worldObj == null) {
            return null;
        }
        // func_152378_a = getPlayerEntityByUUID, non mappé dans cette distribution.
        EntityPlayer player = this.companion.worldObj.func_152378_a(this.companion.getOwnerUuid());
        if (player == null || player.dimension != this.companion.dimension) {
            return null;
        }
        return player;
    }

    private static int floor(double value) {
        int truncated = (int) value;
        return value < truncated ? truncated - 1 : truncated;
    }
}
