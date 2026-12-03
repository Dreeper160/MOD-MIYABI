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
 * Aucun état n'est modifié ici : chaque clic envoie un paquet. C'est la règle du client passif
 * (architecture serveur autoritative).
 * </p>
 */
public class GuiCompanionOrders extends GuiScreen {

    private static final int ENTRY_HEIGHT = 22;
    private static final int LIST_WIDTH = 168;
    private static final int ORDER_BUTTON_WIDTH = 108;
    private static final int CLOSE_BUTTON_ID = 100;
    private static final int REFRESH_INTERVAL_TICKS = 20;
    private static final int SCROLLBAR_WIDTH = 4;

    private static final CompanionCommandType[] ORDERS = { CompanionCommandType.FOLLOW, CompanionCommandType.STAY,
        CompanionCommandType.COME, CompanionCommandType.GO_HOME, CompanionCommandType.REST,
        CompanionCommandType.WANDER };

    private final List<EntityCompanion> companions = new ArrayList<>();

    private UUID selectedProfile;
    private CompanionCommandType sentType;
    private long sentAtMillis;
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
                this.fontRendererObj.drawString(
                    StatCollector.translateToLocalFormatted(
                        "miyabi.gui.distance",
                        player == null ? "?"
                            : String.valueOf((int) Math.sqrt(companion.getDistanceSqToEntity(player)))),
                    this.listLeft,
                    y + 9,
                    0x909090);
            }
            this.drawScrollBar();
        }

        this.fontRendererObj.drawString(this.statusLine(), this.panelLeft + 6, this.height - 52, 0xB0B0B0);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getDWheel();
        if (wheel == 0) {
            return;
        }
        // Molette vers le haut = on remonte la liste.
        this.scrollBy(wheel > 0 ? -1 : 1);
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
        CompanionNetwork.sendCommand(new MessageCompanionCommand(companion.getProfileUuid(), type));
        // On ne prétend pas que l'ordre est accepté : on note l'instant de l'envoi et le pied de page
        // attend l'acquittement. Seul le serveur sait ce qui s'est réellement passé.
        this.sentType = type;
        this.sentAtMillis = System.currentTimeMillis();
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
        if (mouseY < this.listTop - 3 || mouseY > this.listBottom) {
            return false;
        }
        int row = (mouseY - (this.listTop - 3)) / ENTRY_HEIGHT;
        int index = this.scrollIndex + row;
        if (index < 0 || index >= this.companions.size()) {
            return false;
        }
        this.selectedProfile = this.companions.get(index)
            .getProfileUuid();
        this.updateButtons();
        return true;
    }

    /** Recharge la liste depuis les entités connues du client, en conservant la sélection. */
    private void refreshCompanions() {
        UUID keep = this.selectedProfile;
        this.companions.clear();
        EntityPlayer player = this.mc == null ? null : this.mc.thePlayer;
        if (player != null && this.mc.theWorld != null) {
            for (Object element : this.mc.theWorld.loadedEntityList) {
                if (!(element instanceof EntityCompanion)) {
                    continue;
                }
                EntityCompanion companion = (EntityCompanion) element;
                if (companion.isDead || !companion.isEntityAlive()) {
                    continue;
                }
                if (!player.getUniqueID()
                    .equals(companion.getOwnerUuid())) {
                    continue;
                }
                this.companions.add(companion);
            }
        }
        this.selectedProfile = null;
        if (keep != null) {
            for (EntityCompanion companion : this.companions) {
                if (keep.equals(companion.getProfileUuid())) {
                    this.selectedProfile = keep;
                    break;
                }
            }
        }
        if (this.selectedProfile == null && !this.companions.isEmpty()) {
            this.selectedProfile = this.companions.get(0)
                .getProfileUuid();
        }
        this.clampScroll();
    }

    private EntityCompanion selected() {
        if (this.selectedProfile == null) {
            return null;
        }
        for (EntityCompanion companion : this.companions) {
            if (this.selectedProfile.equals(companion.getProfileUuid())) {
                return companion;
            }
        }
        return null;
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

    /** Borne le défilement à la liste réelle : une ligne sélectionnée doit rester atteignable. */
    private void clampScroll() {
        int max = Math.max(0, this.companions.size() - this.visibleRows);
        if (this.scrollIndex > max) {
            this.scrollIndex = max;
        }
        if (this.scrollIndex < 0) {
            this.scrollIndex = 0;
        }
    }

    /** Barre de défilement discrète, affichée seulement si la liste déborde. */
    private void drawScrollBar() {
        int max = Math.max(0, this.companions.size() - this.visibleRows);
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
     * Pied de page : l'acquittement du serveur, jamais une supposition.
     *
     * <p>
     * Après un envoi, la ligne annonce l'attente tant qu'aucun acquittement postérieur à cet envoi
     * n'est arrivé. Dès qu'il arrive, c'est son code — et le type d'ordre acquitté — qui s'affichent.
     * </p>
     */
    private String statusLine() {
        ClientCommandFeedback feedback = ClientCommandFeedback.INSTANCE;
        long ackMillis = feedback.getLastUpdateMillis();
        if (this.sentAtMillis > 0L && ackMillis < this.sentAtMillis) {
            return StatCollector.translateToLocalFormatted("miyabi.gui.pending", orderName(this.sentType));
        }
        if (ackMillis == 0L) {
            return StatCollector.translateToLocal("miyabi.gui.no_ack");
        }
        AckCode code = feedback.getLastCode();
        String codeLabel = StatCollector.translateToLocal("miyabi.ack." + code.name());
        CompanionCommandType replied = CompanionCommandType.fromId(feedback.getLastCommandId());
        if (replied == null) {
            return StatCollector.translateToLocalFormatted("miyabi.gui.ack_code", codeLabel);
        }
        return StatCollector.translateToLocalFormatted("miyabi.gui.ack", orderName(replied), codeLabel);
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
