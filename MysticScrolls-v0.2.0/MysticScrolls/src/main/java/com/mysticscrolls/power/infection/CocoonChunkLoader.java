package com.mysticscrolls.power.infection;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.entity.EntityInfectedCocoon;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import net.minecraftforge.common.ForgeChunkManager;

/** Garde chargé le chunk du cocon (tickets Forge). */
public final class CocoonChunkLoader {

    private CocoonChunkLoader() {}

    private static final Map<UUID, ForgeChunkManager.Ticket> COCOON_TICKETS =
        new ConcurrentHashMap<UUID, ForgeChunkManager.Ticket>();

    public static void releaseCocoonTicket(UUID playerId) {
        if (playerId == null) return;
        ForgeChunkManager.Ticket ticket = COCOON_TICKETS.remove(playerId);
        if (ticket != null) {
            ForgeChunkManager.releaseTicket(ticket);
        }
    }

    public static void forceChunkFor(EntityPlayerMP player, WorldServer world, EntityInfectedCocoon cocoon) {
        releaseCocoonTicket(player.getUniqueID());
        ForgeChunkManager.Ticket ticket = ForgeChunkManager.requestTicket(
                MysticScrolls.instance, world, ForgeChunkManager.Type.NORMAL);
        if (ticket != null) {
            ForgeChunkManager.forceChunk(ticket, new ChunkPos(cocoon.getPosition()));
            COCOON_TICKETS.put(player.getUniqueID(), ticket);
        }
    }

    /** Libère tout ticket orphelin après un redémarrage ou un crash du serveur. */
    public static void registerCallback() {
        ForgeChunkManager.setForcedChunkLoadingCallback(MysticScrolls.instance, new ForgeChunkManager.LoadingCallback() {
            @Override
            public void ticketsLoaded(List<ForgeChunkManager.Ticket> tickets, World world) {
                for (ForgeChunkManager.Ticket ticket : tickets) {
                    ForgeChunkManager.releaseTicket(ticket);
                }
            }
        });
    }
}
