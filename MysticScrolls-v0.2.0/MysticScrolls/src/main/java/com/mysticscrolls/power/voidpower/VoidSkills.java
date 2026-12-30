package com.mysticscrolls.power.voidpower;

import com.mysticscrolls.entity.EntityVoidSingularity;
import com.mysticscrolls.network.PacketAction;
import com.mysticscrolls.network.PacketBeam;
import com.mysticscrolls.power.PlayerPowers;
import com.mysticscrolls.power.Power;
import com.mysticscrolls.power.PowerSync;
import com.mysticscrolls.power.SkillUtils;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldServer;

import net.minecraftforge.event.entity.living.LivingHurtEvent;

/** Pouvoir 3 : le Vide (distorsion spatiale et gravité). */
public final class VoidSkills {

    private VoidSkills() {}

    public static void handleAction(EntityPlayerMP player, int type) {
        switch (type) {
            case PacketAction.SKILL_1: voidRiftSlash(player); break;
            case PacketAction.SKILL_2: voidSwapOrBlink(player); break;
            case PacketAction.SKILL_3: voidSingularity(player); break;
            case PacketAction.SKILL_4: voidStasis(player); break;
            case PacketAction.SKILL_5: voidWalk(player); break;
            default: break;
        }
    }

    /** [R] Dechirure Spatiale : tranche l'espace, attire les ennemis et aspire le butin. */
    private static void voidRiftSlash(EntityPlayerMP player) {
        if (PlayerPowers.timerLeft(player, "cd_void_slash") > 0) return;
        WorldServer world = player.getServerWorld();
        Vec3d eye = player.getPositionEyes(1.0F);
        Vec3d look = player.getLook(1.0F);
        Vec3d right = look.crossProduct(new Vec3d(0.0D, 1.0D, 0.0D)).normalize();

        // Trace une entaille diagonale dans l'espace devant le joueur
        Vec3d center = eye.add(look.scale(4.5D));
        Vec3d slashStart = center.subtract(right.scale(2.6D)).add(0.0D, 1.4D, 0.0D);
        Vec3d slashEnd   = center.add(right.scale(2.6D)).add(0.0D, -1.4D, 0.0D);
        SkillUtils.sendBeam(world, slashStart, slashEnd, PacketBeam.TYPE_VOID_SLASH, 10);

        AxisAlignedBB zone = new AxisAlignedBB(eye.x, eye.y, eye.z, eye.x, eye.y, eye.z)
                .expand(look.x * 16.0D, look.y * 16.0D, look.z * 16.0D).grow(2.5D);

        for (Entity e : world.getEntitiesWithinAABBExcludingEntity(player, zone)) {
            if (e instanceof EntityLivingBase) {
                EntityLivingBase target = (EntityLivingBase) e;
                target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(player, player), 12.0F);
                target.addPotionEffect(new PotionEffect(MobEffects.WITHER, 80, 1));
                // Attire la cible vers le joueur
                target.motionX = (player.posX - target.posX) * 0.25D;
                target.motionY = 0.25D;
                target.motionZ = (player.posZ - target.posZ) * 0.25D;
                target.velocityChanged = true;
            } else if (e instanceof EntityItem || e instanceof EntityXPOrb) {
                // Teleporte le butin directement sur le joueur
                e.setPositionAndUpdate(player.posX, player.posY + 0.5D, player.posZ);
            }
        }

