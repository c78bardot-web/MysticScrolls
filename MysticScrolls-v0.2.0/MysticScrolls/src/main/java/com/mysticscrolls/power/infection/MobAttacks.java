package com.mysticscrolls.power.infection;

import com.mysticscrolls.power.PlayerPowers;
import com.mysticscrolls.power.SkillUtils;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityEvoker;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntityShulker;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityStray;
import net.minecraft.entity.monster.EntityVex;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.passive.EntityLlama;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityDragonFireball;
import net.minecraft.entity.projectile.EntityEvokerFangs;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.entity.projectile.EntityLlamaSpit;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntityShulkerBullet;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.PotionTypes;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldServer;

/** Attaques vanilla du mob ou boss possédé. */
public final class MobAttacks {

    private MobAttacks() {}

    // ---- Vraies attaques et capacites vanilla du mob/boss possede ----
    
    public static void mobAttackPrimary(EntityPlayerMP player) {
        EntityLiving mob = Possession.getControlledMob(player);
        if (mob == null || PlayerPowers.timerLeft(player, "cd_mob_1") > 0) return;
        WorldServer world = player.getServerWorld();
        Vec3d look = (mob instanceof EntityDragon) ? player.getLook(1.0F) : mob.getLookVec();
        mob.swingArm(EnumHand.MAIN_HAND);

        // 1. Ender Dragon : Boule de feu du Dragon
        if (mob instanceof EntityDragon) {
            Vec3d head = mob.getPositionEyes(1.0F).add(look.scale(3.5D));
            EntityDragonFireball dfb = new EntityDragonFireball(world, mob, look.x * 2.0D, look.y * 2.0D, look.z * 2.0D);
            dfb.setPosition(head.x, head.y, head.z);
            world.spawnEntity(dfb);
            world.playSound(null, mob.posX, mob.posY, mob.posZ, SoundEvents.ENTITY_ENDERDRAGON_SHOOT, SoundCategory.HOSTILE, 2.0F, 1.0F);
            PlayerPowers.setTimer(player, "cd_mob_1", 18);
            return;
        }
        // 2. Wither : Crane de Wither noir
        if (mob instanceof EntityWither) {
            Vec3d head = mob.getPositionEyes(1.0F).add(look.scale(1.5D));
            EntityWitherSkull skull = new EntityWitherSkull(world, mob, look.x * 2.2D, look.y * 2.2D, look.z * 2.2D);
            skull.setPosition(head.x, head.y, head.z);
            world.spawnEntity(skull);
            world.playSound(null, mob.posX, mob.posY, mob.posZ, SoundEvents.ENTITY_WITHER_SHOOT, SoundCategory.HOSTILE, 1.5F, 1.0F);
            PlayerPowers.setTimer(player, "cd_mob_1", 14);
            return;
        }
        // 3. Creeper : Explosion native
        if (mob instanceof EntityCreeper) {
            float power = ((EntityCreeper) mob).getPowered() ? 6.0F : 3.0F;
            world.createExplosion(mob, mob.posX, mob.posY, mob.posZ, power, false);
            Possession.endPossession(player, true);
            return;
        }
        // 4. Squelette / Stray : Tir d'arc
        if (mob instanceof EntitySkeleton || mob instanceof EntityStray) {
            EntityTippedArrow arrow = new EntityTippedArrow(world, mob);
            if (mob instanceof EntityStray) {
                arrow.addEffect(new PotionEffect(MobEffects.SLOWNESS, 600, 0));
            }
            arrow.shoot(mob, mob.rotationPitch, mob.rotationYaw, 0.0F, 2.2F, 1.0F);
            world.spawnEntity(arrow);
            world.playSound(null, mob.posX, mob.posY, mob.posZ, SoundEvents.ENTITY_SKELETON_SHOOT, SoundCategory.HOSTILE, 1.0F, 1.0F);
            PlayerPowers.setTimer(player, "cd_mob_1", 16);
            return;
        }
        // 5. Blaze : Boule de feu incendiaire
        if (mob instanceof EntityBlaze) {
            EntitySmallFireball sfb = new EntitySmallFireball(world, mob, look.x * 2.0D, look.y * 2.0D, look.z * 2.0D);
            sfb.posY = mob.posY + mob.height * 0.6D;
            world.spawnEntity(sfb);
            world.playSound(null, mob.posX, mob.posY, mob.posZ, SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.HOSTILE, 1.0F, 1.0F);
            PlayerPowers.setTimer(player, "cd_mob_1", 12);
            return;
        }
        // 6. Ghast : Boule de feu explosive
        if (mob instanceof EntityGhast) {
            Vec3d mouth = mob.getPositionEyes(1.0F).add(look.scale(2.5D));
            EntityLargeFireball lfb = new EntityLargeFireball(world, mob, look.x * 2.0D, look.y * 2.0D, look.z * 2.0D);
            lfb.setPosition(mouth.x, mouth.y, mouth.z);
            lfb.explosionPower = 2;
            world.spawnEntity(lfb);
            world.playSound(null, mob.posX, mob.posY, mob.posZ, SoundEvents.ENTITY_GHAST_SHOOT, SoundCategory.HOSTILE, 2.0F, 1.0F);
            PlayerPowers.setTimer(player, "cd_mob_1", 25);
            return;
        }
        // 7. Sorciere : Potion jetable de degats/poison
        if (mob instanceof EntityWitch) {
            ItemStack potion = PotionUtils.addPotionToItemStack(new ItemStack(Items.SPLASH_POTION), PotionTypes.HARMING);
            EntityPotion ep = new EntityPotion(world, mob, potion);
            ep.shoot(mob, mob.rotationPitch, mob.rotationYaw, -10.0F, 1.1F, 1.0F);
            world.spawnEntity(ep);
            world.playSound(null, mob.posX, mob.posY, mob.posZ, SoundEvents.ENTITY_WITCH_THROW, SoundCategory.HOSTILE, 1.0F, 1.0F);
            PlayerPowers.setTimer(player, "cd_mob_1", 22);
            return;
        }
        // 8. Gardien / Ancien Gardien : Rayon laser aquatique
        if (mob instanceof EntityGuardian) {
            EntityLivingBase target = SkillUtils.findLookedLiving(player, 16.0D);
            if (target == null || target == mob || target == player) return;
            mob.setNoAI(false);
            mob.setAttackTarget(target);
            mob.getEntityData().setInteger("mystic_guardian_target", target.getEntityId());
            mob.getEntityData().setLong("mystic_guardian_fire_at", world.getTotalWorldTime() + 90L);
            PlayerPowers.setTimer(player, "cd_mob_1", 100);
            return;
        }
        // 9. Shulker : Projectile a tete chercheuse
        if (mob instanceof EntityShulker) {
            EntityLivingBase target = SkillUtils.findLookedLiving(player, 24.0D);
            if (target != null && target != mob) {
                ((EntityShulker) mob).setPeek((byte) 100);
                ((EntityShulker) mob).updateArmorModifier(100);
                EntityShulkerBullet bullet = new EntityShulkerBullet(world, mob, target, EnumFacing.Axis.Y);
                world.spawnEntity(bullet);
                world.playSound(null, mob.posX, mob.posY, mob.posZ, SoundEvents.ENTITY_SHULKER_SHOOT, SoundCategory.HOSTILE, 1.0F, 1.0F);
            }
            PlayerPowers.setTimer(player, "cd_mob_1", 20);
            return;
        }
        // 10. Evocateur : Machoires d'evocateur
        if (mob instanceof EntityEvoker) {
            for (int i = 1; i <= 8; i++) {
                double fx = mob.posX + look.x * i * 1.3D;
                double fz = mob.posZ + look.z * i * 1.3D;
                world.spawnEntity(new EntityEvokerFangs(world, fx, mob.posY, fz, mob.rotationYaw, i * 2, mob));
            }
            PlayerPowers.setTimer(player, "cd_mob_1", 30);
            return;
        }
        // 11. Bonhomme de neige / Lama
        if (mob instanceof EntitySnowman) {
            EntitySnowball sb = new EntitySnowball(world, mob);
            sb.shoot(mob, mob.rotationPitch, mob.rotationYaw, 0.0F, 1.6F, 1.0F);
            world.spawnEntity(sb);
            PlayerPowers.setTimer(player, "cd_mob_1", 6);
            return;
        }
        if (mob instanceof EntityLlama) {
            EntityLlamaSpit spit = new EntityLlamaSpit(world);
            spit.setPosition(mob.posX + look.x, mob.posY + mob.getEyeHeight(), mob.posZ + look.z);
            spit.shoot(look.x, look.y, look.z, 1.5F, 1.0F);
            world.spawnEntity(spit);
            PlayerPowers.setTimer(player, "cd_mob_1", 15);
            return;
        }

        // 12. Attaque de melee vanilla authentique (Zombie, Husk, Pigman, Araignee, Golem, Enderman, Loup, etc.)
        double reachDist = Math.max(2.6D, mob.width * 1.6D + 1.4D);
        AxisAlignedBB reach = mob.getEntityBoundingBox().grow(1.2D).offset(look.x * reachDist * 0.6D, 0.0D, look.z * reachDist * 0.6D);
        for (EntityLivingBase target : world.getEntitiesWithinAABB(EntityLivingBase.class, reach)) {
            if (target == mob || target == player) continue;
            // Utilise la methode native du mob (degats exacts + effets natifs : faim, poison, projection golem, etc.)
            boolean hit = mob.attackEntityAsMob(target);
            if (!hit) {
                target.attackEntityFrom(DamageSource.causeMobDamage(mob), 4.0F);
            }
        }
        PlayerPowers.setTimer(player, "cd_mob_1", 12);
    }

