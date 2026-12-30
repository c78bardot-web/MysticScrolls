package com.mysticscrolls.power;

import com.mysticscrolls.entity.EntityInfectedCocoon;
import com.mysticscrolls.network.Network;
import com.mysticscrolls.network.PacketBeam;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;

import net.minecraftforge.fml.common.network.NetworkRegistry;

/** Outils communs aux sorts. */
public final class SkillUtils {

    private SkillUtils() {}

    public static void msg(EntityPlayerMP player, String text) {
        player.sendStatusMessage(new TextComponentString(text), true);
    }

    /** Affiche « <label> en recharge (n s) » et renvoie true si le sort n'est pas prêt. */
    public static boolean isOnCooldown(EntityPlayerMP player, String key, String label) {
        int left = PlayerPowers.timerLeft(player, key);
        if (left <= 0) return false;
        msg(player, label + " en recharge (" + ((left + 19) / 20) + " s)");
        return true;
    }

    public static void sendBeam(WorldServer world, Vec3d start, Vec3d end, int beamType, int durationTicks) {
        PacketBeam packet = new PacketBeam(
                start.x, start.y, start.z,
                end.x, end.y, end.z,
                beamType, durationTicks);
        Network.CHANNEL.sendToAllAround(packet,
                new NetworkRegistry.TargetPoint(world.provider.getDimension(), start.x, start.y, start.z, 96.0D));
    }

    public static EntityLivingBase findLookedLiving(EntityPlayerMP player, double maxDist) {
        Vec3d eye = player.getPositionEyes(1.0F);
        Vec3d look = player.getLook(1.0F);
        Vec3d far = eye.add(look.scale(maxDist));
        AxisAlignedBB searchBox = player.getEntityBoundingBox().expand(look.x * maxDist, look.y * maxDist, look.z * maxDist).grow(1.0D);

        EntityLivingBase best = null;
        double bestDist = maxDist;
        for (Entity e : player.world.getEntitiesWithinAABBExcludingEntity(player, searchBox)) {
            if (!(e instanceof EntityLivingBase) || e instanceof EntityInfectedCocoon) continue;
            AxisAlignedBB bb = e.getEntityBoundingBox().grow(0.35D);
            RayTraceResult intercept = bb.calculateIntercept(eye, far);
            if (intercept != null) {
                double d = eye.distanceTo(intercept.hitVec);
                if (d < bestDist) {
                    bestDist = d;
                    best = (EntityLivingBase) e;
                }
            }
        }
        return best;
    }
}
