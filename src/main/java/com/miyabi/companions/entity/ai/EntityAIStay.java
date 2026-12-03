package com.miyabi.companions.entity.ai;

import net.minecraft.entity.ai.EntityAIBase;

import com.miyabi.companions.entity.EntityCompanion;

/**
 * Reste sur place : aucun déplacement, aucun pathfinding.
 *
 * <p>
 * La tâche ne fait qu'une chose : annuler le chemin en cours. C'est volontaire — toute tentative de
 * bloquer la position par la force (remise à zéro de {@code motionX}/{@code motionZ}, téléportation)
 * entrerait en conflit avec la physique et créerait des saccades. Un mobilier immobile n'a pas besoin
 * d'être poussé pour rester immobile.
 * </p>
 *
 * <p>
 * {@link #shouldExecute()} renvoie toujours vrai : c'est l'exécuteur qui décide <b>quand</b>
 * l'installer, en fonction de l'intention courante.
 * </p>
 */
public class EntityAIStay extends EntityAIBase {

    private final EntityCompanion companion;

    public EntityAIStay(EntityCompanion companion) {
        this.companion = companion;
        setMutexBits(1); // MOVE
    }

    @Override
    public boolean shouldExecute() {
        return true;
    }

    @Override
    public boolean continueExecuting() {
        return true;
    }

    @Override
    public void startExecuting() {
        this.companion.getNavigator()
            .clearPathEntity();
    }

    @Override
    public void updateTask() {
        // Un chemin peut avoir été posé par une autre source (commande de debug, future tâche) :
        // on le retire sans toucher à la position.
        if (!this.companion.getNavigator()
            .noPath()) {
            this.companion.getNavigator()
                .clearPathEntity();
        }
    }

    @Override
    public void resetTask() {
        this.companion.getNavigator()
            .clearPathEntity();
    }
}
