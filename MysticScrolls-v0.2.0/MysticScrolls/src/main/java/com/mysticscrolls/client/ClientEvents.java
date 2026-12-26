package com.mysticscrolls.client;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.input.Keyboard;

import com.mysticscrolls.ModPotions;
import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.Power;
import com.mysticscrolls.ServerEvents;
import com.mysticscrolls.network.Network;
import com.mysticscrolls.network.PacketAction;
import com.mysticscrolls.network.PacketPossessInput;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityEvoker;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntityShulker;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityStray;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.MovementInput;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(value = Side.CLIENT, modid = MysticScrolls.MODID)
public class ClientEvents {

    private static final String CATEGORY = "key.categories.mysticscrolls";

    public static final KeyBinding KEY_SKILL_1 = new KeyBinding("key.mysticscrolls.sphere",  Keyboard.KEY_R, CATEGORY);
    public static final KeyBinding KEY_SKILL_2 = new KeyBinding("key.mysticscrolls.strike",  Keyboard.KEY_G, CATEGORY);
    public static final KeyBinding KEY_SKILL_3 = new KeyBinding("key.mysticscrolls.self",    Keyboard.KEY_V, CATEGORY);
    public static final KeyBinding KEY_SKILL_4 = new KeyBinding("key.mysticscrolls.laser",   Keyboard.KEY_B, CATEGORY);
    public static final KeyBinding KEY_SKILL_5 = new KeyBinding("key.mysticscrolls.weapons", Keyboard.KEY_N, CATEGORY);
    public static final KeyBinding KEY_EXIT    = new KeyBinding("key.mysticscrolls.exit",    Keyboard.KEY_X, CATEGORY);

    public static void registerKeys() {
        ClientRegistry.registerKeyBinding(KEY_SKILL_1);
        ClientRegistry.registerKeyBinding(KEY_SKILL_2);
        ClientRegistry.registerKeyBinding(KEY_SKILL_3);
        ClientRegistry.registerKeyBinding(KEY_SKILL_4);
        ClientRegistry.registerKeyBinding(KEY_SKILL_5);
        ClientRegistry.registerKeyBinding(KEY_EXIT);
    }

    private static void send(int type, int value) {
        Network.CHANNEL.sendToServer(new PacketAction(type, value));
    }

    private static void drainKeys() {
        while (KEY_SKILL_1.isPressed()) { }
        while (KEY_SKILL_2.isPressed()) { }
        while (KEY_SKILL_3.isPressed()) { }
        while (KEY_SKILL_4.isPressed()) { }
        while (KEY_SKILL_5.isPressed()) { }
        while (KEY_EXIT.isPressed())    { }
    }

