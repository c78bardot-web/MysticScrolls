package com.mysticscrolls.events;

import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.power.PlayerPowers;
import com.mysticscrolls.power.Power;
import com.mysticscrolls.power.infection.Possession;
import com.mysticscrolls.power.lightning.LightningSkills;
import com.mysticscrolls.power.voidpower.VoidSkills;

import net.minecraft.entity.player.EntityPlayer;

import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Dégâts et foudre. */
@Mod.EventBusSubscriber(modid = MysticScrolls.MODID)
public class CombatEvents {

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (Possession.cancelFallDamage(event)) return;
        LightningSkills.onWeaponHit(event);
        VoidSkills.cancelProjectileDamage(event);
    }

    @SubscribeEvent
    public static void onStruckByLightning(EntityStruckByLightningEvent event) {
        if (event.getEntity() instanceof EntityPlayer
                && PlayerPowers.getActive((EntityPlayer) event.getEntity()) == Power.LIGHTNING) {
            event.setCanceled(true);
        }
    }
}
