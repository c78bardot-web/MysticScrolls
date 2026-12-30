package com.mysticscrolls.events;

import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.power.PlayerPowers;
import com.mysticscrolls.power.Power;
import com.mysticscrolls.power.infection.Possession;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumHand;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Clic sur un mob et actions interdites en possession. */
@Mod.EventBusSubscriber(modid = MysticScrolls.MODID)
public class PossessionRestrictions {

    /** Clic droit sur un mob ou boss avec le pouvoir Infection : lance la possession. */
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getWorld().isRemote || event.getHand() != EnumHand.MAIN_HAND) return;
        if (!(event.getEntityPlayer() instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.getEntityPlayer();
        if (PlayerPowers.getActive(player) == Power.INFECTION
                && !PlayerPowers.isPossessing(player)
                && event.getTarget() instanceof EntityDragon) {
            player.sendStatusMessage(new net.minecraft.util.text.TextComponentString(
                    "La possession de l'Ender Dragon est indisponible"), true);
            event.setCanceled(true);
        } else if (PlayerPowers.getActive(player) == Power.INFECTION
                && !PlayerPowers.isPossessing(player)
                && event.getTarget() instanceof EntityLiving) {
            Possession.startPossession(player, (EntityLiving) event.getTarget());
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(net.minecraftforge.event.world.BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof EntityPlayerMP
                && PlayerPowers.isPossessing((EntityPlayerMP) event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onBlockInteract(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getEntityPlayer() instanceof EntityPlayerMP
                && PlayerPowers.isPossessing((EntityPlayerMP) event.getEntityPlayer())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onBlockRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntityPlayer() instanceof EntityPlayerMP
                && PlayerPowers.isPossessing((EntityPlayerMP) event.getEntityPlayer())) {
            event.setCanceled(true);
        }
    }
}
