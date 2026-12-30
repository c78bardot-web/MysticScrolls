package com.mysticscrolls.power.infection;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.mysticscrolls.network.PacketPossessInput;

import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Vol de l'Ender Dragon possédé. Actuellement inaccessible : sa possession est refusée. */
public final class DragonMovement {

    private DragonMovement() {}

    private static final Map<UUID, Vec3d> DRAGON_VELOCITIES = new HashMap<UUID, Vec3d>();

    public static void clearVelocity(UUID playerId) {
        DRAGON_VELOCITIES.remove(playerId);
    }

    public static void move(EntityPlayerMP player, EntityDragon dragon, PacketPossessInput msg,
                            float forward, float strafe, float yaw, float pitch, double speed) {
        float rad = yaw * 0.017453292F;
        float pitchRad = pitch * 0.017453292F;
        double sin = MathHelper.sin(rad);
        double cos = MathHelper.cos(rad);

        dragon.setNoAI(true);
        dragon.noClip = true;

        double lookX = -sin * MathHelper.cos(pitchRad);
        double lookY = -Math.sin(pitchRad);
        double lookZ =  cos * MathHelper.cos(pitchRad);

        // En Minecraft, strafe > 0 = gauche (Q/A), strafe < 0 = droite (D)
        double leftX = cos;
        double leftZ = sin;

        double targetX = (lookX * forward + leftX * strafe) * speed;
        double targetZ = (lookZ * forward + leftZ * strafe) * speed;
        double targetY = lookY * forward * speed * 0.85D;

        if (msg.jump)  targetY += 0.50D;
        if (msg.sneak) targetY -= 0.50D;

        dragon.setNoAI(true);
        dragon.noClip = true;
        dragon.fallDistance = 0.0F;

        float dragonYaw = MathHelper.wrapDegrees(yaw + 180.0F);
        dragon.prevRotationYaw = dragon.rotationYaw;
        dragon.rotationYaw = dragonYaw;
        dragon.prevRotationPitch = dragon.rotationPitch;
        dragon.rotationPitch = pitch * 0.6F;
        dragon.prevRenderYawOffset = dragon.renderYawOffset;
        dragon.renderYawOffset = dragonYaw;
        dragon.prevRotationYawHead = dragon.rotationYawHead;
        dragon.rotationYawHead = dragonYaw;

        Vec3d velocity = DRAGON_VELOCITIES.get(player.getUniqueID());
        if (velocity == null) {
            velocity = Vec3d.ZERO;
        }
        double lerp = (forward != 0.0F || strafe != 0.0F || msg.jump || msg.sneak) ? 0.16D : 0.06D;
        double velocityX = velocity.x + (targetX - velocity.x) * lerp;
        double velocityY = velocity.y + (targetY - velocity.y) * lerp;
        double velocityZ = velocity.z + (targetZ - velocity.z) * lerp;
        DRAGON_VELOCITIES.put(player.getUniqueID(), new Vec3d(velocityX, velocityY, velocityZ));

        double nextY = dragon.posY + velocityY;
        if (nextY < 2.0D) {
            nextY = 2.0D;
            velocityY = nextY - dragon.posY;
        }
        double nextX = dragon.posX + velocityX;
        double nextZ = dragon.posZ + velocityZ;

        dragon.prevPosX = dragon.posX;
        dragon.prevPosY = dragon.posY;
        dragon.prevPosZ = dragon.posZ;
        dragon.motionX = velocityX;
        dragon.motionY = velocityY;
        dragon.motionZ = velocityZ;
        dragon.setPosition(nextX, nextY, nextZ);
        dragon.velocityChanged = true;

        // Le joueur accompagne le dragon pour charger tous les chunks partout dans le monde
        Possession.syncPlayerToMob(player, dragon, false);
    }
}
