package com.mysticscrolls.client.gui;

import java.util.ArrayList;
import java.util.List;

import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.client.ClientState;
import com.mysticscrolls.client.input.KeyBinds;
import com.mysticscrolls.power.Power;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Affichage à l'écran : sorts, vie de l'hôte, animation d'éveil. */
@Mod.EventBusSubscriber(value = Side.CLIENT, modid = MysticScrolls.MODID)
public class HudOverlay {

    @SubscribeEvent
    public static void onRenderBossBarPre(RenderGameOverlayEvent.Pre event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.BOSSINFO && ClientState.possessedMobId > 0) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        if (ClientState.active == Power.NONE.getId()) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.gameSettings.hideGUI) {
            return;
        }

        List<String> texts = new ArrayList<String>();
        List<Integer> colors = new ArrayList<Integer>();

        buildLines(mc, texts, colors);
        FontRenderer fr = mc.fontRenderer;
        ScaledResolution sr = event.getResolution();
        drawSkillPanel(mc, fr, sr, texts, colors);
        drawHostHealthBar(mc, fr, sr);
        drawLearnAnimation(fr, sr);

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void buildLines(Minecraft mc, List<String> texts, List<Integer> colors) {
        if (ClientState.active == Power.LIGHTNING.getId()) {
            boolean surcharged = ClientState.surchargeTicks > 0;
            boolean weapons = ClientState.weaponTicks > 0;
            boolean strikeCd = ClientState.strikeCdTicks > 0;

            texts.add("Foudre");
            colors.add(0x7FD4FF);

            String sphere = "[" + KeyBinds.KEY_SKILL_1.getDisplayName() + "] Sphère (maintenir)";
            if (ClientState.sphereCharge > 0) {
                sphere += "  " + (ClientState.sphereCharge * 100 / 40) + "%";
            }
            texts.add(sphere);
            colors.add(ClientState.sphereCharge > 0 ? 0xFFE94F : 0xFFFFFF);

            texts.add("[" + KeyBinds.KEY_SKILL_2.getDisplayName() + "] Foudre ciblée" + (strikeCd ? "  " + seconds(ClientState.strikeCdTicks) + "s" : ""));
            colors.add(strikeCd ? 0xFF8855 : 0xFFFFFF);

            texts.add("[" + KeyBinds.KEY_SKILL_3.getDisplayName() + "] Surcharge" + (surcharged ? "  " + seconds(ClientState.surchargeTicks) + "s" : ""));
            colors.add(surcharged ? 0xFFE94F : 0xFFFFFF);

            texts.add("[" + KeyBinds.KEY_SKILL_4.getDisplayName() + "] Laser" + (surcharged ? " (Illimité)" : ""));
            colors.add(surcharged ? 0x66FF66 : 0x777777);

            texts.add("[" + KeyBinds.KEY_SKILL_5.getDisplayName() + "] Armes" + (weapons ? "  " + seconds(ClientState.weaponTicks) + "s" : ""));
            colors.add(weapons ? 0x38BDF8 : 0xFFFFFF);

        } else if (ClientState.active == Power.VOID.getId()) {
            boolean walkActive = ClientState.voidWalkTicks > 0;

            texts.add("Pouvoir du Vide");
            colors.add(0xC084FC);

            texts.add("[" + KeyBinds.KEY_SKILL_1.getDisplayName() + "] Déchirure Spatiale");
            colors.add(0xFFFFFF);

            texts.add("[" + KeyBinds.KEY_SKILL_2.getDisplayName() + "] Transposition");
            colors.add(0xFFFFFF);

            texts.add("[" + KeyBinds.KEY_SKILL_3.getDisplayName() + "] Puits Gravitationnel");
            colors.add(0xFFFFFF);

            texts.add("[" + KeyBinds.KEY_SKILL_4.getDisplayName() + "] Stase Dimensionnelle");
            colors.add(0xFFFFFF);

            texts.add("[" + KeyBinds.KEY_SKILL_5.getDisplayName() + "] Marche du Néant" + (walkActive ? "  " + seconds(ClientState.voidWalkTicks) + "s" : ""));
            colors.add(walkActive ? 0xE879F9 : 0xFFFFFF);

        } else if (ClientState.active == Power.INFECTION.getId()) {
            Entity host = (ClientState.possessedMobId > 0) ? mc.world.getEntityByID(ClientState.possessedMobId) : null;
            if (host instanceof EntityLivingBase) {
                EntityLivingBase mob = (EntityLivingBase) host;
                texts.add("Hôte : " + mob.getName() + " (" + (int) Math.ceil(mob.getHealth()) + " PV)");
                colors.add(0xEF4444);

                texts.add("[" + KeyBinds.KEY_SKILL_1.getDisplayName() + "] " + MobSkillNames.getMobSkill1Name(mob));
                colors.add(0xFFFFFF);

                String skill2 = MobSkillNames.getMobSkill2Name(mob);
                if (skill2 != null) {
                    texts.add("[" + KeyBinds.KEY_SKILL_2.getDisplayName() + "] " + skill2);
                    colors.add(0xFFFFFF);
                }

                texts.add("[" + KeyBinds.KEY_EXIT.getDisplayName() + "] Quitter (tue l'hôte)");
                colors.add(0xFCA5A5);
            } else {
                texts.add("Infection (Forme d'ombre)");
                colors.add(0xEF4444);
                texts.add("Clic droit ou [" + KeyBinds.KEY_SKILL_1.getDisplayName() + "] sur un mob/boss");
                colors.add(0xFFFFFF);
            }
        }
    }

    private static void drawSkillPanel(Minecraft mc, FontRenderer fr, ScaledResolution sr,
                                       List<String> texts, List<Integer> colors) {
        int maxSkills = MobSkillNames.getMaxSkills(mc);
        if (maxSkills > 0 && (ClientState.selectedSkillIndex < 0 || ClientState.selectedSkillIndex >= maxSkills)) {
            ClientState.selectedSkillIndex = 0;
        }

        float scale = 0.78F;
        int lineHeight = 11;
        float topY = (sr.getScaledHeight() - texts.size() * lineHeight * scale) / 2.0F;

        GlStateManager.pushMatrix();
        GlStateManager.scale(scale, scale, 1.0F);
        for (int i = 0; i < texts.size(); i++) {
            boolean isSelected = (maxSkills > 0 && i == ClientState.selectedSkillIndex + 1);
            String text = isSelected ? ("> " + texts.get(i)) : texts.get(i);
            int color = colors.get(i);
            if (isSelected && color == 0xFFFFFF) {
                color = 0xFFF59D;
            }
            float x = sr.getScaledWidth() / scale - fr.getStringWidth(text) - 6.0F;
            float y = topY / scale + i * lineHeight;
            fr.drawStringWithShadow(text, x, y, color);
        }
        GlStateManager.popMatrix();
    }

    private static void drawHostHealthBar(Minecraft mc, FontRenderer fr, ScaledResolution sr) {
        if (ClientState.active == Power.INFECTION.getId() && ClientState.possessedMobId > 0) {
            Entity host = mc.world.getEntityByID(ClientState.possessedMobId);
            if (host instanceof EntityLivingBase) {
                EntityLivingBase mob = (EntityLivingBase) host;
                float hp = Math.max(0.0F, mob.getHealth());
                float maxHp = Math.max(1.0F, mob.getMaxHealth());
                float pct = Math.min(1.0F, hp / maxHp);

                int barW = 182;
                int barH = 8;
                int bx = (sr.getScaledWidth() - barW) / 2;
                int by = 18;

                String label = mob.getName() + " — " + (int) Math.ceil(hp) + " / " + (int) Math.ceil(maxHp) + " PV";
                int lw = fr.getStringWidth(label);
                fr.drawStringWithShadow(label, (sr.getScaledWidth() - lw) / 2.0F, by - 11.0F, 0xFF6B6B);

                Gui.drawRect(bx - 1, by - 1, bx + barW + 1, by + barH + 1, 0xCC0B0F19);
                Gui.drawRect(bx, by, bx + barW, by + barH, 0xFF2B0A12);
                Gui.drawRect(bx, by, bx + (int) (barW * pct), by + barH, 0xFFDC2626);
                Gui.drawRect(bx, by, bx + (int) (barW * pct), by + 2, 0xFFFCA5A5);
            }
        }
    }

    private static void drawLearnAnimation(FontRenderer fr, ScaledResolution sr) {
        if (ClientState.learnAnimTicks > 0) {
            float prog = 1.0F - (ClientState.learnAnimTicks / 70.0F);
            float alphaF = (prog < 0.2F) ? (prog / 0.2F) : (prog > 0.75F ? (1.0F - prog) / 0.25F : 1.0F);
            int pColor = 0x38BDF8;
            String pName = "FOUDRE";
            if (ClientState.learnAnimPowerId == Power.VOID.getId()) {
                pColor = 0xA855F7;
                pName = "VIDE";
            } else if (ClientState.learnAnimPowerId == Power.INFECTION.getId()) {
                pColor = 0xEF4444;
                pName = "INFECTION";
            }
            int flashA = (int) (Math.max(0.0F, 1.0F - prog * 3.0F) * 110.0F);
            if (flashA > 2) {
                Gui.drawRect(0, 0, sr.getScaledWidth(), sr.getScaledHeight(), (flashA << 24) | (pColor & 0x00FFFFFF));
            }
            int barA = (int) (alphaF * 180.0F);
            int cy = sr.getScaledHeight() / 2 - 48;
            int lineW = (int) (Math.min(1.0F, prog * 2.2F) * 150.0F);
            int midX = sr.getScaledWidth() / 2;
            Gui.drawRect(midX - lineW, cy - 16, midX + lineW, cy + 16, (barA << 24) | 0x090612);
            Gui.drawRect(midX - lineW, cy - 16, midX + lineW, cy - 15, (barA << 24) | pColor);
            Gui.drawRect(midX - lineW, cy + 15, midX + lineW, cy + 16, (barA << 24) | pColor);
            String topTxt = "NOUVEAU POUVOIR EVEILLE";
            fr.drawStringWithShadow(topTxt, midX - fr.getStringWidth(topTxt) / 2.0F, cy - 10.0F, 0xE2E8F0);
            fr.drawStringWithShadow(pName, midX - fr.getStringWidth(pName) / 2.0F, cy + 2.0F, pColor);
        }
    }

    private static int seconds(int ticks) {
        return (ticks + 19) / 20;
    }
}
