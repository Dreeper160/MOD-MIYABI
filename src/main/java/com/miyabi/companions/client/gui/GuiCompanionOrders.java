package com.miyabi.companions.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Mouse;

import com.miyabi.companions.client.state.ClientCommandFeedback;
import com.miyabi.companions.client.state.ClientIdentity;
import com.miyabi.companions.entity.EntityCompanion;
import com.miyabi.companions.network.AckCode;
import com.miyabi.companions.network.CompanionCommandType;
import com.miyabi.companions.network.CompanionNetwork;
import com.miyabi.companions.network.MessageCompanionCommand;

/**
 * Liste des compagnons chargés et des six ordres disponibles.
 *
 * <p>
 * La liste est une vue, pas une source de vérité : elle ne montre que les entités déjà connues du
 * client (donc chargées et à portée de suivi). Le serveur reste seul juge — un ordre peut être
 * refusé même si le compagnon est affiché, et le motif arrive par {@link ClientCommandFeedback}.
 * </p>
 *
 * <p>
 * Aucun état du monde n'est modifié ici : chaque clic envoie un paquet. C'est la règle du client
 * passif (architecture serveur autoritative). Seul l'affichage local est tenu à jour : la demande
 * envoyée, puis la réponse du serveur.
 * </p>
 */
public class GuiCompanionOrders extends GuiScreen {

    private static final int ENTRY_HEIGHT = 22;
    private static final int LIST_WIDTH = 168;
    private static final int ORDER_BUTTON_WIDTH = 108;
    private static final int CLOSE_BUTTON_ID = 100;
    private static final int REFRESH_INTERVAL_TICKS = 20;
    private static final int SCROLLBAR_WIDTH = 4;

    /** Au-delà, l'absence de réponse est affichée comme telle au lieu d'une attente sans fin. */
    private static final long ACK_TIMEOUT_MILLIS = 5000L;

    private static final CompanionCommandType[] ORDERS = { CompanionCommandType.FOLLOW, CompanionCommandType.STAY,
        CompanionCommandType.COME, CompanionCommandType.GO_HOME, CompanionCommandType.REST,
        CompanionCommandType.WANDER };

    private final List<EntityCompanion> companions = new ArrayList<>();

    private UUID selectedProfile;

    /** Demande envoyée dont la réponse n'est pas encore arrivée. */
    private CompanionCommandType pendingType;
    private UUID pendingProfileUuid;
    private long pendingSinceMillis;

    /** Repère du dernier acquittement déjà examiné : chacun n'est lu qu'une fois. */
    private int seenAckCount;
    private long seenAckMillis;

    /** Dernière réponse du serveur, telle quelle : type lu dans le paquet, code reçu. */
    private CompanionCommandType replyType;
    private AckCode replyCode;

    private int refreshTicks;

    /** Rang de la première ligne affichée ; la liste défile au-delà de la hauteur visible. */
    private int scrollIndex;
    private int visibleRows = 1;

    private int panelLeft;
    private int panelRight;
    private int listLeft;
    private int listTop;
    private int listBottom;

    private GuiButton[] orderButtons = new GuiButton[0];

