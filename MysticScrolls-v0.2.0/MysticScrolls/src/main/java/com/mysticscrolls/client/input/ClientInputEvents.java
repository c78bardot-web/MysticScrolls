package com.mysticscrolls.client.input;

import org.lwjgl.input.Keyboard;

import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.client.ClientState;
import com.mysticscrolls.client.gui.MobSkillNames;
import com.mysticscrolls.network.Network;
import com.mysticscrolls.network.PacketAction;
import com.mysticscrolls.network.PacketPossessInput;
import com.mysticscrolls.power.Power;
import com.mysticscrolls.registry.ModPotions;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovementInput;

import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Clavier, souris et déplacements côté client. */
@Mod.EventBusSubscriber(value = Side.CLIENT, modid = MysticScrolls.MODID)
public class ClientInputEvents {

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

        PossessionCamera.follow(mc);
        handleSkillKeys(mc);
    }

    private static void handleSkillKeys(Minecraft mc) {
        boolean enabled = mc.currentScreen == null && ClientState.active != Power.NONE.getId();
        if (!enabled) {
            ClientState.sphereCharge = 0;
            KeyBinds.drainKeys();
            return;
        }

        // Chargement par maintien de R uniquement pour la sphere de Foudre
        if (ClientState.active == Power.LIGHTNING.getId()) {
            if (KeyBinds.KEY_SKILL_1.isKeyDown()) {
                if (ClientState.sphereCharge < 40) {
                    ClientState.sphereCharge++;
                }
            } else if (ClientState.sphereCharge > 0) {
                send(PacketAction.SKILL_1, ClientState.sphereCharge);
                ClientState.sphereCharge = 0;
            }
            while (KeyBinds.KEY_SKILL_1.isPressed()) { }
        } else {
            ClientState.sphereCharge = 0;
            while (KeyBinds.KEY_SKILL_1.isPressed()) {
                send(PacketAction.SKILL_1, 0);
            }
        }

        while (KeyBinds.KEY_SKILL_2.isPressed()) { send(PacketAction.SKILL_2, 0); }
        while (KeyBinds.KEY_SKILL_3.isPressed()) { send(PacketAction.SKILL_3, 0); }
        while (KeyBinds.KEY_SKILL_4.isPressed()) { send(PacketAction.SKILL_4, 0); }
        while (KeyBinds.KEY_SKILL_5.isPressed()) { send(PacketAction.SKILL_5, 0); }
        while (KeyBinds.KEY_EXIT.isPressed())    { send(PacketAction.EXIT_POSSESS, 0); }
    }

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

    /** Systeme rapide : maintenir ALT + Molette pour choisir un sort, et ALT + Clic gauche pour lancer. */
    @SubscribeEvent
    public static void onMouseEvent(MouseEvent event) {
        if (ClientState.active == Power.NONE.getId()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null || mc.player == null) return;

        boolean altDown = Keyboard.isKeyDown(Keyboard.KEY_LMENU) || Keyboard.isKeyDown(Keyboard.KEY_RMENU);
        if (!altDown) return;

        int maxSkills = MobSkillNames.getMaxSkills(mc);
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
                    boolean hasSkill2 = (host instanceof EntityLivingBase) && MobSkillNames.getMobSkill2Name((EntityLivingBase) host) != null;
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

    private static void send(int type, int value) {
        Network.CHANNEL.sendToServer(new PacketAction(type, value));
    }
}
