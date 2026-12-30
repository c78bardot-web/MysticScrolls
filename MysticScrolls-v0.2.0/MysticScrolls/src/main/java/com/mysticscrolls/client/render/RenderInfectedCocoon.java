package com.mysticscrolls.client.render;

import org.lwjgl.opengl.GL11;

import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.entity.EntityInfectedCocoon;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderInfectedCocoon extends Render<EntityInfectedCocoon> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(MysticScrolls.MODID, "textures/entity/infected_cocoon.png");
    private static final ResourceLocation TEXTURE_GLOW =
            new ResourceLocation(MysticScrolls.MODID, "textures/entity/infected_cocoon_glow.png");

    private final ModelInfectedCocoon model = new ModelInfectedCocoon();

    public RenderInfectedCocoon(RenderManager manager) {
        super(manager);
        this.shadowSize = 0.55F;
    }

    @Override
    public void doRender(EntityInfectedCocoon entity, double x, double y, double z, float entityYaw, float partialTicks) {
        // Evite l'ecran gris/transparent quand la camera F5 entre dans le cocon
        if (!entity.isTemporary() && (x * x + y * y + z * z) < 0.72D) {
            return;
        }
        float age = entity.ticksExisted + partialTicks;
        boolean temp = entity.isTemporary();

        float emerge = Math.min(1.0F, age / (temp ? 8.0F : 12.0F));
        float inv = 1.0F - emerge;
        float emergeEase = 1.0F - inv * inv * inv;

        // Pour le cocon temporaire sur le mob : fondu de sortie entre le tick 16 et 24
        float alpha = 1.0F;
        if (temp && age > 16.0F) {
            alpha = Math.max(0.0F, 1.0F - (age - 16.0F) / 8.0F);
        }

        float breathe = (float) Math.sin(age * 0.14F);
        float baseScale = temp ? Math.max(1.05F, entity.height * 0.72F) : 1.22F;
        float scaleXZ = baseScale * (0.65F + 0.35F * emergeEase) * (1.0F + 0.025F * breathe);
        float scaleY  = baseScale * (0.20F + 0.80F * emergeEase) * (1.0F + 0.032F * (float) Math.cos(age * 0.14F));

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate(180.0F - entityYaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.scale(scaleXZ, scaleY, scaleXZ);
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableCull();

        if (alpha < 0.99F) {
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        }

        // 1. Passe principale eclairee
        this.bindEntityTexture(entity);
        GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);
        this.model.render(age, emergeEase);

        // 2. Passe emissive (fissure cramoisie, veines & runes bleues)
        float lastBX = OpenGlHelper.lastBrightnessX;
        float lastBY = OpenGlHelper.lastBrightnessY;
        float pulse = (0.68F + 0.32F * (0.5F + 0.5F * (float) Math.sin(age * 0.22F))) * alpha;

        this.bindTexture(TEXTURE_GLOW);
        GlStateManager.enableBlend();
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);
        GlStateManager.depthFunc(GL11.GL_LEQUAL);
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, pulse);

        this.model.render(age, emergeEase);

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastBX, lastBY);
        GlStateManager.depthMask(true);
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityInfectedCocoon entity) {
        return TEXTURE;
    }
}
