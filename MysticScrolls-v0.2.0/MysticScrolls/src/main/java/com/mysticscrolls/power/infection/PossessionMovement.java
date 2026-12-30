package com.mysticscrolls.power.infection;

import com.mysticscrolls.network.PacketPossessInput;
import com.mysticscrolls.power.PlayerPowers;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityVex;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityParrot;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.MathHelper;

/** Déplacement du mob possédé à partir des touches du joueur. */
public final class PossessionMovement {

    private PossessionMovement() {}

    public static void apply(EntityPlayerMP player, PacketPossessInput msg) {
        if (!PlayerPowers.isPossessing(player)) return;
        Entity e = player.world.getEntityByID(PlayerPowers.getPossessedMobId(player));
        if (!(e instanceof EntityLiving) || !e.isEntityAlive()) return;
        EntityLiving mob = (EntityLiving) e;

        if (Float.isNaN(msg.forward) || Float.isInfinite(msg.forward)
                || Float.isNaN(msg.strafe) || Float.isInfinite(msg.strafe)
                || Float.isNaN(msg.yaw) || Float.isInfinite(msg.yaw)
                || Float.isNaN(msg.pitch) || Float.isInfinite(msg.pitch)) {
            return;
        }

        float forward = MathHelper.clamp(msg.forward, -1.0F, 1.0F);
        float strafe  = MathHelper.clamp(msg.strafe, -1.0F, 1.0F);
        float yaw     = MathHelper.wrapDegrees(msg.yaw);
        float pitch   = MathHelper.clamp(msg.pitch, -90.0F, 90.0F);

        player.rotationYaw = yaw;
        player.rotationPitch = pitch;

        mob.stepHeight = 0.6F;

        float rad = yaw * 0.017453292F;
        double sin = MathHelper.sin(rad);
        double cos = MathHelper.cos(rad);
        double speed = getSpeedForMob(mob);

        // Vol libre et fluide pour l'Ender Dragon (sans limite de distance au cocon)
        if (mob instanceof EntityDragon) {
            DragonMovement.move(player, (EntityDragon) mob, msg, forward, strafe, yaw, pitch, speed);
            return;
        }

        // Autres mobs (aucune limite de distance : le joueur suit le mob partout)
        double mx = (strafe * cos - forward * sin) * speed;
        double mz = (forward * cos + strafe * sin) * speed;

        mob.rotationYaw = yaw;
        mob.prevRotationYaw = yaw;
        mob.rotationYawHead = yaw;
        mob.prevRotationYawHead = yaw;
        mob.renderYawOffset = yaw;
        mob.prevRenderYawOffset = yaw;
        mob.rotationPitch = pitch;
        mob.prevRotationPitch = pitch;

        if ((mob instanceof EntitySquid || mob instanceof EntityGuardian) && mob.isInWater()) {
            mob.fallDistance = 0.0F;
            double my = msg.jump ? 0.30D : (msg.sneak ? -0.30D : 0.0D);
            mob.motionX = mx;
            mob.motionY = my;
            mob.motionZ = mz;
            mob.move(MoverType.SELF, mx, my, mz);
            mob.motionX = 0.0D;
            mob.motionY = 0.0D;
            mob.motionZ = 0.0D;
        } else if (isFlyingMob(mob)) {
            mob.fallDistance = 0.0F;
            double my = 0.0D;
            if (msg.jump) my = 0.35D;
            else if (msg.sneak) my = -0.35D;

            mob.motionX = mx;
            mob.motionY = my;
            mob.motionZ = mz;
            mob.move(MoverType.SELF, mx, my, mz);
        } else {
            mob.motionX = mx;
            mob.motionZ = mz;
            if (mob instanceof EntitySpider
                    || mob instanceof EntitySlime
                    || mob instanceof EntityMagmaCube) {
                mob.getEntityData().setLong("mystic_no_fall_until",
                        mob.world.getTotalWorldTime() + 40L);
                mob.fallDistance = 0.0F;
            }
            if (msg.jump && mob.onGround) {
                double jumpVel = 0.42D;
                if (mob instanceof AbstractHorse) {
                    jumpVel = 0.56D;
                } else if (mob instanceof EntitySpider || mob instanceof EntitySlime || mob instanceof EntityMagmaCube) {
                    jumpVel = 0.50D;
                }
                mob.motionY = jumpVel;
                mob.onGround = false;
                mob.isAirBorne = true;
            }
            double prevY = mob.motionY;
            mob.move(MoverType.SELF, mx, mob.motionY, mz);
            if (mob.onGround) {
                mob.motionY = 0.0D;
                mob.fallDistance = 0.0F;
            } else {
                mob.motionY = (prevY - 0.08D) * 0.9800000190734863D;
            }
        }
        mob.velocityChanged = true;
        Possession.syncPlayerToMob(player, mob, false);
    }

    private static boolean isFlyingMob(Entity e) {
        return e instanceof EntityDragon || e instanceof EntityWither || e instanceof EntityBlaze
                || e instanceof EntityGhast || e instanceof EntityBat || e instanceof EntityVex
                || e instanceof EntityParrot;
    }

    private static double getSpeedForMob(EntityLiving mob) {
        if (mob instanceof EntityDragon)     return 1.15D;
        if (mob instanceof EntityWither)     return 0.44D;
        if (mob instanceof EntityGhast)      return 0.36D;
        if (mob instanceof EntityBat)        return 0.38D;
        if (mob instanceof EntityVex)        return 0.34D;
        if (mob instanceof EntityParrot)     return 0.32D;
        if (mob instanceof EntityBlaze)      return 0.30D;
        if (mob instanceof EntityEnderman)   return 0.34D;
        if (mob instanceof EntityOcelot)     return 0.38D;
        if (mob instanceof EntityWolf)       return 0.34D;
        if (mob instanceof EntitySpider)     return 0.31D;
        if (mob instanceof EntityPigZombie)  return 0.26D;
        if (mob instanceof EntityZombie)     return 0.23D;
        if (mob instanceof EntityCreeper)    return 0.23D;
        if (mob instanceof EntityIronGolem)  return 0.21D;
        if (mob instanceof EntitySlime || mob instanceof EntityMagmaCube) return 0.22D;

        if (mob instanceof AbstractHorse) {
            IAttributeInstance attr = mob.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
            double raw = (attr != null) ? attr.getAttributeValue() : 0.225D;
            return Math.max(0.32D, Math.min(0.68D, raw * 2.4D));
        }

        IAttributeInstance attr = mob.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        if (attr != null) {
            double v = attr.getAttributeValue();
            return Math.max(0.18D, Math.min(0.45D, v * 1.15D));
        }
        return 0.25D;
    }
}
