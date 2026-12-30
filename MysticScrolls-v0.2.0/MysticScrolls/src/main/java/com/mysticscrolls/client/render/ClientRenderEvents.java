package com.mysticscrolls.client.render;

import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.client.ClientState;
import com.mysticscrolls.power.Power;
import com.mysticscrolls.util.ItemUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;

import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Effets de rendu dans le monde, sur le joueur et la main. */
@Mod.EventBusSubscriber(value = Side.CLIENT, modid = MysticScrolls.MODID)
public class ClientRenderEvents {

    @SubscribeEvent
    public static void onRenderWorldLast(RenderWorldLastEvent event) {
        BeamAndChargeRenderer.renderWorldEffects(event.getPartialTicks());
    }

    /** Apparence d'ombre sombre elegante pour le joueur infecte. */
    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        if (event.getEntityPlayer() == Minecraft.getMinecraft().player
                && ClientState.active == Power.INFECTION.getId()) {
            GlStateManager.color(0.22F, 0.16F, 0.26F, 1.0F);
        }
    }

    @SubscribeEvent
    public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
        if (event.getEntityPlayer() == Minecraft.getMinecraft().player
                && ClientState.active == Power.INFECTION.getId()) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @SubscribeEvent
    public static void onRenderLivingPost(RenderLivingEvent.Post<?> event) {
        if (ClientState.possessedMobId > 0 && event.getEntity().getEntityId() == ClientState.possessedMobId) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (ClientState.possessedMobId > 0) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderSpecificHand(RenderSpecificHandEvent event) {
        if (event.getHand() != EnumHand.MAIN_HAND || !BlueGlintRenderer.isWeaponChargedClient()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!ItemUtils.isToolOrWeapon(stack)) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        event.setCanceled(true);

        GlStateManager.pushMatrix();
        float swing = event.getSwingProgress();
        float equip = event.getEquipProgress();
        GlStateManager.translate(0.56F, -0.52F - equip * 0.6F, -0.72F);
        if (swing > 0.0F) {
            float f = (float) Math.sin(swing * Math.PI);
            GlStateManager.rotate(-f * 45.0F, 1.0F, 0.0F, 0.0F);
        }
        BlueGlintRenderer.renderItemWithBlueGlint(stack, mc.player, ItemCameraTransforms.TransformType.FIRST_PERSON_RIGHT_HAND);
        GlStateManager.popMatrix();
    }
}