    /** Capacite secondaire native (uniquement pour les mobs qui en ont une vraie en jeu). */
    public static void mobAttackSecondary(EntityPlayerMP player) {
        EntityLiving mob = Possession.getControlledMob(player);
        if (mob == null || PlayerPowers.timerLeft(player, "cd_mob_2") > 0) return;
        WorldServer world = player.getServerWorld();
        Vec3d look = (mob instanceof EntityDragon) ? player.getLook(1.0F) : mob.getLookVec();

        if (mob instanceof EntityDragon) {
            // Charge aerienne et battement d'ailes
            mob.motionX = look.x * 2.2D;
            mob.motionY = look.y * 1.5D;
            mob.motionZ = look.z * 2.2D;
            mob.velocityChanged = true;
            world.playSound(null, mob.posX, mob.posY, mob.posZ, SoundEvents.ENTITY_ENDERDRAGON_GROWL, SoundCategory.HOSTILE, 2.0F, 1.0F);
            PlayerPowers.setTimer(player, "cd_mob_2", 50);
        } else if (mob instanceof EntityWither) {
            // Crane bleu perforant (invulnerable)
            Vec3d head = mob.getPositionEyes(1.0F).add(look.scale(1.5D));
            EntityWitherSkull blueSkull = new EntityWitherSkull(world, mob, look.x * 2.0D, look.y * 2.0D, look.z * 2.0D);
            blueSkull.setPosition(head.x, head.y, head.z);
            blueSkull.setInvulnerable(false);
            world.spawnEntity(blueSkull);
            PlayerPowers.setTimer(player, "cd_mob_2", 60);
        } else if (mob instanceof EntityShulker) {
            EntityShulker shulker = (EntityShulker) mob;
            boolean closing = shulker.getPeek() > 0;
            shulker.setPeek((byte) (closing ? 0 : 100));
            world.playSound(null, mob.posX, mob.posY, mob.posZ,
                    closing ? SoundEvents.ENTITY_SHULKER_CLOSE : SoundEvents.ENTITY_SHULKER_OPEN,
                    SoundCategory.HOSTILE, 1.0F, 1.0F);
            PlayerPowers.setTimer(player, "cd_mob_2", 12);
        } else if (mob instanceof EntityEnderman) {
            // Teleportation vanilla
            Vec3d eye = mob.getPositionEyes(1.0F);
            Vec3d far = eye.add(look.scale(16.0D));
            RayTraceResult hit = world.rayTraceBlocks(eye, far, false, true, false);
            Vec3d dest = hit != null ? hit.hitVec.subtract(look) : far;
            mob.setPositionAndUpdate(dest.x, dest.y, dest.z);
            world.playSound(null, mob.posX, mob.posY, mob.posZ, SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.HOSTILE, 1.0F, 1.0F);
            PlayerPowers.setTimer(player, "cd_mob_2", 50);
        } else if (mob instanceof EntityWitch) {
            // Potion de soin vanilla
            mob.heal(8.0F);
            world.playSound(null, mob.posX, mob.posY, mob.posZ, SoundEvents.ENTITY_WITCH_DRINK, SoundCategory.HOSTILE, 1.0F, 1.0F);
            world.spawnParticle(EnumParticleTypes.HEART, mob.posX, mob.posY + mob.height, mob.posZ, 6, 0.3D, 0.3D, 0.3D, 0.0D);
            PlayerPowers.setTimer(player, "cd_mob_2", 70);
        } else if (mob instanceof EntityEvoker) {
            // Invocation de Vexes
            for (int i = 0; i < 2; i++) {
                EntityVex vex = new EntityVex(world);
                vex.setPosition(mob.posX + (i == 0 ? 1.0D : -1.0D), mob.posY + 1.0D, mob.posZ);
                world.spawnEntity(vex);
            }
            PlayerPowers.setTimer(player, "cd_mob_2", 120);
        } else if (mob instanceof EntitySpider || mob instanceof EntitySlime || mob instanceof EntityMagmaCube) {
            // Bond d'araignee / grand saut de Slime
            mob.getEntityData().setLong("mystic_no_fall_until", world.getTotalWorldTime() + 40L);
            mob.fallDistance = 0.0F;
            mob.motionX = look.x * 1.15D;
            mob.motionY = 0.65D;
            mob.motionZ = look.z * 1.15D;
            mob.velocityChanged = true;
            PlayerPowers.setTimer(player, "cd_mob_2", 30);
        }
    }
}
