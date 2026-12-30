package com.mysticscrolls.power;

import com.mysticscrolls.network.Network;
import com.mysticscrolls.network.PacketSync;

import net.minecraft.entity.player.EntityPlayerMP;

/** Envoie au client l'état des pouvoirs du joueur. */
public final class PowerSync {

    private PowerSync() {}

    public static void sync(EntityPlayerMP player, boolean openGui) {
        PacketSync packet = new PacketSync(
                PlayerPowers.getActive(player).getId(),
                PlayerPowers.getUnlocked(player),
                PlayerPowers.timerLeft(player, "surcharge"),
                PlayerPowers.timerLeft(player, "weapons"),
                PlayerPowers.timerLeft(player, "cd_strike"),
                PlayerPowers.timerLeft(player, "void_walk"),
                PlayerPowers.getPossessedMobId(player),
                openGui);
        Network.CHANNEL.sendTo(packet, player);
    }
}
