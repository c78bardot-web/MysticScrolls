package com.mysticscrolls.client;

import java.io.IOException;
import org.lwjgl.opengl.GL11;
import com.mysticscrolls.Power;
import com.mysticscrolls.network.Network;
import com.mysticscrolls.network.PacketAction;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;

public class GuiPowers extends GuiScreen {

    private int openTicks = 0;

    private static class Card {
        final Power power;
        final String title;
        final String subtitle;
        final String desc;
        final int accent;
        final int accentSoft;
        final int bgDark;

        Card(Power power, String title, String subtitle, String desc, int accent, int accentSoft, int bgDark) {
            this.power = power;
            this.title = title;
            this.subtitle = subtitle;
            this.desc = desc;
            this.accent = accent;
            this.accentSoft = accentSoft;
            this.bgDark = bgDark;
        }
    }

    private final Card[] cards = new Card[] {
        new Card(Power.LIGHTNING, "FOUDRE", "Tempête & Arcs", "Sphère, Éclair ciblé, Surcharge & Laser",
                0xFF38BDF8, 0xFFBAE6FD, 0xE60B192C),
        new Card(Power.VOID, "VIDE", "Espace & Gravité", "Déchirure, Transposition, Puits & Stase",
                0xFFA855F7, 0xFFE9D5FF, 0xE61A0B2E),
        new Card(Power.INFECTION, "INFECTION", "Ombre & Possession", "Cocon 3D, Veines & Contrôle des mobs",
                0xFFEF4444, 0xFFFCA5A5, 0xE6280910)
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
        float fade = Math.min(1.0F, time / 8.0F);

        // Fond sombre mystique avec degrade radial subtil
        drawGradientRect(0, 0, this.width, this.height, 0xCC06040D, 0xEE0D0718);

        int panelW = Math.min(430, this.width - 28);
        int panelH = 222;
        int px = (this.width - panelW) / 2;
        int py = (this.height - panelH) / 2;

        // Cadre principal obsidienne & bordure doree/arcane
        drawRect(px - 2, py - 2, px + panelW + 2, py + panelH + 2, 0xFF2E1F47);
        drawRect(px - 1, py - 1, px + panelW + 1, py + panelH + 1, 0xFF7C3AED);
        drawRect(px, py, px + panelW, py + panelH, 0xF20B0814);

        // Coins ornementaux lumineux
        int c = 10;
        drawRect(px - 2, py - 2, px + c, py, 0xFFE9D5FF);
        drawRect(px - 2, py - 2, px, py + c, 0xFFE9D5FF);
        drawRect(px + panelW - c, py - 2, px + panelW + 2, py, 0xFFE9D5FF);
        drawRect(px + panelW, py - 2, px + panelW + 2, py + c, 0xFFE9D5FF);
        drawRect(px - 2, py + panelH, px + c, py + panelH + 2, 0xFFE9D5FF);
        drawRect(px - 2, py + panelH - c, px, py + panelH + 2, 0xFFE9D5FF);
        drawRect(px + panelW - c, py + panelH, px + panelW + 2, py + panelH + 2, 0xFFE9D5FF);
        drawRect(px + panelW, py + panelH - c, px + panelW + 2, py + panelH + 2, 0xFFE9D5FF);

        // Titre central
        String title = "✦  GRIMOIRE DES POUVOIRS  ✦";
        this.drawCenteredString(this.fontRenderer, title, this.width / 2, py + 14, 0xF5D0FE);
        String sub = "Choisis le sceau à éveiller et lier à ton âme";
        this.drawCenteredString(this.fontRenderer, sub, this.width / 2, py + 28, 0x94A3B8);

        // Ligne de separation lumineuse
        drawRect(px + 28, py + 41, px + panelW - 28, py + 42, 0x886D28D9);

        // 3 cartes de sorts
        int gap = 12;
        int cardW = (panelW - 40 - gap * 2) / 3;
        int cardH = 138;
        int startX = px + 20;
        int cardY = py + 52;

        for (int i = 0; i < cards.length; i++) {
            Card card = cards[i];
            int cx = startX + i * (cardW + gap);
            boolean hovered = mouseX >= cx && mouseX <= cx + cardW && mouseY >= cardY && mouseY <= cardY + cardH;
            boolean active = (ClientState.active == card.power.getId());

            int lift = hovered ? -4 : 0;
            int cy = cardY + lift;

            float pulse = 0.72F + 0.28F * (float) Math.sin(time * 0.14F + i * 1.4F);
            int borderCol = active ? card.accentSoft : (hovered ? card.accent : (0x66000000 | (card.accent & 0x00FFFFFF)));

            if (hovered || active) {
                drawRect(cx - 2, cy - 2, cx + cardW + 2, cy + cardH + 2, (0x55 << 24) | (card.accent & 0x00FFFFFF));
            }
            drawRect(cx - 1, cy - 1, cx + cardW + 1, cy + cardH + 1, borderCol);
            drawRect(cx, cy, cx + cardW, cy + cardH, card.bgDark);

            // Bandeau superieur colore
            drawRect(cx, cy, cx + cardW, cy + 4, card.accent);

            // Embleme geometrique central
            int ex = cx + cardW / 2;
            int ey = cy + 38;
            int er = hovered ? 16 : 14;
            drawRect(ex - er, ey - er, ex + er, ey + er, (0x33 << 24) | (card.accent & 0x00FFFFFF));
            drawRect(ex - 8, ey - 8, ex + 8, ey + 8, card.accent);
            drawRect(ex - 4, ey - 4, ex + 4, ey + 4, 0xFFFFFFFF);

            // Textes
            this.drawCenteredString(this.fontRenderer, card.title, ex, cy + 64, card.accentSoft);
            this.drawCenteredString(this.fontRenderer, card.subtitle, ex, cy + 78, 0xCBD5E1);

            // Mini separateur
            drawRect(cx + 14, cy + 92, cx + cardW - 14, cy + 93, (0x66 << 24) | (card.accent & 0x00FFFFFF));

            // Description decoupee
            this.fontRenderer.drawSplitString(card.desc, cx + 10, cy + 99, cardW - 20, 0x94A3B8);

            // Badge actif
            if (active) {
                this.drawCenteredString(this.fontRenderer, "● ACTIF", ex, cy + cardH - 13, card.accentSoft);
            } else if (hovered) {
                this.drawCenteredString(this.fontRenderer, "ÉVEILLER", ex, cy + cardH - 13, 0xFFFFFF);
            }
        }

        // Pied de page
        this.drawCenteredString(this.fontRenderer, "[Échap] Fermer", this.width / 2, py + panelH - 18, 0x64748B);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0) {
            int panelW = Math.min(430, this.width - 28);
            int panelH = 222;
            int px = (this.width - panelW) / 2;
            int py = (this.height - panelH) / 2;
            int gap = 12;
            int cardW = (panelW - 40 - gap * 2) / 3;
            int cardH = 138;
            int startX = px + 20;
            int cardY = py + 52;

            for (int i = 0; i < cards.length; i++) {
                int cx = startX + i * (cardW + gap);
                if (mouseX >= cx && mouseX <= cx + cardW && mouseY >= cardY && mouseY <= cardY + cardH) {
                    Power chosen = cards[i].power;
                    Network.CHANNEL.sendToServer(new PacketAction(PacketAction.SELECT_POWER, chosen.getId()));
                    ClientState.triggerLearnAnimation(chosen.getId());
                    this.mc.displayGuiScreen(null);
                    return;
                }
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }
}
