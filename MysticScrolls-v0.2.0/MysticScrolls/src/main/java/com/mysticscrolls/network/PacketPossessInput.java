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

    /** Vitesse adaptee a chaque type de mob (basee sur son attribut MOVEMENT_SPEED ou sa nature). */
    private static double getSpeedForMob(EntityLiving mob) {
        if (mob instanceof EntityDragon)     return 0.75D;
        if (mob instanceof EntityWither)     return 0.42D;
        if (mob instanceof EntityGhast)      return 0.36D;
        if (mob instanceof EntityBat)        return 0.38D;
        if (mob instanceof EntityVex)        return 0.34D;
        if (mob instanceof EntityBlaze)      return 0.30D;
        if (mob instanceof EntityEnderman)   return 0.34D;
        if (mob instanceof EntityOcelot)     return 0.36D;
        if (mob instanceof EntityWolf)       return 0.32D;
        if (mob instanceof AbstractHorse)    return 0.38D;
        if (mob instanceof EntitySpider)     return 0.30D;
        if (mob instanceof EntityPigZombie)  return 0.25D;
        if (mob instanceof EntityZombie)     return 0.22D;
        if (mob instanceof EntityCreeper)    return 0.23D;
        if (mob instanceof EntityIronGolem)  return 0.20D;
        if (mob instanceof EntitySlime || mob instanceof EntityMagmaCube) return 0.22D;

        IAttributeInstance attr = mob.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        if (attr != null) {
            double v = attr.getAttributeValue();
            // Les valeurs vanilla sont typiquement entre 0.15 et 0.35
            return Math.max(0.16D, Math.min(0.42D, v * 0.95D));
        }
        return 0.24D;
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

                // Pas d'auto-jump (hauteur de marche standard 0.6 bloc = dalles/escaliers uniquement)
                mob.stepHeight = 0.6F;

                // Orientation synchronisee avec le joueur
                mob.rotationYaw = msg.yaw;
                mob.prevRotationYaw = msg.yaw;
                mob.rotationYawHead = msg.yaw;
                mob.prevRotationYawHead = msg.yaw;
                mob.renderYawOffset = msg.yaw;
                mob.prevRenderYawOffset = msg.yaw;
                mob.rotationPitch = msg.pitch;
                mob.prevRotationPitch = msg.pitch;

                float rad = msg.yaw * 0.017453292F;
                double sin = MathHelper.sin(rad);
                double cos = MathHelper.cos(rad);
                double speed = getSpeedForMob(mob);

                double mx = (msg.strafe * cos - msg.forward * sin) * speed;
                double mz = (msg.forward * cos + msg.strafe * sin) * speed;

                mob.motionX = mx;
                mob.motionZ = mz;

                if (isFlyingMob(mob)) {
                    mob.fallDistance = 0.0F;
                    double my = 0.0D;
                    if (msg.jump) {
                        my = (mob instanceof EntityDragon) ? 0.55D : 0.35D;
                    } else if (msg.sneak) {
                        my = (mob instanceof EntityDragon) ? -0.55D : -0.35D;
                    }
                    mob.motionY = my;
                    if (mob instanceof EntityDragon) {
                        // L'EnderDragon est deplace directement sans blocage de phase/IA
                        mob.noClip = true;
                        mob.setLocationAndAngles(mob.posX + mx, mob.posY + my, mob.posZ + mz, msg.yaw, msg.pitch);
                    } else {
                        mob.move(MoverType.SELF, mx, my, mz);
                    }
                } else {
                    // Mobs terrestres : saut manuel uniquement + gravite propre
                    if (msg.jump && mob.onGround) {
                        mob.motionY = 0.45D;
                        mob.onGround = false;
                    }
                    mob.move(MoverType.SELF, mx, mob.motionY, mz);
                    if (!mob.onGround) {
                        mob.motionY -= 0.08D;
                        mob.motionY *= 0.98D;
                    } else if (mob.motionY < 0.0D) {
                        mob.motionY = 0.0D;
                    }
                }
                mob.velocityChanged = true;
            });
            return null;
        }
    }
}
