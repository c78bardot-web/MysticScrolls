package com.mysticscrolls.power.lightning;

import java.util.HashSet;
import java.util.Set;

import com.mysticscrolls.entity.EntityElectricBall;
import com.mysticscrolls.network.PacketAction;
import com.mysticscrolls.network.PacketBeam;
import com.mysticscrolls.power.PlayerPowers;
import com.mysticscrolls.power.Power;
import com.mysticscrolls.power.PowerSync;
import com.mysticscrolls.power.SkillUtils;
import com.mysticscrolls.registry.ModPotions;
import com.mysticscrolls.util.ItemUtils;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldServer;

import net.minecraftforge.event.entity.living.LivingHurtEvent;

/** Pouvoir 1 : la Foudre. */
public final class LightningSkills {

    private LightningSkills() {}

    public static final int SURCHARGE_TICKS = 20 * 20;
    // 20 s de surcharge
    public static final int WEAPONS_TICKS   = 60 * 20;
    // 60 s d'armes chargees
    public static final int STRIKE_CD_TICKS = 10 * 20;

    public static void handleAction(EntityPlayerMP player, int type, int value) {
        switch (type) {
            case PacketAction.SKILL_1: sphere(player, value); break;
            case PacketAction.SKILL_2: strike(player); break;
            case PacketAction.SKILL_3: selfCharge(player); break;
            case PacketAction.SKILL_4: laser(player); break;
            case PacketAction.SKILL_5: chargeWeapons(player); break;
            default: break;
        }
    }

    private static void sphere(EntityPlayerMP player, int chargeTicks) {
        if (PlayerPowers.timerLeft(player, "cd_sphere") > 0) return;
        int c = MathHelper.clamp(chargeTicks, 1, 40);
        float charge = c / 40.0F;

        EntityElectricBall ball = new EntityElectricBall(player.world, player);
        ball.setCharge(charge);
        ball.shoot(player, player.rotationPitch, player.rotationYaw, 0.0F, 1.4F + charge * 0.8F, 0.0F);
        player.world.spawnEntity(ball);

        player.world.playSound(null, player.posX, player.posY, player.posZ,
                SoundEvents.ENTITY_SNOWBALL_THROW, SoundCategory.PLAYERS, 1.0F, 0.6F + charge * 0.4F);
        PlayerPowers.setTimer(player, "cd_sphere", 8);
    }

    private static void strike(EntityPlayerMP player) {
        if (SkillUtils.isOnCooldown(player, "cd_strike", "Foudre ciblée")) return;
        RayTraceResult target = player.rayTrace(64.0D, 1.0F);
        if (target == null || target.typeOfHit == RayTraceResult.Type.MISS) {
            SkillUtils.msg(player, "Aucune cible à portée");
            return;
        }
        WorldServer world = player.getServerWorld();
        world.addWeatherEffect(new EntityLightningBolt(world, target.hitVec.x, target.hitVec.y, target.hitVec.z, false));
        PlayerPowers.setTimer(player, "cd_strike", STRIKE_CD_TICKS);
        PowerSync.sync(player, false);
    }

    private static void selfCharge(EntityPlayerMP player) {
        if (PlayerPowers.timerLeft(player, "cd_self") > 0) return;
        WorldServer world = player.getServerWorld();
        // Eclair purement visuel sur le joueur (0 degat, 0 feu)
        world.addWeatherEffect(new EntityLightningBolt(world, player.posX, player.posY, player.posZ, true));
        PlayerPowers.setTimer(player, "surcharge", SURCHARGE_TICKS);
        PlayerPowers.setTimer(player, "cd_self", 60);
        SkillUtils.msg(player, "Surchargé ! Lasers illimités pendant 20 s");
        PowerSync.sync(player, false);
    }