    // ------------------------------------------------------------ Ticks & Camera fluide Possession

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        ClientState.tick();

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) {
            return;
        }

        if (ClientState.possessedMobId > 0) {
            // Immobilise totalement le joueur cote client dans le cocon pour eviter tout glitch de camera
            mc.player.motionX = 0.0D;
            mc.player.motionY = 0.0D;
            mc.player.motionZ = 0.0D;
            Entity host = mc.world.getEntityByID(ClientState.possessedMobId);
            if (host != null && host.isEntityAlive()) {
                if (mc.getRenderViewEntity() != host) {
                    mc.setRenderViewEntity(host);
                }
                syncCameraToHost(mc, host);
            }
        } else if (mc.getRenderViewEntity() != mc.player) {
            mc.setRenderViewEntity(mc.player);
        }

        boolean enabled = mc.currentScreen == null && ClientState.active != Power.NONE.getId();
        if (!enabled) {
            ClientState.sphereCharge = 0;
            drainKeys();
            return;
        }

        // Chargement par maintien de R uniquement pour la sphere de Foudre
        if (ClientState.active == Power.LIGHTNING.getId()) {
            if (KEY_SKILL_1.isKeyDown()) {
                if (ClientState.sphereCharge < 40) {
                    ClientState.sphereCharge++;
                }
            } else if (ClientState.sphereCharge > 0) {
                send(PacketAction.SKILL_1, ClientState.sphereCharge);
                ClientState.sphereCharge = 0;
            }
            while (KEY_SKILL_1.isPressed()) { }
        } else {
            ClientState.sphereCharge = 0;
            while (KEY_SKILL_1.isPressed()) {
                send(PacketAction.SKILL_1, 0);
            }
        }

        while (KEY_SKILL_2.isPressed()) { send(PacketAction.SKILL_2, 0); }
        while (KEY_SKILL_3.isPressed()) { send(PacketAction.SKILL_3, 0); }
        while (KEY_SKILL_4.isPressed()) { send(PacketAction.SKILL_4, 0); }
        while (KEY_SKILL_5.isPressed()) { send(PacketAction.SKILL_5, 0); }
        while (KEY_EXIT.isPressed())    { send(PacketAction.EXIT_POSSESS, 0); }
    }

    /** Synchronise la camera avant le rendu de chaque frame pour supprimer le glitch mob/joueur. */
    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null && ClientState.possessedMobId > 0) {
            Entity host = mc.getRenderViewEntity();
            if (host != null && host != mc.player) {
                syncCameraToHost(mc, host);
            }
        }
    }

    /** Synchronise en continu l'orientation de la camera avec les mouvements de souris du joueur. */
    @SubscribeEvent
    public static void onCameraSetup(EntityViewRenderEvent.CameraSetup event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null && ClientState.possessedMobId > 0) {
            Entity host = mc.getRenderViewEntity();
            if (host != null && host != mc.player) {
                syncCameraToHost(mc, host);
            }
        }
    }

    private static void syncCameraToHost(Minecraft mc, Entity host) {
        float targetYaw = mc.player.rotationYaw;
        float targetPrevYaw = mc.player.prevRotationYaw;
        host.rotationYaw = targetYaw;
        host.prevRotationYaw = targetPrevYaw;
        host.rotationPitch = mc.player.rotationPitch;
        host.prevRotationPitch = mc.player.prevRotationPitch;
        if (host instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase) host;
            float modelYaw = targetYaw;
            float previousModelYaw = targetPrevYaw;
            living.rotationYawHead = modelYaw;
            living.prevRotationYawHead = previousModelYaw;
            living.renderYawOffset = modelYaw;
            living.prevRenderYawOffset = previousModelYaw;
        }
    }

    // ------------------------------------------------------------ Controles (Possession)

    @SubscribeEvent
    public static void onInput(InputUpdateEvent event) {
        MovementInput input = event.getMovementInput();
        if (event.getEntityPlayer().isPotionActive(ModPotions.STATIC_FATIGUE)) {
            if (input.moveForward > 0.7F) {
                input.moveForward = 0.7F;
            }
        }
        if (ClientState.possessedMobId > 0) {
            Minecraft mc = Minecraft.getMinecraft();
            Network.CHANNEL.sendToServer(new PacketPossessInput(
                    input.moveForward, input.moveStrafe, input.jump, input.sneak,
                    mc.player.rotationYaw, mc.player.rotationPitch));
            input.moveForward = 0.0F;
            input.moveStrafe = 0.0F;
            input.jump = false;
            input.sneak = false;
        }
    }

    // ------------------------------------------------------------ Rendus 3D & Apparences

    private static int getMaxSkills(Minecraft mc) {
        if (ClientState.active == Power.LIGHTNING.getId() || ClientState.active == Power.VOID.getId()) {
            return 5;
        }
        if (ClientState.active == Power.INFECTION.getId()) {
            if (ClientState.possessedMobId > 0 && mc.world != null) {
                Entity host = mc.world.getEntityByID(ClientState.possessedMobId);
                if (host instanceof EntityLivingBase) {
                    return getMobSkill2Name((EntityLivingBase) host) != null ? 3 : 2;
                }
            }
            return 1;
        }
        return 0;
    }

    /** Systeme rapide : maintenir ALT + Molette pour choisir un sort, et ALT + Clic gauche pour lancer. */
    @SubscribeEvent
    public static void onMouseEvent(MouseEvent event) {
        if (ClientState.active == Power.NONE.getId()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null || mc.player == null) return;

        boolean altDown = Keyboard.isKeyDown(Keyboard.KEY_LMENU) || Keyboard.isKeyDown(Keyboard.KEY_RMENU);
        if (!altDown) return;

        int maxSkills = getMaxSkills(mc);
        if (maxSkills <= 0) return;
        if (ClientState.selectedSkillIndex < 0 || ClientState.selectedSkillIndex >= maxSkills) {
            ClientState.selectedSkillIndex = 0;
        }

        int dwheel = event.getDwheel();
        if (dwheel != 0) {
            if (dwheel > 0) {
                ClientState.selectedSkillIndex = (ClientState.selectedSkillIndex - 1 + maxSkills) % maxSkills;
            } else {
                ClientState.selectedSkillIndex = (ClientState.selectedSkillIndex + 1) % maxSkills;
            }
            event.setCanceled(true);
            return;
        }

        // ALT + Clic gauche = lance immediatement le sort selectionne
        if (event.getButton() == 0 && event.isButtonstate()) {
            int idx = ClientState.selectedSkillIndex;
            if (ClientState.active == Power.INFECTION.getId()) {
                if (ClientState.possessedMobId > 0 && mc.world != null) {
                    Entity host = mc.world.getEntityByID(ClientState.possessedMobId);
                    boolean hasSkill2 = (host instanceof EntityLivingBase) && getMobSkill2Name((EntityLivingBase) host) != null;
                    if (idx == 0) {
                        send(PacketAction.SKILL_1, 0);
                    } else if (hasSkill2 && idx == 1) {
                        send(PacketAction.SKILL_2, 0);
                    } else {
                        send(PacketAction.EXIT_POSSESS, 0);
                    }
                } else {
                    send(PacketAction.SKILL_1, 0);
                }
            } else {
                send(PacketAction.SKILL_1 + idx, (ClientState.active == Power.LIGHTNING.getId() && idx == 0) ? 20 : 0);
            }
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderWorldLast(RenderWorldLastEvent event) {
        BeamAndChargeRenderer.renderWorldEffects(event.getPartialTicks());
    }

    /** Apparence d'ombre sombre elegante pour le joueur infecte. */
    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        if (event.getEntityPlayer() == Minecraft.getMinecraft().player
                && ClientState.active == Power.INFECTION.getId()) {
            GlStateManager.color(0.22F, 0.16F, 0.26F, 1.0F);
        }
    }

    @SubscribeEvent
    public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
        if (event.getEntityPlayer() == Minecraft.getMinecraft().player
                && ClientState.active == Power.INFECTION.getId()) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    /** Les mobs et boss possedes deviennent aussi noirs avec des yeux rouges lumineux. */
    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<?> event) {
        if (ClientState.possessedMobId > 0 && event.getEntity().getEntityId() == ClientState.possessedMobId) {
            GlStateManager.color(0.18F, 0.12F, 0.22F, 1.0F);
        }
    }

    @SubscribeEvent
    public static void onRenderLivingPost(RenderLivingEvent.Post<?> event) {
        if (ClientState.possessedMobId > 0 && event.getEntity().getEntityId() == ClientState.possessedMobId) {
            EntityLivingBase mob = event.getEntity();
            float pt = event.getPartialRenderTick();
            float limbSwing = mob.limbSwing - mob.limbSwingAmount * (1.0F - pt);
            float limbAmt = mob.prevLimbSwingAmount + (mob.limbSwingAmount - mob.prevLimbSwingAmount) * pt;
            float age = mob.ticksExisted + pt;
            float yawOffset = mob.prevRenderYawOffset + (mob.renderYawOffset - mob.prevRenderYawOffset) * pt;
            float yawHead = mob.prevRotationYawHead + (mob.rotationYawHead - mob.prevRotationYawHead) * pt;
            float netHeadYaw = yawHead - yawOffset;
            float headPitch = mob.prevRotationPitch + (mob.rotationPitch - mob.prevRotationPitch) * pt;

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            GlStateManager.translate(event.getX(), event.getY(), event.getZ());
            GlStateManager.rotate(180.0F - yawOffset, 0.0F, 1.0F, 0.0F);
            GlStateManager.enableRescaleNormal();
            GlStateManager.scale(-1.0F, -1.0F, 1.0F);
            GlStateManager.translate(0.0F, -1.501F, 0.0F);
            if (mob instanceof EntityWither) {
                RenderInfectedCocoon.renderPossessedWither(event.getRenderer(), (EntityWither) mob,
                        limbSwing, limbAmt, age, netHeadYaw, headPitch, 0.0625F);
            } else {
                RenderInfectedCocoon.renderPossessedMobVeins(event.getRenderer(), mob,
                        limbSwing, limbAmt, age, netHeadYaw, headPitch, 0.0625F);
            }
            GlStateManager.disableRescaleNormal();
            GlStateManager.popMatrix();
            RenderInfectedCocoon.renderPossessedMobEyes(mob, event.getX(), event.getY(), event.getZ(), pt);
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (ClientState.possessedMobId > 0) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderSpecificHand(RenderSpecificHandEvent event) {
        if (event.getHand() != EnumHand.MAIN_HAND || !BlueGlintRenderer.isWeaponChargedClient()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!ServerEvents.isToolOrWeapon(stack)) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        event.setCanceled(true);

        GlStateManager.pushMatrix();
        float swing = event.getSwingProgress();
        float equip = event.getEquipProgress();
        GlStateManager.translate(0.56F, -0.52F - equip * 0.6F, -0.72F);
        if (swing > 0.0F) {
            float f = (float) Math.sin(swing * Math.PI);
            GlStateManager.rotate(-f * 45.0F, 1.0F, 0.0F, 0.0F);
        }
        BlueGlintRenderer.renderItemWithBlueGlint(stack, mc.player, ItemCameraTransforms.TransformType.FIRST_PERSON_RIGHT_HAND);
        GlStateManager.popMatrix();
    }

    // ------------------------------------------------------------ HUD lateral discret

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

        if (ClientState.active == Power.LIGHTNING.getId()) {
            boolean surcharged = ClientState.surchargeTicks > 0;
            boolean weapons = ClientState.weaponTicks > 0;
            boolean strikeCd = ClientState.strikeCdTicks > 0;

            texts.add("Foudre");
            colors.add(0x7FD4FF);

            String sphere = "[" + KEY_SKILL_1.getDisplayName() + "] Sphère (maintenir)";
            if (ClientState.sphereCharge > 0) {
                sphere += "  " + (ClientState.sphereCharge * 100 / 40) + "%";
            }
            texts.add(sphere);
            colors.add(ClientState.sphereCharge > 0 ? 0xFFE94F : 0xFFFFFF);

            texts.add("[" + KEY_SKILL_2.getDisplayName() + "] Foudre ciblée" + (strikeCd ? "  " + seconds(ClientState.strikeCdTicks) + "s" : ""));
            colors.add(strikeCd ? 0xFF8855 : 0xFFFFFF);

            texts.add("[" + KEY_SKILL_3.getDisplayName() + "] Surcharge" + (surcharged ? "  " + seconds(ClientState.surchargeTicks) + "s" : ""));
            colors.add(surcharged ? 0xFFE94F : 0xFFFFFF);

            texts.add("[" + KEY_SKILL_4.getDisplayName() + "] Laser" + (surcharged ? " (Illimité)" : ""));
            colors.add(surcharged ? 0x66FF66 : 0x777777);

            texts.add("[" + KEY_SKILL_5.getDisplayName() + "] Armes" + (weapons ? "  " + seconds(ClientState.weaponTicks) + "s" : ""));
            colors.add(weapons ? 0x38BDF8 : 0xFFFFFF);

        } else if (ClientState.active == Power.VOID.getId()) {
            boolean walkActive = ClientState.voidWalkTicks > 0;

            texts.add("Pouvoir du Vide");
            colors.add(0xC084FC);

            texts.add("[" + KEY_SKILL_1.getDisplayName() + "] Déchirure Spatiale");
            colors.add(0xFFFFFF);

            texts.add("[" + KEY_SKILL_2.getDisplayName() + "] Transposition");
            colors.add(0xFFFFFF);

            texts.add("[" + KEY_SKILL_3.getDisplayName() + "] Puits Gravitationnel");
            colors.add(0xFFFFFF);

            texts.add("[" + KEY_SKILL_4.getDisplayName() + "] Stase Dimensionnelle");
            colors.add(0xFFFFFF);

            texts.add("[" + KEY_SKILL_5.getDisplayName() + "] Marche du Néant" + (walkActive ? "  " + seconds(ClientState.voidWalkTicks) + "s" : ""));
            colors.add(walkActive ? 0xE879F9 : 0xFFFFFF);

        } else if (ClientState.active == Power.INFECTION.getId()) {
            Entity host = (ClientState.possessedMobId > 0) ? mc.world.getEntityByID(ClientState.possessedMobId) : null;
            if (host instanceof EntityLivingBase) {
                EntityLivingBase mob = (EntityLivingBase) host;
                texts.add("Hôte : " + mob.getName() + " (" + (int) Math.ceil(mob.getHealth()) + " PV)");
                colors.add(0xEF4444);

                texts.add("[" + KEY_SKILL_1.getDisplayName() + "] " + getMobSkill1Name(mob));
                colors.add(0xFFFFFF);

                String skill2 = getMobSkill2Name(mob);
                if (skill2 != null) {
                    texts.add("[" + KEY_SKILL_2.getDisplayName() + "] " + skill2);
                    colors.add(0xFFFFFF);
                }

                texts.add("[" + KEY_EXIT.getDisplayName() + "] Quitter (tue l'hôte)");
                colors.add(0xFCA5A5);
            } else {
                texts.add("Infection (Forme d'ombre)");
                colors.add(0xEF4444);
                texts.add("Clic droit ou [" + KEY_SKILL_1.getDisplayName() + "] sur un mob/boss");
                colors.add(0xFFFFFF);
            }
        }

        int maxSkills = getMaxSkills(mc);
        if (maxSkills > 0 && (ClientState.selectedSkillIndex < 0 || ClientState.selectedSkillIndex >= maxSkills)) {
            ClientState.selectedSkillIndex = 0;
        }

        FontRenderer fr = mc.fontRenderer;
        ScaledResolution sr = event.getResolution();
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

        // Barre de vie liee en temps reel au mob/boss possede (affichee en haut de l'ecran)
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

                net.minecraft.client.gui.Gui.drawRect(bx - 1, by - 1, bx + barW + 1, by + barH + 1, 0xCC0B0F19);
                net.minecraft.client.gui.Gui.drawRect(bx, by, bx + barW, by + barH, 0xFF2B0A12);
                net.minecraft.client.gui.Gui.drawRect(bx, by, bx + (int) (barW * pct), by + barH, 0xFFDC2626);
                net.minecraft.client.gui.Gui.drawRect(bx, by, bx + (int) (barW * pct), by + 2, 0xFFFCA5A5);
            }
        }

        // Animation dramatique lors de l'apprentissage / eveil d'un pouvoir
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
                net.minecraft.client.gui.Gui.drawRect(0, 0, sr.getScaledWidth(), sr.getScaledHeight(), (flashA << 24) | (pColor & 0x00FFFFFF));
            }
            int barA = (int) (alphaF * 180.0F);
            int cy = sr.getScaledHeight() / 2 - 48;
            int lineW = (int) (Math.min(1.0F, prog * 2.2F) * 150.0F);
            int midX = sr.getScaledWidth() / 2;
            net.minecraft.client.gui.Gui.drawRect(midX - lineW, cy - 16, midX + lineW, cy + 16, (barA << 24) | 0x090612);
            net.minecraft.client.gui.Gui.drawRect(midX - lineW, cy - 16, midX + lineW, cy - 15, (barA << 24) | pColor);
            net.minecraft.client.gui.Gui.drawRect(midX - lineW, cy + 15, midX + lineW, cy + 16, (barA << 24) | pColor);
            String topTxt = "NOUVEAU POUVOIR EVEILLE";
            fr.drawStringWithShadow(topTxt, midX - fr.getStringWidth(topTxt) / 2.0F, cy - 10.0F, 0xE2E8F0);
            fr.drawStringWithShadow(pName, midX - fr.getStringWidth(pName) / 2.0F, cy + 2.0F, pColor);
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static String getMobSkill1Name(EntityLivingBase mob) {
        if (mob instanceof EntityDragon)   return "Boule de feu du Dragon";
        if (mob instanceof EntityWither)   return "Crâne de Wither";
        if (mob instanceof EntityCreeper)  return "Explosion (Suicide)";
        if (mob instanceof EntitySkeleton || mob instanceof EntityStray) return "Tir à l'arc";
        if (mob instanceof EntityBlaze)    return "Boule de feu";
        if (mob instanceof EntityGhast)    return "Boule explosive";
        if (mob instanceof EntityWitch)    return "Potion de dégâts";
        if (mob instanceof EntityGuardian) return "Rayon laser marin";
        if (mob instanceof EntityShulker)  return "Projectile lévitant";
        if (mob instanceof EntityEvoker)   return "Mâchoires d'évocateur";
        return "Attaque de mêlée";
    }

    private static String getMobSkill2Name(EntityLivingBase mob) {
        if (mob instanceof EntityDragon)   return "Charge aérienne";
        if (mob instanceof EntityWither)   return "Crâne bleu perforant";
        if (mob instanceof EntityEnderman || mob instanceof EntityShulker) return "Téléportation";
        if (mob instanceof EntityWitch)    return "Potion de soin";
        if (mob instanceof EntityEvoker)   return "Invoquer des Vex";
        if (mob instanceof EntitySpider || mob instanceof EntitySlime || mob instanceof EntityMagmaCube) return "Bond / Grand saut";
        return null;
    }

    private static int seconds(int ticks) {
        return (ticks + 19) / 20;
    }
}
