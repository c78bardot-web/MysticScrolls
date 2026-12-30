package com.mysticscrolls.events;

import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.power.PlayerPowers;
import com.mysticscrolls.power.Power;
import com.mysticscrolls.power.PowerSync;
import com.mysticscrolls.power.infection.CocoonChunkLoader;
import com.mysticscrolls.power.infection.Possession;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

/** Connexion, déconnexion, mort et changement de dimension. */
@Mod.EventBusSubscriber(modid = MysticScrolls.MODID)
public class PlayerLifecycleEvents {

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) event.player;
            CocoonChunkLoader.releaseCocoonTicket(player.getUniqueID());
            Possession.recoverAfterLogin(player);
            PowerSync.sync(player, false);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.player instanceof EntityPlayerMP && PlayerPowers.isPossessing(event.player)) {
            Possession.endPossession((EntityPlayerMP) event.player, true);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            PowerSync.sync((EntityPlayerMP) event.player, false);
        }
    }

    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            if (PlayerPowers.isPossessing(event.player)) {
                Possession.endPossession((EntityPlayerMP) event.player, true);
            }
            PowerSync.sync((EntityPlayerMP) event.player, false);
        }
    }

    @SubscribeEvent
    public static void onTravelToDimension(EntityTravelToDimensionEvent event) {
        if (event.getEntity() instanceof EntityPlayer
                && PlayerPowers.getActive((EntityPlayer) event.getEntity()) == Power.INFECTION) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onClone(net.minecraftforge.event.entity.player.PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            CocoonChunkLoader.releaseCocoonTicket(event.getOriginal().getUniqueID());
            PlayerPowers.copyFrom(event.getOriginal(), event.getEntityPlayer());
        }
    }
}
