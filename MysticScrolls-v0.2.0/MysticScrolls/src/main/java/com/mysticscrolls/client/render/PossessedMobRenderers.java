package com.mysticscrolls.client.render;

import java.util.function.Supplier;

import net.minecraft.client.model.*;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.*;
import net.minecraft.entity.projectile.EntityWitherSkull;

import net.minecraftforge.fml.client.registry.RenderingRegistry;

/** Un mob par ligne : classe, modèle, taille de l'ombre, texture. */
public final class PossessedMobRenderers {

    private PossessedMobRenderers() {}

    public static void register() {
        RenderingRegistry.registerEntityRenderingHandler(EntityWither.class, PossessedWitherRenderers.PossessedWither::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityWitherSkull.class, PossessedWitherRenderers.PossessedWitherSkull::new);

        simple(EntityZombie.class, ModelZombie::new, 0.5F, "zombie/zombie.png");
        simple(EntityHusk.class, ModelZombie::new, 0.5F, "zombie/husk.png");
        held(EntitySkeleton.class, ModelSkeleton::new, 0.5F, "skeleton/skeleton.png");
        held(EntityStray.class, ModelSkeleton::new, 0.5F, "skeleton/stray.png");
        held(EntityWitherSkeleton.class, ModelSkeleton::new, 0.5F, "skeleton/wither_skeleton.png");
        simple(EntityCreeper.class, ModelCreeper::new, 0.5F, "creeper/creeper.png");
        simple(EntitySpider.class, ModelSpider::new, 0.65F, "spider/spider.png");
        simple(EntityCaveSpider.class, ModelSpider::new, 0.65F, "spider/cave_spider.png");
        simple(EntityEnderman.class, () -> new ModelEnderman(0.0F), 0.5F, "enderman/enderman.png");
        simple(EntityPigZombie.class, ModelZombie::new, 0.5F, "zombie_pigman.png");
        simple(EntityWitch.class, () -> new ModelWitch(0.0F), 0.5F, "witch.png");
        simple(EntityEvoker.class, () -> new ModelIllager(0.0F, 0.0F, 64, 64), 0.5F, "illager/evoker.png");
        held(EntityVindicator.class, () -> new ModelIllager(0.0F, 0.0F, 64, 64), 0.5F, "illager/vindicator.png");
        held(EntityVex.class, ModelVex::new, 0.3F, "illager/vex.png");
        simple(EntityCow.class, ModelCow::new, 0.7F, "cow/cow.png");
        simple(EntityMooshroom.class, ModelCow::new, 0.7F, "cow/mooshroom.png");
        simple(EntityPig.class, ModelPig::new, 0.7F, "pig/pig.png");
        simple(EntityChicken.class, ModelChicken::new, 0.3F, "chicken.png");
        simple(EntityWolf.class, ModelWolf::new, 0.5F, "wolf/wolf.png");
        simple(EntitySheep.class, ModelSheep2::new, 0.7F, "sheep/sheep.png");
        simple(EntityHorse.class, ModelHorse::new, 0.75F, "horse/horse_brown.png");
        simple(EntityDonkey.class, ModelHorse::new, 0.75F, "horse/donkey.png");
        simple(EntityMule.class, ModelHorse::new, 0.75F, "horse/mule.png");
        simple(EntitySkeletonHorse.class, ModelHorse::new, 0.75F, "horse/horse_skeleton.png");
        simple(EntityBlaze.class, ModelBlaze::new, 0.5F, "blaze.png");
        simple(EntityGhast.class, ModelGhast::new, 0.5F, "ghast/ghast.png");
        simple(EntitySlime.class, () -> new ModelSlime(16), 0.25F, "slime/slime.png");
        simple(EntityMagmaCube.class, () -> new ModelSlime(16), 0.25F, "slime/magmacube.png");
        simple(EntityParrot.class, ModelParrot::new, 0.3F, "parrot/parrot_green.png");
        simple(EntityBat.class, ModelBat::new, 0.25F, "bat.png");
        simple(EntityGuardian.class, ModelGuardian::new, 0.5F, "guardian.png");
        simple(EntityElderGuardian.class, ModelGuardian::new, 0.5F, "guardian_elder.png");
        simple(EntityShulker.class, ModelShulker::new, 0.0F, "shulker/shulker_purple.png");
        simple(EntitySilverfish.class, ModelSilverfish::new, 0.3F, "silverfish.png");
        simple(EntityEndermite.class, ModelSilverfish::new, 0.3F, "endermite.png");
        simple(EntityIronGolem.class, ModelIronGolem::new, 0.7F, "iron_golem.png");
        simple(EntityPolarBear.class, ModelPolarBear::new, 0.7F, "bear/polarbear.png");
        simple(EntitySnowman.class, ModelSnowMan::new, 0.5F, "snowman.png");
        simple(EntityOcelot.class, ModelOcelot::new, 0.4F, "cat/ocelot.png");
        simple(EntityRabbit.class, ModelRabbit::new, 0.3F, "rabbit/brown.png");
        simple(EntityLlama.class, () -> new ModelLlama(0.0F), 0.7F, "llama/llama_creamy.png");
        simple(EntityVillager.class, () -> new ModelVillager(0.0F), 0.5F, "villager/villager.png");
        simple(EntitySquid.class, ModelSquid::new, 0.7F, "squid.png");
    }

    private static <T extends EntityLiving> void simple(Class<T> mob, Supplier<ModelBase> model,
                                                  float shadow, String texture) {
        RenderingRegistry.registerEntityRenderingHandler(mob,
                manager -> RenderPossessedMob.<T>possessed(manager, model.get(), shadow, texture, texture));
    }

    private static <T extends EntityLiving> void held(Class<T> mob, Supplier<ModelBase> model,
                                                  float shadow, String texture) {
        RenderingRegistry.registerEntityRenderingHandler(mob,
                manager -> RenderPossessedMob.<T>possessedWithHeldItem(manager, model.get(), shadow, texture, texture));
    }
}
