package com.mysticscrolls.power.infection;

import com.mysticscrolls.entity.EntityInfectedCocoon;
import com.mysticscrolls.network.PacketAction;
import com.mysticscrolls.power.PlayerPowers;
import com.mysticscrolls.power.PowerSync;
import com.mysticscrolls.power.SkillUtils;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.dragon.phase.PhaseList;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.passive.EntityParrot;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;

import net.minecraftforge.event.entity.living.LivingHurtEvent;

/** Pouvoir 2 : Infection. Début, suivi et fin de la possession. */
public final class Possession {

    private Possession() {}

    public static void handleAction(EntityPlayerMP player, int type) {
        if (PlayerPowers.isPossessing(player)) {
            switch (type) {
                case PacketAction.SKILL_1: MobAttacks.mobAttackPrimary(player); break;
                case PacketAction.SKILL_2: MobAttacks.mobAttackSecondary(player); break;
                case PacketAction.EXIT_POSSESS: endPossession(player, true); break;
                default: break;
            }
        } else if (type == PacketAction.SKILL_1) {
            tryPossessLookedMob(player);
        }
    }

    private static void tryPossessLookedMob(EntityPlayerMP player) {
        EntityLivingBase target = SkillUtils.findLookedLiving(player, 14.0D);
        if (target instanceof EntityDragon) {
            SkillUtils.msg(player, "La possession de l'Ender Dragon est indisponible");
        } else if (target instanceof EntityLiving) {
            startPossession(player, (EntityLiving) target);
        } else {
            SkillUtils.msg(player, "Vise une créature ou un boss à moins de 14 blocs");
        }
    }

    public static void startPossession(EntityPlayerMP player, EntityLiving target) {
        if (PlayerPowers.isPossessing(player)) return;
        if (target == null || !target.isEntityAlive()) {
            return;
        }
        if (target instanceof EntityDragon) {
            SkillUtils.msg(player, "La possession de l'Ender Dragon est indisponible");
            return;
        }
        DragonMovement.clearVelocity(player.getUniqueID());

        WorldServer world = player.getServerWorld();
        double cx = player.posX;
        double cy = player.posY;
        double cz = player.posZ;
        int dim = world.provider.getDimension();

        EntityInfectedCocoon cocoon = new EntityInfectedCocoon(world, player, target, false);
        cocoon.setPositionAndRotation(cx, cy, cz, player.rotationYaw, 0.0F);
        world.spawnEntity(cocoon);

        CocoonChunkLoader.forceChunkFor(player, world, cocoon);

        // Cocon de transformation temporaire sur le mob
        EntityInfectedCocoon mobCocoon = new EntityInfectedCocoon(world, player, target, true);
        mobCocoon.setPositionAndRotation(target.posX, target.posY, target.posZ, target.rotationYaw, 0.0F);
        world.spawnEntity(mobCocoon);

        // Desactive l'IA autonome du mob/boss
        target.setAttackTarget(null);
        target.setRevengeTarget(null);
        target.getNavigator().clearPath();
        target.enablePersistence();
        if (target instanceof EntityDragon) {
            EntityDragon dragon = (EntityDragon) target;
            dragon.setNoAI(true);
            dragon.noClip = true;
            dragon.motionX = 0.0D;
            dragon.motionY = 0.0D;
            dragon.motionZ = 0.0D;
        } else {
            target.setNoAI(true);
        }
        if (target instanceof EntityParrot) {
            target.setNoGravity(true);
        }
        target.stepHeight = 0.6F;

        PlayerPowers.setSavedFlight(player, player.capabilities.allowFlying, player.capabilities.isFlying);
        PlayerPowers.setCocoonPos(player, cx, cy, cz, dim);
        PlayerPowers.setPossession(player, target.getEntityId(), cocoon.getEntityId());

        player.setInvisible(true);
        player.setEntityInvulnerable(true);
        syncPlayerToMob(player, target, true);

        world.playSound(null, cx, cy, cz,
                SoundEvents.ENTITY_SLIME_SQUISH, SoundCategory.PLAYERS, 1.4F, 0.5F);
        world.spawnParticle(EnumParticleTypes.SMOKE_LARGE, cx, cy + 1.0D, cz, 30, 0.5D, 0.8D, 0.5D, 0.05D);

        SkillUtils.msg(player, "Possession : " + target.getName() + " ([X] pour quitter)");
        PowerSync.sync(player, false);
    }

