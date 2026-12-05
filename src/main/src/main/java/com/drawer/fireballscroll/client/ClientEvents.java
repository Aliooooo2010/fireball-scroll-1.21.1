package com.drawer.fireballscroll.client;

import com.drawer.fireballscroll.FireballScrollMod;
import com.drawer.fireballscroll.client.renderer.FireballProjectileRenderer;
import com.drawer.fireballscroll.registry.ModEntities;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = FireballScrollMod.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.CHARGING_FIREBALL.get(), FireballProjectileRenderer::new);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        ScreenShakeManager.tick();
    }

    @SubscribeEvent
    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.isPaused()) {
            return;
        }
        float partialTick = (float) event.getPartialTick();
        float yawShake = ScreenShakeManager.getCurrentYawOffset(partialTick);
        float pitchShake = ScreenShakeManager.getCurrentPitchOffset(partialTick);

        if (yawShake != 0.0f || pitchShake != 0.0f) {
            event.setYaw(event.getYaw() + yawShake);
            event.setPitch(event.getPitch() + pitchShake);
        }
    }
}
