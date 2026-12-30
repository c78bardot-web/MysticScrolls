package com.mysticscrolls.power;

import com.mysticscrolls.network.PacketAction;
import com.mysticscrolls.power.infection.Possession;
import com.mysticscrolls.power.lightning.LightningSkills;
import com.mysticscrolls.power.voidpower.VoidSkills;

import net.minecraft.entity.player.EntityPlayerMP;

/** Reçoit les actions clavier et les confie au pouvoir actif. */
public final class PowerDispatcher {

    private PowerDispatcher() {}

    public static void handleAction(EntityPlayerMP player, int type, int value) {
        if (!player.isEntityAlive()) {
            return;
        }
        if (type == PacketAction.SELECT) {
            if (PlayerPowers.isPossessing(player)) {
                Possession.endPossession(player, true);
            }
            select(player, value);
            return;
        }

        Power active = PlayerPowers.getActive(player);
        if (active == Power.LIGHTNING) {
            LightningSkills.handleAction(player, type, value);
        } else if (active == Power.VOID) {
            VoidSkills.handleAction(player, type);
        } else if (active == Power.INFECTION) {
            Possession.handleAction(player, type);
        }
    }

    private static void select(EntityPlayerMP player, int id) {
        Power power = Power.byId(id);
        if (power != Power.NONE && (!power.isImplemented() || !PlayerPowers.isUnlocked(player, power))) {
            return;
        }
        PlayerPowers.setActive(player, power);
        PlayerPowers.clearStates(player);
        if (power == Power.NONE) {
            SkillUtils.msg(player, "Pouvoir désactivé");
        } else {
            SkillUtils.msg(player, "Pouvoir actif : " + power.getDisplayName());
        }
        PowerSync.sync(player, false);
    }
}
