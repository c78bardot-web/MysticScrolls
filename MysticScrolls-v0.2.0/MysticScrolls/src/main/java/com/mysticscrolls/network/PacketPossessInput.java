package com.mysticscrolls.network;

import com.mysticscrolls.PlayerPowers;
import com.mysticscrolls.PowerLogic;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.boss.dragon.phase.PhaseList;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityGuardian;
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
import net.minecraft.entity.passive.EntityParrot;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketPossessInput implements IMessage {

    private static final Map<UUID, Vec3d> DRAGON_VELOCITIES = new HashMap<UUID, Vec3d>();
    private static final Map<Integer, Vec3d> DRAGON_CONTROL_MOTION = new HashMap<Integer, Vec3d>();

    public static void clearDragonVelocity(UUID playerId) {
        DRAGON_VELOCITIES.remove(playerId);
    }

    public static Vec3d getDragonControlMotion(int dragonId) {
        return DRAGON_CONTROL_MOTION.get(dragonId);
    }

    public static void setDragonControlMotion(int dragonId, Vec3d motion) {
        DRAGON_CONTROL_MOTION.put(dragonId, motion);
    }

    public static void clearDragonControlMotion(int dragonId) {
        DRAGON_CONTROL_MOTION.remove(dragonId);
    }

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

                player.rotationYaw = yaw;
                player.rotationPitch = pitch;

                mob.stepHeight = 0.6F;

                float rad = yaw * 0.017453292F;
                float pitchRad = pitch * 0.017453292F;
                double sin = MathHelper.sin(rad);
                double cos = MathHelper.cos(rad);
                double speed = getSpeedForMob(mob);

                // Vol libre et fluide pour l'Ender Dragon (sans limite de distance au cocon)
                if (mob instanceof EntityDragon) {
                    EntityDragon dragon = (EntityDragon) mob;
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
                    setDragonControlMotion(dragon.getEntityId(), new Vec3d(velocityX, velocityY, velocityZ));
                    dragon.velocityChanged = true;

                    // Le joueur accompagne le dragon pour charger tous les chunks partout dans le monde
                    PowerLogic.syncPlayerToMob(player, dragon, false);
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
                    mob.motionX *= 0.8D;
                    mob.motionY *= 0.8D;
                    mob.motionZ *= 0.8D;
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
                PowerLogic.syncPlayerToMob(player, mob, false);
            });
            return null;
        }
    }
}