    private static void laser(EntityPlayerMP player) {
        if (PlayerPowers.timerLeft(player, "surcharge") <= 0) {
            SkillUtils.msg(player, "Il faut d'abord se surcharger");
            return;
        }
        if (PlayerPowers.timerLeft(player, "cd_laser") > 0) {
            return;
        }
        WorldServer world = player.getServerWorld();
        Vec3d eye = player.getPositionEyes(1.0F);
        Vec3d look = player.getLook(1.0F);
        Vec3d right = look.crossProduct(new Vec3d(0.0D, 1.0D, 0.0D)).normalize();
        Vec3d start = eye.add(look.scale(0.6D)).add(right.scale(0.28D)).add(0.0D, -0.25D, 0.0D);
        Vec3d far = eye.add(look.scale(48.0D));

        RayTraceResult hit = world.rayTraceBlocks(eye, far, false, true, false);
        Vec3d end = hit != null ? hit.hitVec : far;
        double length = eye.distanceTo(end);

        SkillUtils.sendBeam(world, start, end, PacketBeam.TYPE_LIGHTNING, 12);

        Set<Entity> alreadyHit = new HashSet<Entity>();
        for (double d = 0.5D; d <= length; d += 0.5D) {
            Vec3d pt = eye.add(look.scale(d));
            AxisAlignedBB box = new AxisAlignedBB(pt.x - 0.8D, pt.y - 0.8D, pt.z - 0.8D, pt.x + 0.8D, pt.y + 0.8D, pt.z + 0.8D);
            for (EntityLivingBase victim : world.getEntitiesWithinAABB(EntityLivingBase.class, box)) {
                if (victim == player || !alreadyHit.add(victim)) continue;
                victim.attackEntityFrom(DamageSource.causePlayerDamage(player), 20.0F);
                victim.setFire(4);
                victim.addPotionEffect(new PotionEffect(ModPotions.ELECTROCUTION, 160, 1));
            }
        }

        if (hit != null) {
            world.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, end.x, end.y, end.z, 2, 0.4D, 0.4D, 0.4D, 0.0D);
            AxisAlignedBB zone = new AxisAlignedBB(end.x - 3.0D, end.y - 3.0D, end.z - 3.0D, end.x + 3.0D, end.y + 3.0D, end.z + 3.0D);
            for (EntityLivingBase victim : world.getEntitiesWithinAABB(EntityLivingBase.class, zone)) {
                if (victim == player || !alreadyHit.add(victim)) continue;
                victim.attackEntityFrom(DamageSource.causePlayerDamage(player), 8.0F);
                victim.addPotionEffect(new PotionEffect(ModPotions.ELECTROCUTION, 100, 0));
            }
        }

        world.playSound(null, player.posX, player.posY, player.posZ,
                SoundEvents.ENTITY_LIGHTNING_THUNDER, SoundCategory.PLAYERS, 1.6F, 1.7F);
        world.playSound(null, player.posX, player.posY, player.posZ,
                SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.8F, 1.9F);

        // Aucun ralentissement + la surcharge reste active pour tirer d'autres lasers
        PlayerPowers.setTimer(player, "cd_laser", 20);
    }

    private static void chargeWeapons(EntityPlayerMP player) {
        if (PlayerPowers.timerLeft(player, "cd_weapons") > 0) return;
        PlayerPowers.setTimer(player, "weapons", WEAPONS_TICKS);
        PlayerPowers.setTimer(player, "cd_weapons", 20);
        player.world.playSound(null, player.posX, player.posY, player.posZ,
                SoundEvents.ENTITY_LIGHTNING_IMPACT, SoundCategory.PLAYERS, 0.7F, 1.8F);
        SkillUtils.msg(player, "Halo électrique actif sur les armes (60 s)");
        PowerSync.sync(player, false);
    }

    /** Effets passifs, à chaque tick serveur. */
    public static void tickEffects(EntityPlayerMP player, WorldServer world, long time, Power active) {
        if (active == Power.LIGHTNING) {
            if (time % 3 == 0 && PlayerPowers.timerLeft(player, "surcharge") > 0) {
                world.spawnParticle(EnumParticleTypes.CRIT_MAGIC, player.posX, player.posY + 1.0D, player.posZ, 6, 0.4D, 0.7D, 0.4D, 0.05D);
                world.spawnParticle(EnumParticleTypes.END_ROD, player.posX, player.posY + 1.0D, player.posZ, 1, 0.4D, 0.7D, 0.4D, 0.02D);
            }
            if (PlayerPowers.timerLeft(player, "weapons") > 0) {
                if (time % 10 == 0) {
                    player.addPotionEffect(new PotionEffect(MobEffects.HASTE, 30, 1, true, false));
                }
                if (time % 5 == 0 && ItemUtils.isToolOrWeapon(player.getHeldItemMainhand())) {
                    world.spawnParticle(EnumParticleTypes.END_ROD, player.posX, player.posY + 1.2D, player.posZ, 1, 0.3D, 0.25D, 0.3D, 0.01D);
                }
            }
        }
    }

    /** Électrocute la cible frappée avec une arme chargée. */
    public static void onWeaponHit(LivingHurtEvent event) {
        Entity source = event.getSource().getTrueSource();
        if (source instanceof EntityPlayer) {
            EntityPlayer attacker = (EntityPlayer) source;
            if (!attacker.world.isRemote && event.getEntityLiving() != attacker
                    && event.getSource().getImmediateSource() == source
                    && PlayerPowers.getActive(attacker) == Power.LIGHTNING
                    && PlayerPowers.timerLeft(attacker, "weapons") > 0
                    && ItemUtils.isToolOrWeapon(attacker.getHeldItemMainhand())) {
                event.getEntityLiving().addPotionEffect(new PotionEffect(ModPotions.ELECTROCUTION, 120, 0));
                ((WorldServer) attacker.world).spawnParticle(EnumParticleTypes.CRIT_MAGIC,
                        event.getEntityLiving().posX, event.getEntityLiving().posY + event.getEntityLiving().height * 0.5D,
                        event.getEntityLiving().posZ, 12, 0.3D, 0.4D, 0.3D, 0.25D);
            }
        }
    }
}
