package com.mysticscrolls.client;

import org.lwjgl.opengl.GL11;

import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.Power;
import com.mysticscrolls.entity.EntityInfectedCocoon;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.client.renderer.entity.RenderWitherSkull;
import net.minecraft.util.ResourceLocation;

public class RenderInfectedCocoon extends Render<EntityInfectedCocoon> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(MysticScrolls.MODID, "textures/entity/infected_cocoon.png");
    private static final ResourceLocation TEXTURE_GLOW =
            new ResourceLocation(MysticScrolls.MODID, "textures/entity/infected_cocoon_glow.png");
    public static final ResourceLocation TEXTURE_VEINS =
            new ResourceLocation(MysticScrolls.MODID, "textures/entity/infected_veins.png");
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

    public static class PossessedWitherSkull extends RenderWitherSkull {
        public PossessedWitherSkull(RenderManager manager) {
            super(manager);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityWitherSkull entity) {
            return entity.isInvulnerable()
                    ? TEXTURE_WITHER_SKULL_DANGEROUS
                    : TEXTURE_WITHER_SKULL;
        }
    }

    /** Yeux rouges infectes stylises (halo + coeur blanc-rose) pour le joueur. */
    public static class LayerInfectedEyes implements LayerRenderer<EntityLivingBase> {
        private final RenderPlayer renderer;

        public LayerInfectedEyes(RenderPlayer renderer) {
            this.renderer = renderer;
        }

        @Override
        public void doRenderLayer(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks,
                                  float ageInTicks, float netHeadYaw, float headPitch, float scale) {
            if (entity != Minecraft.getMinecraft().player || ClientState.active != Power.INFECTION.getId()) {
                return;
            }
            float pulse = 0.85F + 0.15F * (float) Math.sin((entity.ticksExisted + partialTicks) * 0.22F);

            GlStateManager.pushMatrix();
            if (entity.isSneaking()) {
                GlStateManager.translate(0.0F, 0.2F, 0.0F);
            }
            this.renderer.getMainModel().bipedHead.postRender(0.0625F);

            float lastBX = OpenGlHelper.lastBrightnessX;
            float lastBY = OpenGlHelper.lastBrightnessY;

            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            GlStateManager.disableCull();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

            // Halo sombre-cramoisi menacant (yeux inclines)
            drawSlantedEye(-0.175D, -0.268D, -0.035D, -0.215D, -0.251D, true,  0.85F, 0.02F, 0.06F, 0.58F * pulse);
            drawSlantedEye( 0.035D, -0.215D,  0.175D, -0.268D, -0.251D, false, 0.85F, 0.02F, 0.06F, 0.58F * pulse);

            // Fente rouge sang aceree
            drawSlantedEye(-0.158D, -0.252D, -0.048D, -0.222D, -0.252D, true,  1.00F, 0.05F, 0.08F, 1.00F);
            drawSlantedEye( 0.048D, -0.222D,  0.158D, -0.252D, -0.252D, false, 1.00F, 0.05F, 0.08F, 1.00F);

            // Coeur brulant blanc-rose
            drawSlantedEye(-0.132D, -0.242D, -0.072D, -0.227D, -0.253D, true,  1.00F, 0.80F, 0.82F, 0.98F * pulse);
            drawSlantedEye( 0.072D, -0.227D,  0.132D, -0.242D, -0.253D, false, 1.00F, 0.80F, 0.82F, 0.98F * pulse);

            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastBX, lastBY);
            GlStateManager.enableCull();
            GlStateManager.disableBlend();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture2D();
            GlStateManager.popMatrix();

            // Calque de veines rouge cramoisi qui suit exactement les UVs du joueur
            GlStateManager.pushMatrix();
            GlStateManager.enableBlend();
            GlStateManager.disableLighting();
            GlStateManager.depthMask(false);
            GlStateManager.depthFunc(GL11.GL_LEQUAL);
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
            this.renderer.bindTexture(TEXTURE_VEINS);
            float veinAlpha = 0.65F + 0.25F * (float) Math.sin((entity.ticksExisted + partialTicks) * 0.16F);
            GlStateManager.color(1.0F, 0.15F, 0.22F, veinAlpha);
            this.renderer.getMainModel().render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastBX, lastBY);
            GlStateManager.depthMask(true);
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }

        @Override
        public boolean shouldCombineTextures() {
            return false;
        }
    }

    /** Yeux rouges infectes adaptes aux proportions du mob possede. */
    public static void renderPossessedMobEyes(EntityLivingBase mob, double x, double y, double z, float partialTicks) {
        if (mob instanceof net.minecraft.entity.boss.EntityWither
                || mob instanceof net.minecraft.entity.boss.EntityDragon
                || mob instanceof net.minecraft.entity.monster.EntitySlime
                || mob instanceof net.minecraft.entity.monster.EntityMagmaCube
                || mob instanceof net.minecraft.entity.monster.EntityGhast
                || mob instanceof net.minecraft.entity.monster.EntityShulker) {
            return;
        }

        float yaw = mob.prevRotationYawHead + (mob.rotationYawHead - mob.prevRotationYawHead) * partialTicks;
        float pulse = 0.85F + 0.15F * (float) Math.sin((mob.ticksExisted + partialTicks) * 0.25F);

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y + mob.getEyeHeight(), z);
        GlStateManager.rotate(-yaw, 0.0F, 1.0F, 0.0F);

        double forward;
        double spread;
        double eyeSize;
        double eyeHeight;

        if (mob instanceof net.minecraft.entity.monster.EntitySpider) {
            forward = 0.48D;
            spread = 0.16D;
            eyeSize = 0.032D;
            eyeHeight = 0.01D;
        } else if (mob instanceof net.minecraft.entity.passive.AbstractHorse) {
            forward = 0.58D;
            spread = 0.22D;
            eyeSize = 0.055D;
            eyeHeight = -0.02D;
        } else if (mob instanceof net.minecraft.entity.monster.EntityEnderman) {
            forward = 0.28D;
            spread = 0.10D;
            eyeSize = 0.042D;
            eyeHeight = 0.01D;
        } else if (mob instanceof net.minecraft.entity.monster.EntityCreeper) {
            forward = 0.26D;
            spread = 0.12D;
            eyeSize = 0.045D;
            eyeHeight = -0.01D;
        } else {
            forward = Math.max(0.28D, mob.width * 0.43D);
            spread = Math.max(0.09D, mob.width * 0.16D);
            eyeSize = Math.max(0.038D, mob.width * 0.055D);
            eyeHeight = 0.0D;
        }
        float lastBX = OpenGlHelper.lastBrightnessX;
        float lastBY = OpenGlHelper.lastBrightnessY;

        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableCull();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

        if (mob instanceof net.minecraft.entity.monster.EntitySpider) {
            drawSpiderEyes(spread, eyeSize, forward, eyeHeight, pulse);
        } else {
            drawStyledEye(-spread - eyeSize, eyeHeight - eyeSize * 0.55D, forward, -spread + eyeSize, eyeHeight + eyeSize * 0.55D, 1.0F, 0.08F, 0.10F, 1.0F);
            drawStyledEye(spread - eyeSize, eyeHeight - eyeSize * 0.55D, forward, spread + eyeSize, eyeHeight + eyeSize * 0.55D, 1.0F, 0.08F, 0.10F, 1.0F);
            drawStyledEye(-spread - eyeSize * 0.45D, eyeHeight - eyeSize * 0.25D, forward + 0.002D, -spread + eyeSize * 0.45D, eyeHeight + eyeSize * 0.25D, 1.0F, 0.72F, 0.72F, 0.95F * pulse);
            drawStyledEye(spread - eyeSize * 0.45D, eyeHeight - eyeSize * 0.25D, forward + 0.002D, spread + eyeSize * 0.45D, eyeHeight + eyeSize * 0.25D, 1.0F, 0.72F, 0.72F, 0.95F * pulse);
        }

        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastBX, lastBY);
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    /** Rend une texture dediee au Wither possede selon son etat vanilla. */
    public static void renderPossessedWither(net.minecraft.client.renderer.entity.RenderLivingBase<?> renderer,
                                             net.minecraft.entity.boss.EntityWither wither,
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

    /** Superpose des veines rouge cramoisi pulsantes sur le modele exact de n'importe quel mob/boss possede. */
    public static void renderPossessedMobVeins(net.minecraft.client.renderer.entity.RenderLivingBase<?> renderer,
                                               EntityLivingBase mob, float limbSwing, float limbSwingAmount,
                                               float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        if (mob instanceof net.minecraft.entity.boss.EntityWither
                || mob instanceof net.minecraft.entity.boss.EntityDragon
                || renderer == null || renderer.getMainModel() == null) return;
        float veinAlpha = 0.62F + 0.28F * (float) Math.sin(ageInTicks * 0.16F);
        float lastBX = OpenGlHelper.lastBrightnessX;
        float lastBY = OpenGlHelper.lastBrightnessY;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);
        boolean isWither = mob instanceof net.minecraft.entity.boss.EntityWither;
        GlStateManager.depthFunc(isWither ? GL11.GL_LEQUAL : GL11.GL_EQUAL);
        if (isWither) {
            GlStateManager.scale(1.015F, 1.015F, 1.015F);
        }
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

        renderer.bindTexture(TEXTURE_VEINS);
        GlStateManager.color(1.0F, 0.15F, 0.22F, veinAlpha);
        renderer.getMainModel().render(mob, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastBX, lastBY);
        GlStateManager.depthFunc(GL11.GL_LEQUAL);
        GlStateManager.depthMask(true);
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }


    private static void drawSlantedEye(double xOut, double yOut, double xIn, double yIn, double z,
                                       boolean isLeft, float r, float g, float b, float a) {
        double thickness = 0.022D;
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        if (isLeft) {
            buf.pos(xOut, yOut - thickness * 0.6D, z).color(r, g, b, a).endVertex();
            buf.pos(xIn,  yIn  - thickness * 0.2D, z).color(r, g, b, a).endVertex();
            buf.pos(xIn,  yIn  + thickness * 0.4D, z).color(r, g, b, a).endVertex();
            buf.pos(xOut, yOut + thickness * 0.9D, z).color(r, g, b, a).endVertex();
        } else {
            buf.pos(xOut, yOut - thickness * 0.2D, z).color(r, g, b, a).endVertex();
            buf.pos(xIn,  yIn  - thickness * 0.6D, z).color(r, g, b, a).endVertex();
            buf.pos(xIn,  yIn  + thickness * 0.9D, z).color(r, g, b, a).endVertex();
            buf.pos(xOut, yOut + thickness * 0.4D, z).color(r, g, b, a).endVertex();
        }
        tess.draw();
    }

    private static void drawSpiderEyes(double spread, double eyeSize, double forward, double eyeHeight, float pulse) {
        drawStyledEye(-spread - eyeSize, eyeHeight - eyeSize, forward, -spread + eyeSize, eyeHeight + eyeSize, 1.0F, 0.08F, 0.10F, 1.0F);
        drawStyledEye(spread - eyeSize, eyeHeight - eyeSize, forward, spread + eyeSize, eyeHeight + eyeSize, 1.0F, 0.08F, 0.10F, 1.0F);
        drawStyledEye(-spread * 0.55D - eyeSize * 0.55D, eyeHeight + eyeSize * 1.8D, forward - 0.001D, -spread * 0.55D + eyeSize * 0.55D, eyeHeight + eyeSize * 2.9D, 1.0F, 0.72F, 0.72F, 0.95F * pulse);
        drawStyledEye(spread * 0.55D - eyeSize * 0.55D, eyeHeight + eyeSize * 1.8D, forward - 0.001D, spread * 0.55D + eyeSize * 0.55D, eyeHeight + eyeSize * 2.9D, 1.0F, 0.72F, 0.72F, 0.95F * pulse);
    }

    private static void drawStyledEye(double x1, double y1, double z, double x2, double y2,
                                      float r, float g, float b, float a) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        buf.pos(x1, y1, z).color(r, g, b, a).endVertex();
        buf.pos(x2, y1, z).color(r, g, b, a).endVertex();
        buf.pos(x2, y2, z).color(r, g, b, a).endVertex();
        buf.pos(x1, y2, z).color(r, g, b, a).endVertex();
        tess.draw();
    }
}
