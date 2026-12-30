package com.mysticscrolls.client.gui;

import java.io.IOException;

import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.client.ClientState;
import com.mysticscrolls.network.Network;
import com.mysticscrolls.network.PacketAction;
import com.mysticscrolls.power.Power;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

public class GuiPowers extends GuiScreen {

    private static final ResourceLocation TEX_BG        = new ResourceLocation(MysticScrolls.MODID, "textures/gui/grimoire_bg.png");
    private static final ResourceLocation TEX_LIGHTNING = new ResourceLocation(MysticScrolls.MODID, "textures/gui/card_lightning.png");
    private static final ResourceLocation TEX_VOID      = new ResourceLocation(MysticScrolls.MODID, "textures/gui/card_void.png");
    private static final ResourceLocation TEX_INFECTION = new ResourceLocation(MysticScrolls.MODID, "textures/gui/card_infection.png");

    private int openTicks = 0;

    private static class Card {
        final Power power;
        final ResourceLocation texture;
        final String title;
        final String subtitle;
        final int accent;
        final int accentSoft;

        Card(Power power, ResourceLocation texture, String title, String subtitle, int accent, int accentSoft) {
            this.power = power;
            this.texture = texture;
            this.title = title;
            this.subtitle = subtitle;
            this.accent = accent;
            this.accentSoft = accentSoft;
        }
    }

    private final Card[] cards = new Card[] {
        new Card(Power.LIGHTNING, TEX_LIGHTNING, "FOUDRE",    "Sceau de tempete", 0xFF38BDF8, 0xFFBAE6FD),
        new Card(Power.VOID,      TEX_VOID,      "VIDE",      "Sceau du neant",   0xFFA855F7, 0xFFE9D5FF),
        new Card(Power.INFECTION, TEX_INFECTION, "INFECTION", "Sceau d'ombre",    0xFFEF4444, 0xFFFCA5A5)
    };

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        openTicks++;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        float time = openTicks + partialTicks;
        drawGradientRect(0, 0, this.width, this.height, 0xCC06040D, 0xEE0D0718);

        int panelW = 384;
        int panelH = 216;
        int px = (this.width - panelW) / 2;
        int py = (this.height - panelH) / 2;

        // Fond du grimoire (texture PNG)
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        this.mc.getTextureManager().bindTexture(TEX_BG);
        Gui.drawModalRectWithCustomSizedTexture(px, py, 0, 0, panelW, panelH, panelW, panelH);

        // Titre sans accent majuscule pour eviter le basculement Unicode petit de MC 1.12.2
        this.drawCenteredString(this.fontRenderer, "GRIMOIRE DES POUVOIRS", this.width / 2, py + 15, 0xFFF5D0FE);
        this.drawCenteredString(this.fontRenderer, "Choisis le sceau a lier a ton ame", this.width / 2, py + 29, 0xFF94A3B8);

        int gap = 14;
        int cardW = 102;
        int cardH = 126;
        int startX = px + (panelW - (cardW * 3 + gap * 2)) / 2;
        int cardY = py + 58;

        for (int i = 0; i < cards.length; i++) {
            Card card = cards[i];
            int cx = startX + i * (cardW + gap);
            boolean hovered = mouseX >= cx && mouseX <= cx + cardW && mouseY >= cardY && mouseY <= cardY + cardH;
            boolean active = (ClientState.active == card.power.getId());
            int cy = cardY + (hovered ? -4 : 0);

            if (hovered || active) {
                int glowA = (int) ((0.35F + 0.15F * Math.sin(time * 0.16F + i)) * 255.0F);
                drawRect(cx - 2, cy - 2, cx + cardW + 2, cy + cardH + 2, (glowA << 24) | (card.accent & 0x00FFFFFF));
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.getTextureManager().bindTexture(card.texture);
            Gui.drawModalRectWithCustomSizedTexture(cx, cy, 0, 0, cardW, cardH, cardW, cardH);

            int ex = cx + cardW / 2;
            this.drawCenteredString(this.fontRenderer, card.title, ex, cy + 78, card.accentSoft);
            this.drawCenteredString(this.fontRenderer, card.subtitle, ex, cy + 90, 0xFFCBD5E1);

            if (active) {
                drawRect(ex - 24, cy - 6, ex + 24, cy + 4, 0xEE18080D);
                drawRect(ex - 24, cy - 6, ex + 24, cy - 5, card.accentSoft);
                this.drawCenteredString(this.fontRenderer, "ACTIF", ex, cy - 5, card.accentSoft);
            } else if (hovered) {
                this.drawCenteredString(this.fontRenderer, "EVEILLER", ex, cy + cardH - 13, 0xFFFFFFFF);
            }
        }

        this.drawCenteredString(this.fontRenderer, "[Echap] Fermer   |   [Alt + Molette] Sorts rapides", this.width / 2, py + panelH - 18, 0xFF94A3B8);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0) {
            int panelW = 384;
            int panelH = 216;
            int px = (this.width - panelW) / 2;
            int py = (this.height - panelH) / 2;
            int gap = 14;
            int cardW = 102;
            int cardH = 126;
            int startX = px + (panelW - (cardW * 3 + gap * 2)) / 2;
            int cardY = py + 58;

            for (int i = 0; i < cards.length; i++) {
                int cx = startX + i * (cardW + gap);
                if (mouseX >= cx && mouseX <= cx + cardW && mouseY >= cardY && mouseY <= cardY + cardH) {
                    Power chosen = cards[i].power;
                    Network.CHANNEL.sendToServer(new PacketAction(PacketAction.SELECT, chosen.getId()));
                    ClientState.triggerLearnAnimation(chosen.getId());
                    this.mc.displayGuiScreen(null);
                    return;
                }
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }
}