        world.playSound(null, player.posX, player.posY, player.posZ,
                SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.PLAYERS, 1.2F, 1.6F);
        PlayerPowers.setTimer(player, "cd_void_slash", 18);
    }

    /** [G] Transposition : echange de place avec une entite ou traverse les murs. */
    private static void voidSwapOrBlink(EntityPlayerMP player) {
        if (SkillUtils.isOnCooldown(player, "cd_void_swap", "Transposition")) return;
        WorldServer world = player.getServerWorld();
        Vec3d eye = player.getPositionEyes(1.0F);
        Vec3d look = player.getLook(1.0F);

        // 1. Cherche une entite vivante sur la ligne de visee pour echanger de place
        EntityLivingBase swapTarget = SkillUtils.findLookedLiving(player, 24.0D);
        if (swapTarget != null) {
            double px = player.posX, py = player.posY, pz = player.posZ;
            double tx = swapTarget.posX, ty = swapTarget.posY, tz = swapTarget.posZ;

            world.spawnParticle(EnumParticleTypes.PORTAL, px, py + 1.0D, pz, 40, 0.5D, 0.8D, 0.5D, 0.2D);
            world.spawnParticle(EnumParticleTypes.PORTAL, tx, ty + 1.0D, tz, 40, 0.5D, 0.8D, 0.5D, 0.2D);

            player.setPositionAndUpdate(tx, ty, tz);
            swapTarget.setPositionAndUpdate(px, py, pz);
            swapTarget.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 60, 0));
            swapTarget.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 60, 2));

            world.playSound(null, tx, ty, tz, SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.PLAYERS, 1.3F, 0.8F);
            SkillUtils.msg(player, "Transposition avec " + swapTarget.getName() + " !");
            PlayerPowers.setTimer(player, "cd_void_swap", 80); // 4 s
            return;
        }

        // 2. Sinon, traverse l'espace / les obstacles jusqu'a 16 blocs
        Vec3d dest = eye.add(look.scale(14.0D));
        BlockPos pos = new BlockPos(dest.x, dest.y, dest.z);
        for (int i = 0; i < 6; i++) {
            if (world.isAirBlock(pos) && world.isAirBlock(pos.up())) break;
            pos = pos.up();
        }
        world.spawnParticle(EnumParticleTypes.PORTAL, player.posX, player.posY + 1.0D, player.posZ, 35, 0.5D, 0.8D, 0.5D, 0.2D);
        player.setPositionAndUpdate(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        player.fallDistance = 0.0F;
        world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.PLAYERS, 1.2F, 1.2F);
        PlayerPowers.setTimer(player, "cd_void_swap", 80);
    }

    /** [V] Puits Gravitationnel : ouvre un trou noir qui attire et ecrase les ennemis. */
    private static void voidSingularity(EntityPlayerMP player) {
        if (SkillUtils.isOnCooldown(player, "cd_void_sing", "Puits gravitationnel")) return;
        RayTraceResult target = player.rayTrace(28.0D, 1.0F);
        Vec3d pos = (target != null && target.typeOfHit != RayTraceResult.Type.MISS)
                ? target.hitVec.add(0.0D, 1.5D, 0.0D)
                : player.getPositionEyes(1.0F).add(player.getLook(1.0F).scale(9.0D));

        WorldServer world = player.getServerWorld();
        EntityVoidSingularity sing = new EntityVoidSingularity(world, player);
        sing.setPosition(pos.x, pos.y, pos.z);
        world.spawnEntity(sing);

        world.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.PLAYERS, 0.7F, 1.8F);
        PlayerPowers.setTimer(player, "cd_void_sing", 200); // 10 s
        SkillUtils.msg(player, "Puits gravitationnel ouvert !");
    }

    /** [B] Stase Dimensionnelle : fige les ennemis en apesanteur puis les ecrase au sol. */
    private static void voidStasis(EntityPlayerMP player) {
        if (SkillUtils.isOnCooldown(player, "cd_void_stasis", "Stase")) return;
        WorldServer world = player.getServerWorld();
        AxisAlignedBB area = player.getEntityBoundingBox().grow(10.0D);
        int count = 0;
        for (EntityLivingBase target : world.getEntitiesWithinAABB(EntityLivingBase.class, area)) {
            if (target == player) continue;
            // Marque l'entite en stase pendant 80 ticks (4 s)
            target.getEntityData().setLong("mystic_stasis_until", world.getTotalWorldTime() + 80L);
            target.motionY = 0.35D;
            target.velocityChanged = true;
            count++;
        }
        world.spawnParticle(EnumParticleTypes.DRAGON_BREATH, player.posX, player.posY + 1.0D, player.posZ, 60, 4.0D, 1.5D, 4.0D, 0.05D);
        world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_ILLAGER_CAST_SPELL, SoundCategory.PLAYERS, 1.3F, 0.5F);
        PlayerPowers.setTimer(player, "cd_void_stasis", 220); // 11 s
        SkillUtils.msg(player, count > 0 ? ("Stase dimensionnelle (" + count + " cibles figées)") : "Onde de stase libérée");
    }

    /** [N] Marche du Neant : vol libre intangible pendant 8 secondes. */
    private static void voidWalk(EntityPlayerMP player) {
        if (SkillUtils.isOnCooldown(player, "cd_void_walk", "Marche du Néant")) return;
        PlayerPowers.setTimer(player, "void_walk", 160);    // 8 s
        PlayerPowers.setTimer(player, "cd_void_walk", 240); // 12 s
        player.capabilities.allowFlying = true;
        player.capabilities.isFlying = true;
        player.sendPlayerAbilities();
        player.addPotionEffect(new PotionEffect(MobEffects.INVISIBILITY, 160, 0, false, false));
        player.world.playSound(null, player.posX, player.posY, player.posZ,
                SoundEvents.ENTITY_ENDERDRAGON_FLAP, SoundCategory.PLAYERS, 1.1F, 0.6F);
        SkillUtils.msg(player, "Marche du Néant activée (8 s de vol astral)");
        PowerSync.sync(player, false);
    }

    /**
     * Vol de la Marche du Néant. Attention : la branche « else » s'applique à TOUS les joueurs
     * hors créatif/spectateur, quel que soit leur pouvoir (comportement d'origine conservé).
     */
    public static void tickWalk(EntityPlayerMP player, WorldServer world, long time, Power active) {
        int voidWalkLeft = PlayerPowers.timerLeft(player, "void_walk");
        if (active == Power.VOID && voidWalkLeft > 0) {
            player.fallDistance = 0.0F;
            if (!player.capabilities.allowFlying) {
                player.capabilities.allowFlying = true;
                player.sendPlayerAbilities();
            }
            if (time % 3 == 0) {
                world.spawnParticle(EnumParticleTypes.PORTAL, player.posX, player.posY + 0.5D, player.posZ, 5, 0.4D, 0.4D, 0.4D, 0.05D);
            }
        } else if (!player.isCreative() && !player.isSpectator() && player.capabilities.allowFlying) {
            player.capabilities.allowFlying = false;
            player.capabilities.isFlying = false;
            player.sendPlayerAbilities();
        }
    }

    /** Maintien en apesanteur des ennemis figés par la Stase Dimensionnelle. */
    public static void updateStasis(EntityLivingBase entity) {
        long until = entity.getEntityData().getLong("mystic_stasis_until");
        if (until > 0L) {
            long now = entity.world.getTotalWorldTime();
            if (now < until) {
                entity.motionX = 0.0D;
                entity.motionY = 0.02D;
                entity.motionZ = 0.0D;
                entity.fallDistance = 0.0F;
                entity.velocityChanged = true;
            } else {
                // Fin de stase : projection violente au sol
                entity.getEntityData().setLong("mystic_stasis_until", 0L);
                entity.motionY = -1.4D;
                entity.velocityChanged = true;
                entity.attackEntityFrom(DamageSource.FALL, 8.0F);
            }
        }
    }

    /** Immunité aux projectiles pendant la Marche du Néant. */
    public static void cancelProjectileDamage(LivingHurtEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayerMP) {
            EntityPlayerMP defender = (EntityPlayerMP) event.getEntityLiving();
            if (PlayerPowers.getActive(defender) == Power.VOID
                    && PlayerPowers.timerLeft(defender, "void_walk") > 0
                    && event.getSource().isProjectile()) {
                event.setCanceled(true);
            }
        }
    }
}