    @Override
    public void initGui() {
        this.buttonList.clear();

        int panelWidth = Math.min(352, this.width - 20);
        this.panelLeft = (this.width - panelWidth) / 2;
        this.panelRight = this.panelLeft + panelWidth;
        this.listLeft = this.panelLeft + 8;
        this.listTop = 52;
        // Le pied de page et le bouton Fermer occupent le bas : la liste s'arrête au-dessus.
        this.listBottom = this.height - 58;
        this.visibleRows = Math.max(1, (this.listBottom - this.listTop) / ENTRY_HEIGHT);
        this.scrollIndex = 0;

        this.refreshCompanions();

        int buttonX = this.panelRight - ORDER_BUTTON_WIDTH - 8;
        int buttonY = this.listTop;
        this.orderButtons = new GuiButton[ORDERS.length];
        for (int i = 0; i < ORDERS.length; i++) {
            GuiButton button = new GuiButton(
                i,
                buttonX,
                buttonY + i * 24,
                ORDER_BUTTON_WIDTH,
                20,
                StatCollector.translateToLocal(orderKey(ORDERS[i])));
            this.buttonList.add(button);
            this.orderButtons[i] = button;
        }

        this.buttonList.add(
            new GuiButton(
                CLOSE_BUTTON_ID,
                this.width / 2 - 50,
                this.height - 32,
                100,
                20,
                StatCollector.translateToLocal("gui.done")));
        this.updateButtons();
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (++this.refreshTicks < REFRESH_INTERVAL_TICKS) {
            return;
        }
        this.refreshTicks = 0;
        this.refreshCompanions();
        this.updateButtons();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // Avant tout dessin : le pied de page doit refléter l'acquittement déjà reçu.
        this.syncAck();

        this.drawDefaultBackground();
        drawRect(this.panelLeft - 4, 20, this.panelRight + 4, this.height - 40, 0xB0000000);
        this.drawCenteredString(
            this.fontRendererObj,
            StatCollector.translateToLocal("miyabi.gui.title"),
            this.width / 2,
            26,
            0xFFFFFF);

        if (this.companions.isEmpty()) {
            this.fontRendererObj
                .drawString(StatCollector.translateToLocal("miyabi.gui.empty"), this.listLeft, this.listTop, 0xA0A0A0);
        } else {
            this.drawCompanions();
            this.drawScrollBar();
        }

        // Aucune troncature ici : chaque variante est bornée par les fichiers de langue (motif et
        // nom d'ordre appartiennent à des ensembles fermés) et tient dans la largeur minimale du
        // panneau. Une variante plus longue doit repasser par la mesure de statusLine().
        this.fontRendererObj.drawString(this.statusLine(), this.panelLeft + 6, this.height - 52, 0xB0B0B0);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawCompanions() {
        EntityPlayer player = this.mc.thePlayer;
        int last = Math.min(this.companions.size(), this.scrollIndex + this.visibleRows);
        for (int i = this.scrollIndex; i < last; i++) {
            EntityCompanion companion = this.companions.get(i);
            int y = this.listTop + (i - this.scrollIndex) * ENTRY_HEIGHT;
            boolean selected = companion.getProfileUuid()
                .equals(this.selectedProfile);
            if (selected) {
                drawRect(this.listLeft - 2, y - 3, this.listLeft + LIST_WIDTH, y + 16, 0x60FFFFFF);
            }
            this.fontRendererObj
                .drawStringWithShadow(nickname(companion), this.listLeft, y, selected ? 0xFFFF80 : 0xE0E0E0);
            this.fontRendererObj
                .drawString(
                    StatCollector.translateToLocalFormatted(
                        "miyabi.gui.distance",
                        player == null ? "?"
                            : String.valueOf((int) Math.sqrt(companion.getDistanceSqToEntity(player)))),
                    this.listLeft,
                    y + 9,
                    0x909090);
        }
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getDWheel();
        if (wheel != 0) {
            // Molette vers le haut = on remonte la liste ; clampScroll borne le reste.
            this.scrollBy(wheel > 0 ? -1 : 1);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0 && this.selectAt(mouseX, mouseY)) {
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == CLOSE_BUTTON_ID) {
            this.mc.displayGuiScreen(null);
            return;
        }
        if (button.id < 0 || button.id >= ORDERS.length) {
            return;
        }
        EntityCompanion companion = this.selected();
        if (companion == null) {
            return;
        }
        CompanionCommandType type = ORDERS[button.id];
        UUID profileUuid = companion.getProfileUuid();
        CompanionNetwork.sendCommand(new MessageCompanionCommand(profileUuid, type));
        // On ne prétend pas que l'ordre est accepté : on retient la demande envoyée, et le pied de
        // page attend une réponse qui lui corresponde. Seul le serveur sait ce qui s'est passé.
        this.pendingType = type;
        this.pendingProfileUuid = profileUuid;
        this.pendingSinceMillis = System.currentTimeMillis();
    }

    @Override
    public boolean doesGuiPauseGame() {
        // Comme l'inventaire : le monde continue, sinon une GUI ouverte gèlerait un serveur solo.
        return false;
    }

    /** Sélectionne la ligne sous le curseur ; vrai si la liste a consommé le clic. */
    private boolean selectAt(int mouseX, int mouseY) {
        if (mouseX < this.listLeft - 2 || mouseX > this.listLeft + LIST_WIDTH) {
            return false;
        }
        if (mouseY < this.listTop - 3 || mouseY >= this.listBottom) {
            return false;
        }
        int row = (mouseY - (this.listTop - 3)) / ENTRY_HEIGHT;
        // La marge sous la dernière ligne ne doit pas sélectionner une ligne non affichée.
        if (row >= this.visibleRows) {
            return false;
        }
        int index = this.scrollIndex + row;
        if (index >= this.companions.size()) {
            return false;
        }
        this.selectedProfile = this.companions.get(index)
            .getProfileUuid();
        this.updateButtons();
        return true;
    }

    /** Recharge la liste depuis les entités connues du client, en conservant la sélection. */
    private void refreshCompanions() {
        UUID previous = this.selectedProfile;
        this.companions.clear();
        EntityPlayer player = this.mc == null ? null : this.mc.thePlayer;
        if (player != null && this.mc.theWorld != null) {
            // L'UUID de la session cliente n'est pas celui des profils sur un serveur en mode
            // hors-ligne : on filtre sur celui que le serveur a annoncé, avec repli local (A16).
            UUID ownerUuid = ClientIdentity.INSTANCE.effectiveOwnerUuid(player.getUniqueID());
            for (Object element : this.mc.theWorld.loadedEntityList) {
                if (!(element instanceof EntityCompanion)) {
                    continue;
                }
                EntityCompanion companion = (EntityCompanion) element;
                if (companion.isDead || !companion.isEntityAlive()) {
                    continue;
                }
                if (!ownerUuid.equals(companion.getOwnerUuid())) {
                    continue;
                }
                this.companions.add(companion);
            }
        }
        // La sélection survit au rafraîchissement ; sinon on retombe sur la première ligne.
        this.selectedProfile = this.find(previous) != null ? previous : this.firstProfile();
        this.clampScroll();
    }

    private EntityCompanion find(UUID profileUuid) {
        if (profileUuid == null) {
            return null;
        }
        for (EntityCompanion companion : this.companions) {
            if (profileUuid.equals(companion.getProfileUuid())) {
                return companion;
            }
        }
        return null;
    }

    private UUID firstProfile() {
        return this.companions.isEmpty() ? null
            : this.companions.get(0)
                .getProfileUuid();
    }

    private EntityCompanion selected() {
        return this.find(this.selectedProfile);
    }

    private void updateButtons() {
        boolean enabled = this.selected() != null;
        for (GuiButton button : this.orderButtons) {
            button.enabled = enabled;
        }
    }

    private void scrollBy(int rows) {
        this.scrollIndex += rows;
        this.clampScroll();
    }

    /** Nombre de lignes au-delà desquelles on ne peut plus descendre. */
    private int maxScroll() {
        return Math.max(0, this.companions.size() - this.visibleRows);
    }

    private void clampScroll() {
        this.scrollIndex = Math.max(0, Math.min(this.scrollIndex, this.maxScroll()));
    }

    /** Barre de défilement discrète, affichée seulement si la liste déborde. */
    private void drawScrollBar() {
        int max = this.maxScroll();
        if (max <= 0) {
            return;
        }
        int trackTop = this.listTop;
        int trackHeight = this.visibleRows * ENTRY_HEIGHT;
        int x = this.listLeft + LIST_WIDTH + 4;
        drawRect(x, trackTop, x + SCROLLBAR_WIDTH, trackTop + trackHeight, 0x40000000);
        int thumbHeight = Math.max(12, trackHeight * this.visibleRows / this.companions.size());
        int thumbTop = trackTop + (trackHeight - thumbHeight) * this.scrollIndex / max;
        drawRect(x, thumbTop, x + SCROLLBAR_WIDTH, thumbTop + thumbHeight, 0xA0FFFFFF);
    }

    /**
     * Lit l'acquittement le plus récent, une seule fois.
     *
     * <p>
     * Une réponse ne clôt l'attente que si elle désigne <b>le même compagnon et le même ordre</b>
     * que la demande retenue, et qu'elle est postérieure à celle-ci. Sinon elle est seulement
     * conservée pour l'affichage : la réponse d'un autre ordre ne doit pas être présentée comme
     * celle de la demande en cours.
     * </p>
     */
    private void syncAck() {
        ClientCommandFeedback feedback = ClientCommandFeedback.INSTANCE;
        long receivedAt = feedback.getLastUpdateMillis();
        int receivedCount = feedback.getReceivedCount();
        if (receivedAt == 0L) {
            return;
        }
        // Le compteur repart à zéro à la déconnexion : l'horodatage seul, ou le compteur seul,
        // ignorerait donc soit deux acquittements de la même milliseconde, soit la reconnexion.
        if (receivedAt <= this.seenAckMillis && receivedCount <= this.seenAckCount) {
            return;
        }
        this.seenAckMillis = receivedAt;
        this.seenAckCount = receivedCount;
        this.replyType = CompanionCommandType.fromId(feedback.getLastCommandId());
        this.replyCode = feedback.getLastCode();

        if (this.pendingType != null && this.pendingSinceMillis <= receivedAt
            && this.pendingType == this.replyType
            && this.pendingProfileUuid != null
            && this.pendingProfileUuid.equals(feedback.getLastProfileUuid())) {
            this.pendingType = null;
            this.pendingProfileUuid = null;
        }
    }

    /** Largeur utile du pied de page, à l'intérieur du panneau. */
    private int footerWidth() {
        return this.panelRight - this.panelLeft - 12;
    }

    /**
     * Pied de page : la demande en attente, ou la réponse du serveur, jamais une supposition.
     *
     * <p>
     * Trois cas seulement : demande sans réponse correspondante (« en attente »), demande sans
     * réponse après {@link #ACK_TIMEOUT_MILLIS} (le dire clairement), sinon la dernière réponse
     * reçue — son type venant du paquet, jamais de la sélection courante.
     * </p>
     */
    private String statusLine() {
        if (this.pendingType != null) {
            if (System.currentTimeMillis() - this.pendingSinceMillis <= ACK_TIMEOUT_MILLIS) {
                return StatCollector.translateToLocalFormatted("miyabi.gui.pending", orderName(this.pendingType));
            }
            return StatCollector.translateToLocalFormatted("miyabi.gui.timeout", orderName(this.pendingType));
        }
        if (this.replyCode == null) {
            return StatCollector.translateToLocal("miyabi.gui.no_ack");
        }
        String codeLabel = StatCollector.translateToLocal("miyabi.ack." + this.replyCode.name());
        if (this.replyType == null) {
            // Identifiant d'ordre inconnu du client : le code seul reste honnête.
            return StatCollector.translateToLocalFormatted("miyabi.gui.ack_code", codeLabel);
        }
        String full = StatCollector.translateToLocalFormatted("miyabi.gui.ack", orderName(this.replyType), codeLabel);
        if (this.fontRendererObj.getStringWidth(full) <= this.footerWidth()) {
            return full;
        }
        // Un refus verbeux ne doit pas déborder : le motif (fin de ligne) prime sur le nom de l'ordre.
        // Cette variante est la plus longue possible du pied de page (motif fermé, 48 caractères au
        // plus en français) : elle tient dans la largeur minimale du panneau, d'où l'absence de
        // troncature à l'affichage.
        return StatCollector.translateToLocalFormatted("miyabi.gui.ack_code", codeLabel);
    }

    private String nickname(EntityCompanion companion) {
        String custom = companion.getCustomNameTag();
        if (custom != null && !custom.isEmpty()) {
            return custom;
        }
        return StatCollector.translateToLocal("entity.miyabicompanions.MiyabiCompanion.name") + " #"
            + companion.getEntityId();
    }

    private static String orderName(CompanionCommandType type) {
        return type == null ? "" : StatCollector.translateToLocal(orderKey(type));
    }

    private static String orderKey(CompanionCommandType type) {
        return "miyabi.order." + type.name()
            .toLowerCase(Locale.ROOT);
    }
}
