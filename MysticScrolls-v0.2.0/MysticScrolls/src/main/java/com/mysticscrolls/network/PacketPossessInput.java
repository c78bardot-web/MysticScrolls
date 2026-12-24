package com.mysticscrolls.network;

import com.mysticscrolls.PlayerPowers;
import io.netty.buffer.ByteBuf;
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
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketPossessInput implements IMessage {

    public float forward;
    public float strafe;
    public boolean jump;
    public boolean sneak;
    public float yaw;
    public float pitch;

    public PacketPossessInput() {}

    public PacketPossessInput(float forward, float strafe, boolean jump, boolean sneak, float yaw, float pitch) {
        this.forward = forward;
        this.strafe = strafe;
        this.jump = jump;
        this.sneak = sneak;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        forward = buf.readFloat();
        strafe = buf.readFloat();
        jump = buf.readBoolean();
        sneak = buf.readBoolean();
        yaw = buf.readFloat();
        pitch = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeFloat(forward);
        buf.writeFloat(strafe);
        buf.writeBoolean(jump);
        buf.writeBoolean(sneak);
        buf.writeFloat(yaw);
        buf.writeFloat(pitch);
    }

    private static boolean isFlyingMob(Entity e) {
        return e instanceof EntityDragon || e instanceof EntityWither || e instanceof EntityBlaze
                || e instanceof EntityGhast || e instanceof EntityBat || e instanceof EntityVex;
    }

    private static double getSpeedForMob(EntityLiving mob) {
        if (mob instanceof EntityDragon)     return 1.15D;
        if (mob instanceof EntityWither)     return 0.44D;
        if (mob instanceof EntityGhast)      return 0.36D;
        if (mob instanceof EntityBat)        return 0.38D;
        if (mob instanceof EntityVex)        return 0.34D;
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

    public static class Handler implements IMessageHandler<PacketPossessInput, IMessage> {
        @Override
        public IMessage onMessage(final PacketPossessInput msg, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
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

                Entity cocoon = player.world.getEntityByID(PlayerPowers.getCocoonId(player));
                double maxTether = (mob instanceof EntityDragon) ? 96.0D : 64.0D;

                mob.stepHeight = 0.6F;

                float rad = yaw * 0.017453292F;
                float pitchRad = pitch * 0.017453292F;
                double sin = MathHelper.sin(rad);
                double cos = MathHelper.cos(rad);
                double speed = getSpeedForMob(mob);

                // Vol fluide et naturel pour l'Ender Dragon (inertie + orientation alignee : Z/W avance, S recule)
                if (mob instanceof EntityDragon) {
                    double lookX = -sin * MathHelper.cos(pitchRad);
                    double lookY = -MathHelper.sin(pitchRad);
                    double lookZ =  cos * MathHelper.cos(pitchRad);

                    double rightX = -cos;
                    double rightZ = -sin;

                    double targetX = (lookX * forward + rightX * strafe) * speed;
                    double targetZ = (lookZ * forward + rightZ * strafe) * speed;
                    double targetY = lookY * forward * speed * 0.85D;

                    if (msg.jump)  targetY += 0.50D;
                    if (msg.sneak) targetY -= 0.50D;

                    // Inertie fluide (acceleration/deceleration progressive comme un vrai dragon)
                    double lerp = (forward != 0.0F || strafe != 0.0F || msg.jump || msg.sneak) ? 0.16D : 0.06D;
                    mob.motionX += (targetX - mob.motionX) * lerp;
                    mob.motionY += (targetY - mob.motionY) * lerp;
                    mob.motionZ += (targetZ - mob.motionZ) * lerp;

                    // Legere ondulation organique des battements d'ailes
                    double wingBob = Math.sin(mob.ticksExisted * 0.22D) * 0.025D;

                    mob.noClip = true;
                    mob.fallDistance = 0.0F;

                    // Garde la rotation alignee avec la camera et mob.getLookVec() (boules de feu / charge)
                    float dragonYaw = yaw;
                    mob.prevRotationYaw = mob.rotationYaw;
                    mob.rotationYaw = dragonYaw;
                    mob.prevRotationPitch = mob.rotationPitch;
                    mob.rotationPitch = pitch * 0.6F;
                    mob.prevRenderYawOffset = mob.renderYawOffset;
                    mob.renderYawOffset = dragonYaw;
                    mob.prevRotationYawHead = mob.rotationYawHead;
                    mob.rotationYawHead = dragonYaw;

                    double nextX = mob.posX + mob.motionX;
                    double nextY = mob.posY + mob.motionY + wingBob;
                    double nextZ = mob.posZ + mob.motionZ;

                    if (cocoon != null) {
                        double dx = nextX - cocoon.posX;
                        double dy = nextY - cocoon.posY;
                        double dz = nextZ - cocoon.posZ;
                        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        if (dist > maxTether) {
                            double scale = maxTether / dist;
                            nextX = cocoon.posX + dx * scale;
                            nextY = cocoon.posY + dy * scale;
                            nextZ = cocoon.posZ + dz * scale;
                            mob.motionX = 0.0D;
                            mob.motionY = 0.0D;
                            mob.motionZ = 0.0D;
                        }
                    }

                    mob.setPosition(nextX, nextY, nextZ);
                    mob.velocityChanged = true;
                    return;
                }

                // Autres mobs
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

                if (isFlyingMob(mob)) {
                    mob.fallDistance = 0.0F;
                    double my = 0.0D;
                    if (msg.jump) my = 0.35D;
                    else if (msg.sneak) my = -0.35D;

                    if (cocoon != null) {
                        double odx = mob.posX - cocoon.posX;
                        double ody = mob.posY - cocoon.posY;
                        double odz = mob.posZ - cocoon.posZ;
                        double ndx = odx + mx;
                        double ndy = ody + my;
                        double ndz = odz + mz;
                        double oldD = odx * odx + ody * ody + odz * odz;
                        double newD = ndx * ndx + ndy * ndy + ndz * ndz;
                        if (newD > maxTether * maxTether && newD > oldD) {
                            mx = 0.0D;
                            my = 0.0D;
                            mz = 0.0D;
                        }
                    }
                    mob.motionX = mx;
                    mob.motionY = my;
                    mob.motionZ = mz;
                    mob.move(MoverType.SELF, mx, my, mz);
                } else {
                    if (cocoon != null) {
                        double odx = mob.posX - cocoon.posX;
                        double odz = mob.posZ - cocoon.posZ;
                        double ndx = odx + mx;
                        double ndz = odz + mz;
                        double oldHD = odx * odx + odz * odz;
                        double newHD = ndx * ndx + ndz * ndz;
                        if (newHD > maxTether * maxTether && newHD > oldHD) {
                            mx = 0.0D;
                            mz = 0.0D;
                        }
                    }
                    mob.motionX = mx;
                    mob.motionZ = mz;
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
            });
            return null;
        }
    }
}
