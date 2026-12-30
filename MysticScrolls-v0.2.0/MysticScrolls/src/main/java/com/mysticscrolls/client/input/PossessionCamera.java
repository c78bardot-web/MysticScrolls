package com.mysticscrolls.client.input;

import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.client.ClientState;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Caméra attachée au mob possédé. */
@Mod.EventBusSubscriber(value = Side.CLIENT, modid = MysticScrolls.MODID)
public class PossessionCamera {

    static void follow(Minecraft mc) {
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
}
