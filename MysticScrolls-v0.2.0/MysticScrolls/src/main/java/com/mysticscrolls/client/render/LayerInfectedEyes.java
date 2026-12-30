package com.mysticscrolls.client.render;

import org.lwjgl.opengl.GL11;

import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.client.ClientState;
import com.mysticscrolls.power.Power;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

/** Yeux rouges et veines du joueur infecté. */
public class LayerInfectedEyes implements LayerRenderer<EntityLivingBase> {

    private static final ResourceLocation TEXTURE_VEINS =
            new ResourceLocation(MysticScrolls.MODID, "textures/entity/infected_veins.png");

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
}