    public static void endPossession(EntityPlayerMP player, boolean killHost) {
        int mobId = PlayerPowers.getPossessedMobId(player);
        int cocoonId = PlayerPowers.getCocoonId(player);
        DragonMovement.clearVelocity(player.getUniqueID());

        // Lire AVANT clearPossession() qui remet ces valeurs a zero
        boolean hasCocoonPos = PlayerPowers.hasCocoonPos(player);
        double cx = PlayerPowers.getCocoonX(player);
        double cy = PlayerPowers.getCocoonY(player);
        double cz = PlayerPowers.getCocoonZ(player);
        int cdim = PlayerPowers.getCocoonDim(player);
        boolean origAllowFly = PlayerPowers.getSavedAllowFlying(player);
        boolean origIsFly = PlayerPowers.getSavedIsFlying(player);

        PlayerPowers.clearPossession(player);
        CocoonChunkLoader.releaseCocoonTicket(player.getUniqueID());

        WorldServer world = player.getServerWorld();
        Entity cocoonEntity = world.getEntityByID(cocoonId);
        if (cocoonEntity instanceof EntityInfectedCocoon) {
            player.setPositionAndUpdate(cocoonEntity.posX, cocoonEntity.posY, cocoonEntity.posZ);
            world.spawnParticle(EnumParticleTypes.SMOKE_LARGE, cocoonEntity.posX, cocoonEntity.posY + 1.0D, cocoonEntity.posZ,
                    35, 0.6D, 0.8D, 0.6D, 0.08D);
            world.playSound(null, cocoonEntity.posX, cocoonEntity.posY, cocoonEntity.posZ,
                    SoundEvents.ENTITY_SLIME_SQUISH, SoundCategory.PLAYERS, 1.4F, 0.7F);
            cocoonEntity.setDead();
        } else if (hasCocoonPos && cdim == world.provider.getDimension()) {
            player.setPositionAndUpdate(cx, cy, cz);
        }

        Entity mobEntity = world.getEntityByID(mobId);
        if (mobEntity instanceof EntityLivingBase) {
            boolean dragonHost = mobEntity instanceof EntityDragon;
            if (dragonHost) {
                EntityDragon dragon = (EntityDragon) mobEntity;
                dragon.noClip = true;
                dragon.setNoAI(false);
                dragon.motionX = 0.0D;
                dragon.motionY = 0.0D;
                dragon.motionZ = 0.0D;
                dragon.ringBufferIndex = -1;
                dragon.getPhaseManager().setPhase(PhaseList.HOLDING_PATTERN);
                for (double[] movementOffset : dragon.ringBuffer) {
                    movementOffset[0] = dragon.rotationYaw;
                    movementOffset[1] = dragon.posY;
                    movementOffset[2] = 0.0D;
                }
            } else {
                mobEntity.noClip = false;
                if (mobEntity instanceof EntityLiving) {
                    ((EntityLiving) mobEntity).setNoAI(false);
                }
            }
            if (mobEntity instanceof EntityParrot) {
                mobEntity.setNoGravity(false);
            }
            if (mobEntity.isEntityAlive() && killHost && !dragonHost) {
                EntityLivingBase living = (EntityLivingBase) mobEntity;
                living.attackEntityFrom(DamageSource.causePlayerDamage(player), Float.MAX_VALUE);
                if (living.isEntityAlive()) {
                    living.setHealth(0.0F);
                    living.onDeath(DamageSource.causePlayerDamage(player));
                }
            }
        }

        player.setInvisible(false);
        player.setEntityInvulnerable(false);
        player.noClip = player.isSpectator();
        if (!player.isCreative() && !player.isSpectator()) {
            player.capabilities.allowFlying = origAllowFly;
            player.capabilities.isFlying = origIsFly;
            player.sendPlayerAbilities();
        }
        player.fallDistance = 0.0F;
        SkillUtils.msg(player, "Fin de possession — Cocon ouvert");
        PowerSync.sync(player, false);
    }

    public static EntityLiving getControlledMob(EntityPlayerMP player) {
        Entity e = player.world.getEntityByID(PlayerPowers.getPossessedMobId(player));
        return (e instanceof EntityLiving && e.isEntityAlive()) ? (EntityLiving) e : null;
    }

    public static void syncPlayerToMob(EntityPlayerMP player, EntityLiving mob, boolean forceUpdate) {
        if (player == null || mob == null) return;
        boolean needsSync = forceUpdate || player.getDistanceSq(mob) > 4.0D;
        player.setPosition(mob.posX, mob.posY, mob.posZ);
        player.motionX = 0.0D;
        player.motionY = 0.0D;
        player.motionZ = 0.0D;
        player.fallDistance = 0.0F;
        player.noClip = true;
        if (!player.isCreative() && !player.isSpectator()
                && (player.capabilities.allowFlying || player.capabilities.isFlying)) {
            player.capabilities.allowFlying = false;
            player.capabilities.isFlying = false;
            player.sendPlayerAbilities();
        }
        if (needsSync) {
            player.connection.setPlayerLocation(
                    mob.posX, mob.posY, mob.posZ, player.rotationYaw, player.rotationPitch);
        }
    }

