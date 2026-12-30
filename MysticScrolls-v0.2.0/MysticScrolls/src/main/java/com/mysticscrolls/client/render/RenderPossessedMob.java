package com.mysticscrolls.client.render;

import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.client.ClientState;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

/** Rend un mob vanilla avec sa texture « possédée » quand le joueur le contrôle. */
public class RenderPossessedMob<T extends EntityLiving> extends RenderLiving<T> {

    private final ResourceLocation possessedTexture;
    private final ResourceLocation normalTexture;

    public RenderPossessedMob(RenderManager manager, ModelBase model, float shadowSize,
                              ResourceLocation possessedTexture, ResourceLocation normalTexture) {
        super(manager, model, shadowSize);
        this.possessedTexture = possessedTexture;
        this.normalTexture = normalTexture;
    }

    @Override
    protected ResourceLocation getEntityTexture(T entity) {
        return ClientState.possessedMobId == entity.getEntityId()
                ? possessedTexture
                : normalTexture;
    }

    public static <T extends EntityLiving> RenderPossessedMob<T> possessed(
            RenderManager manager, ModelBase model, float shadowSize,
            String possessedTexture, String normalTexture) {
        ResourceLocation custom = new ResourceLocation(MysticScrolls.MODID,
                "textures/entity/possessed_mobs/entity/" + possessedTexture);
        ResourceLocation normal = new ResourceLocation("minecraft",
                "textures/entity/" + normalTexture);
        return new RenderPossessedMob<T>(manager, model, shadowSize, custom, normal);
    }

    public static <T extends EntityLiving> RenderPossessedMob<T> possessedWithHeldItem(
            RenderManager manager, ModelBase model, float shadowSize,
            String possessedTexture, String normalTexture) {
        RenderPossessedMob<T> renderer = possessed(manager, model, shadowSize,
                possessedTexture, normalTexture);
        renderer.addLayer(new LayerHeldItem(renderer));
        return renderer;
    }
}
