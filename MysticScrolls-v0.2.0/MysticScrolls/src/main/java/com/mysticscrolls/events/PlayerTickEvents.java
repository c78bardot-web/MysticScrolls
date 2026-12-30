package com.mysticscrolls.events;

import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.power.PlayerPowers;
import com.mysticscrolls.power.Power;
import com.mysticscrolls.power.infection.Possession;
import com.mysticscrolls.power.lightning.LightningSkills;
import com.mysticscrolls.power.voidpower.VoidSkills;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldServer;

import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Traitements à chaque tick. */
@Mod.EventBusSubscriber(modid = MysticScrolls.MODID)
public class PlayerTickEvents {

    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (entity.world.isRemote) return;

        Possession.updateNoFall(entity);
        VoidSkills.updateStasis(entity);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != Side.SERVER) {
            return;
        }
        if (!(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        Power active = PlayerPowers.getActive(player);
        WorldServer world = player.getServerWorld();
        long time = world.getTotalWorldTime();

        if (PlayerPowers.isPossessing(player)) {
            Possession.tick(player, world, time);
            return;
        }
        if (active == Power.INFECTION && time % 5 == 0) {
            Possession.spawnAuraParticles(player, world);
        }
        VoidSkills.tickWalk(player, world, time, active);
        LightningSkills.tickEffects(player, world, time, active);
    }
}