    /** Suivi à chaque tick serveur tant que le joueur possède un mob. */
    public static void tick(EntityPlayerMP player, WorldServer world, long time) {
        Entity mob = world.getEntityByID(PlayerPowers.getPossessedMobId(player));
        if (!(mob instanceof EntityLiving) || !mob.isEntityAlive()) {
            endPossession(player, true);
            return;
        }

        // Verification du cocon (maintenu charge par ticket ForgeChunkManager)
        Entity cocoon = world.getEntityByID(PlayerPowers.getCocoonId(player));
        if (cocoon != null) {
            if (!cocoon.isEntityAlive()) {
                endPossession(player, true);
                return;
            }
        } else if (PlayerPowers.hasCocoonPos(player)
                && PlayerPowers.getCocoonDim(player) == world.provider.getDimension()) {
            BlockPos cPos = new BlockPos(
                    PlayerPowers.getCocoonX(player),
                    PlayerPowers.getCocoonY(player),
                    PlayerPowers.getCocoonZ(player));
            if (world.isBlockLoaded(cPos)) {
                endPossession(player, true);
                return;
            }
        }

        EntityLiving livingMob = (EntityLiving) mob;
        boolean guardianLaserActive = false;
        if (livingMob instanceof EntityGuardian) {
            long fireAt = livingMob.getEntityData().getLong("mystic_guardian_fire_at");
            Entity target = world.getEntityByID(
                    livingMob.getEntityData().getInteger("mystic_guardian_target"));
            if (time < fireAt && target instanceof EntityLivingBase && target.isEntityAlive()) {
                livingMob.setNoAI(false);
                livingMob.setAttackTarget((EntityLivingBase) target);
                guardianLaserActive = true;
            } else {
                livingMob.getEntityData().setLong("mystic_guardian_fire_at", 0L);
                livingMob.getEntityData().setInteger("mystic_guardian_target", 0);
                livingMob.setNoAI(true);
                livingMob.setAttackTarget(null);
            }
        }
        if (livingMob instanceof EntityDragon) {
            livingMob.setNoAI(true);
            livingMob.noClip = true;
        } else if (!(livingMob instanceof EntityGuardian) && !livingMob.isAIDisabled()) {
            livingMob.setNoAI(true);
        }
        if (!guardianLaserActive) {
            livingMob.setAttackTarget(null);
            livingMob.getNavigator().clearPath();
        }
        if (livingMob instanceof EntitySpider) {
            livingMob.fallDistance = 0.0F;
            if (livingMob.collidedHorizontally) {
                livingMob.motionY = 0.42D;
            }
        }
        if ((livingMob instanceof net.minecraft.entity.passive.EntitySquid
                || livingMob instanceof EntityGuardian) && livingMob.isInWater()) {
            livingMob.motionX = 0.0D;
            livingMob.motionY = 0.0D;
            livingMob.motionZ = 0.0D;
        }

        // Le joueur suit invisiblement le mob pour charger les chunks partout dans le monde
        syncPlayerToMob(player, livingMob, false);
    }

    public static void spawnAuraParticles(EntityPlayerMP player, WorldServer world) {
        world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, player.posX, player.posY + 1.0D, player.posZ, 3, 0.3D, 0.6D, 0.3D, 0.01D);
    }

    public static void updateNoFall(EntityLivingBase entity) {
        long noFallUntil = entity.getEntityData().getLong("mystic_no_fall_until");
        if (noFallUntil > entity.world.getTotalWorldTime()) {
            entity.fallDistance = 0.0F;
        }
    }

    /** Annule les dégâts de chute après un bond ; true si l'événement est traité. */
    public static boolean cancelFallDamage(LivingHurtEvent event) {
        EntityLivingBase hurtEntity = event.getEntityLiving();
        if (event.getSource() == DamageSource.FALL
                && (hurtEntity instanceof EntitySpider
                    || hurtEntity instanceof EntitySlime
                    || hurtEntity instanceof EntityMagmaCube)
                && hurtEntity.getEntityData().getLong("mystic_no_fall_until")
                    > hurtEntity.world.getTotalWorldTime()) {
            event.setCanceled(true);
            hurtEntity.fallDistance = 0.0F;
            return true;
        }
        return false;
    }

    /** Remet le joueur en état s'il s'est déconnecté (ou a planté) pendant une possession. */
    public static void recoverAfterLogin(EntityPlayerMP player) {
    if (PlayerPowers.isPossessing(player)) {
        player.setInvisible(false);
        player.setEntityInvulnerable(false);
        player.noClip = player.isSpectator();
        if (!player.isCreative() && !player.isSpectator()) {
            player.capabilities.allowFlying = PlayerPowers.getSavedAllowFlying(player);
            player.capabilities.isFlying = PlayerPowers.getSavedIsFlying(player);
            player.sendPlayerAbilities();
        }
        if (PlayerPowers.hasCocoonPos(player)
                && PlayerPowers.getCocoonDim(player) == player.dimension) {
            player.setPositionAndUpdate(
                    PlayerPowers.getCocoonX(player),
                    PlayerPowers.getCocoonY(player),
                    PlayerPowers.getCocoonZ(player));
        }
        PlayerPowers.clearPossession(player);
    }
    }
}
