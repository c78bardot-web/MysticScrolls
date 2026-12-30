package com.mysticscrolls.client.gui;

import com.mysticscrolls.client.ClientState;
import com.mysticscrolls.power.Power;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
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
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityStray;
import net.minecraft.entity.monster.EntityWitch;

/** Nombre et noms des sorts selon le pouvoir ou le mob. */
public final class MobSkillNames {

    private MobSkillNames() {}

    public static int getMaxSkills(Minecraft mc) {
        if (ClientState.active == Power.LIGHTNING.getId() || ClientState.active == Power.VOID.getId()) {
            return 5;
        }
        if (ClientState.active == Power.INFECTION.getId()) {
            if (ClientState.possessedMobId > 0 && mc.world != null) {
                Entity host = mc.world.getEntityByID(ClientState.possessedMobId);
                if (host instanceof EntityLivingBase) {
                    return getMobSkill2Name((EntityLivingBase) host) != null ? 3 : 2;
                }
            }
            return 1;
        }
        return 0;
    }

    public static String getMobSkill1Name(EntityLivingBase mob) {
        if (mob instanceof EntityDragon)   return "Boule de feu du Dragon";
        if (mob instanceof EntityWither)   return "Crâne de Wither";
        if (mob instanceof EntityCreeper)  return "Explosion (Suicide)";
        if (mob instanceof EntitySkeleton || mob instanceof EntityStray) return "Tir à l'arc";
        if (mob instanceof EntityBlaze)    return "Boule de feu";
        if (mob instanceof EntityGhast)    return "Boule explosive";
        if (mob instanceof EntityWitch)    return "Potion de dégâts";
        if (mob instanceof EntityGuardian) return "Rayon laser marin";
        if (mob instanceof EntityShulker)  return "Projectile lévitant";
        if (mob instanceof EntityEvoker)   return "Mâchoires d'évocateur";
        return "Attaque de mêlée";
    }

    public static String getMobSkill2Name(EntityLivingBase mob) {
        if (mob instanceof EntityDragon)   return "Charge aérienne";
        if (mob instanceof EntityWither)   return "Crâne bleu perforant";
        if (mob instanceof EntityShulker) return "Ouvrir / fermer la carapace";
        if (mob instanceof EntityEnderman) return "Téléportation";
        if (mob instanceof EntityWitch)    return "Potion de soin";
        if (mob instanceof EntityEvoker)   return "Invoquer des Vex";
        if (mob instanceof EntitySpider || mob instanceof EntitySlime || mob instanceof EntityMagmaCube) return "Bond / Grand saut";
        return null;
    }
}
