package com.mysticscrolls.client.render;

import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.client.ClientState;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderWither;
import net.minecraft.client.renderer.entity.RenderWitherSkull;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.util.ResourceLocation;

/** Rendu du Wither possédé et de ses crânes. */
public final class PossessedWitherRenderers {

    private PossessedWitherRenderers() {}

    private static final ResourceLocation TEXTURE_WITHER =
            new ResourceLocation(MysticScrolls.MODID, "textures/entity/possessed_wither/wither.png");
    private static final ResourceLocation TEXTURE_WITHER_INVULNERABLE =
            new ResourceLocation(MysticScrolls.MODID, "textures/entity/possessed_wither/wither_invulnerable.png");
    private static final ResourceLocation TEXTURE_WITHER_ARMOR =
            new ResourceLocation(MysticScrolls.MODID, "textures/entity/possessed_wither/wither_armor.png");
    private static final ResourceLocation TEXTURE_WITHER_GLOW =
            new ResourceLocation(MysticScrolls.MODID, "textures/entity/possessed_wither/wither_glow_emissive.png");
    private static final ResourceLocation TEXTURE_WITHER_SKULL =
            new ResourceLocation(MysticScrolls.MODID, "textures/entity/possessed_wither/wither_skull.png");
    private static final ResourceLocation TEXTURE_WITHER_SKULL_DANGEROUS =
            new ResourceLocation(MysticScrolls.MODID, "textures/entity/possessed_wither/wither_skull_dangerous.png");

    public static class PossessedWither extends RenderWither {
        public PossessedWither(RenderManager manager) {
            super(manager);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityWither wither) {
            if (ClientState.possessedMobId == wither.getEntityId()) {
                if (wither.getInvulTime() > 0) {
                    return TEXTURE_WITHER_INVULNERABLE;
                }
                if (wither.isArmored()) {
                    return TEXTURE_WITHER_ARMOR;
                }
                return TEXTURE_WITHER;
            }
            if (wither.getInvulTime() > 0) {
                return new ResourceLocation("minecraft", "textures/entity/wither/wither_invulnerable.png");
            }
            if (wither.isArmored()) {
                return new ResourceLocation("minecraft", "textures/entity/wither/wither_armor.png");
            }
            return new ResourceLocation("minecraft", "textures/entity/wither/wither.png");
        }
    }

    public static class PossessedWitherSkull extends RenderWitherSkull {
        public PossessedWitherSkull(RenderManager manager) {
            super(manager);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityWitherSkull entity) {
            Entity shootingEntity = entity.shootingEntity;
            if (shootingEntity instanceof EntityWither
                    && ClientState.possessedMobId == shootingEntity.getEntityId()) {
                return entity.isInvulnerable()
                        ? TEXTURE_WITHER_SKULL_DANGEROUS
                        : TEXTURE_WITHER_SKULL;
            }
            return entity.isInvulnerable()
                    ? new ResourceLocation("minecraft", "textures/entity/wither/wither_invulnerable.png")
                    : new ResourceLocation("minecraft", "textures/entity/wither/wither.png");
        }
    }

    // NOTE : cette méthode n'est appelée nulle part (le halo lumineux ne s'affiche donc pas).
    /** Rend une texture dediee au Wither possede selon son etat vanilla. */
    public static void renderPossessedWither(RenderLivingBase<?> renderer,
                                             EntityWither wither,
                                             float limbSwing, float limbSwingAmount, float ageInTicks,
                                             float netHeadYaw, float headPitch, float scale) {
        if (renderer == null || renderer.getMainModel() == null) return;

        ResourceLocation texture = TEXTURE_WITHER;
        if (wither.getInvulTime() > 0) {
            texture = TEXTURE_WITHER_INVULNERABLE;
        } else if (wither.isArmored()) {
            texture = TEXTURE_WITHER_ARMOR;
        }

        GlStateManager.pushMatrix();
        renderer.bindTexture(texture);
        renderer.getMainModel().render(wither, limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, scale);

        float lastBX = OpenGlHelper.lastBrightnessX;
        float lastBY = OpenGlHelper.lastBrightnessY;
        float pulse = 0.72F + 0.28F * (0.5F + 0.5F * (float) Math.sin(ageInTicks * 0.18F));

        GlStateManager.enableBlend();
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        renderer.bindTexture(TEXTURE_WITHER_GLOW);
        GlStateManager.color(1.0F, 0.22F, 0.28F, pulse);
        renderer.getMainModel().render(wither, limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, scale);

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastBX, lastBY);
        GlStateManager.depthMask(true);
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}
