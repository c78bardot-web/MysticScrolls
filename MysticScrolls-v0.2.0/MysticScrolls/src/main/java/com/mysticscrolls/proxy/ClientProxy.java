package com.mysticscrolls.proxy;

import java.util.Map;

import com.mysticscrolls.client.BlueGlintRenderer;
import com.mysticscrolls.client.ClientEvents;
import com.mysticscrolls.client.ClientState;
import com.mysticscrolls.client.GuiPowers;
import com.mysticscrolls.client.RenderElectricBall;
import com.mysticscrolls.client.RenderInfectedCocoon;
import com.mysticscrolls.client.RenderVoidEntities;
import com.mysticscrolls.entity.EntityElectricBall;
import com.mysticscrolls.entity.EntityInfectedCocoon;
import com.mysticscrolls.entity.EntityVoidOrb;
import com.mysticscrolls.entity.EntityVoidSingularity;
import com.mysticscrolls.network.PacketBeam;
import com.mysticscrolls.network.PacketSync;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.*;
import net.minecraft.client.model.*;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(EntityElectricBall.class, RenderElectricBall::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityVoidOrb.class, RenderVoidEntities.Orb::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityVoidSingularity.class, RenderVoidEntities.Singularity::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityInfectedCocoon.class, RenderInfectedCocoon::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityWither.class, RenderInfectedCocoon.PossessedWither::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityWitherSkull.class, RenderInfectedCocoon.PossessedWitherSkull::new);

        registerPossessedMobRenderers();
        ClientEvents.registerKeys();
    }

    private void registerPossessedMobRenderers() {
        RenderingRegistry.registerEntityRenderingHandler(EntityZombie.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelZombie(), 0.5F,
                        "zombie/zombie.png", "zombie/zombie.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityHusk.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelZombie(), 0.5F,
                        "zombie/husk.png", "zombie/husk.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntitySkeleton.class,
                manager -> RenderInfectedCocoon.possessedWithHeldItem(manager, new ModelSkeleton(), 0.5F,
                        "skeleton/skeleton.png", "skeleton/skeleton.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityStray.class,
                manager -> RenderInfectedCocoon.possessedWithHeldItem(manager, new ModelSkeleton(), 0.5F,
                        "skeleton/stray.png", "skeleton/stray.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityWitherSkeleton.class,
                manager -> RenderInfectedCocoon.possessedWithHeldItem(manager, new ModelSkeleton(), 0.5F,
                        "skeleton/wither_skeleton.png", "skeleton/wither_skeleton.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityCreeper.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelCreeper(), 0.5F,
                        "creeper/creeper.png", "creeper/creeper.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntitySpider.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelSpider(), 0.65F,
                        "spider/spider.png", "spider/spider.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityCaveSpider.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelSpider(), 0.65F,
                        "spider/cave_spider.png", "spider/cave_spider.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityEnderman.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelEnderman(0.0F), 0.5F,
                        "enderman/enderman.png", "enderman/enderman.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityPigZombie.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelZombie(), 0.5F,
                        "zombie_pigman.png", "zombie_pigman.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityWitch.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelWitch(0.0F), 0.5F,
                        "witch.png", "witch.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityEvoker.class,
                manager -> RenderInfectedCocoon.possessed(manager,
                        new ModelIllager(0.0F, 0.0F, 64, 64), 0.5F,
                        "illager/evoker.png", "illager/evoker.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityVindicator.class,
                manager -> RenderInfectedCocoon.possessed(manager,
                        new ModelIllager(0.0F, 0.0F, 64, 64), 0.5F,
                        "illager/vindicator.png", "illager/vindicator.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityVex.class,
                manager -> RenderInfectedCocoon.possessedWithHeldItem(manager, new ModelVex(), 0.3F,
                        "illager/vex.png", "illager/vex.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityCow.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelCow(), 0.7F,
                        "cow/cow.png", "cow/cow.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityMooshroom.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelCow(), 0.7F,
                        "cow/mooshroom.png", "cow/mooshroom.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityPig.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelPig(), 0.7F,
                        "pig/pig.png", "pig/pig.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityChicken.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelChicken(), 0.3F,
                        "chicken.png", "chicken.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityWolf.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelWolf(), 0.5F,
                        "wolf/wolf.png", "wolf/wolf.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntitySheep.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelSheep2(), 0.7F,
                        "sheep/sheep.png", "sheep/sheep.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityHorse.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelHorse(), 0.75F,
                        "horse/horse_brown.png", "horse/horse_brown.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityDonkey.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelHorse(), 0.75F,
                        "horse/donkey.png", "horse/donkey.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityMule.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelHorse(), 0.75F,
                        "horse/mule.png", "horse/mule.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntitySkeletonHorse.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelHorse(), 0.75F,
                        "horse/horse_skeleton.png", "horse/horse_skeleton.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityBlaze.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelBlaze(), 0.5F,
                        "blaze.png", "blaze.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityGhast.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelGhast(), 0.5F,
                        "ghast/ghast.png", "ghast/ghast.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntitySlime.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelSlime(16), 0.25F,
                        "slime/slime.png", "slime/slime.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityMagmaCube.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelSlime(16), 0.25F,
                        "slime/magmacube.png", "slime/magmacube.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityParrot.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelParrot(), 0.3F,
                        "parrot/parrot_green.png", "parrot/parrot_green.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityBat.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelBat(), 0.25F,
                        "bat.png", "bat.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityGuardian.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelGuardian(), 0.5F,
                        "guardian.png", "guardian.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityElderGuardian.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelGuardian(), 0.5F,
                        "guardian_elder.png", "guardian_elder.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityShulker.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelShulker(), 0.0F,
                        "shulker/shulker_purple.png", "shulker/shulker_purple.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntitySilverfish.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelSilverfish(), 0.3F,
                        "silverfish.png", "silverfish.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityEndermite.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelSilverfish(), 0.3F,
                        "endermite.png", "endermite.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityIronGolem.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelIronGolem(), 0.7F,
                        "iron_golem.png", "iron_golem.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityPolarBear.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelPolarBear(0.0F), 0.7F,
                        "bear/polarbear.png", "bear/polarbear.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntitySnowman.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelSnowMan(), 0.5F,
                        "snowman.png", "snowman.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityOcelot.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelOcelot(), 0.4F,
                        "cat/ocelot.png", "cat/ocelot.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityRabbit.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelRabbit(), 0.3F,
                        "rabbit/brown.png", "rabbit/brown.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityLlama.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelLlama(0.0F), 0.7F,
                        "llama/llama_creamy.png", "llama/llama_creamy.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntityVillager.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelVillager(0.0F), 0.5F,
                        "villager/villager.png", "villager/villager.png"));
        RenderingRegistry.registerEntityRenderingHandler(EntitySquid.class,
                manager -> RenderInfectedCocoon.possessed(manager, new ModelSquid(), 0.7F,
                        "squid.png", "squid.png"));
    }

    @Override
    public void init() {
        Map<String, RenderPlayer> skinMap = Minecraft.getMinecraft().getRenderManager().getSkinMap();
        for (RenderPlayer renderPlayer : skinMap.values()) {
            renderPlayer.addLayer(new BlueGlintRenderer.LayerChargedWeapon(renderPlayer));
            renderPlayer.addLayer(new RenderInfectedCocoon.LayerInfectedEyes(renderPlayer));
        }
    }

    @Override
    public void handleSync(final PacketSync message) {
        final Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            ClientState.update(message.active, message.unlocked, message.surchargeTicks,
                    message.weaponTicks, message.strikeCdTicks, message.voidWalkTicks, message.possessedMobId);
            if (message.openGui) {
                mc.displayGuiScreen(new GuiPowers());
            }
        });
    }

    @Override
    public void handleBeam(final PacketBeam message) {
        final Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() ->
                ClientState.addBeam(message.startX, message.startY, message.startZ,
                        message.endX, message.endY, message.endZ, message.beamType, message.duration));
    }
}
