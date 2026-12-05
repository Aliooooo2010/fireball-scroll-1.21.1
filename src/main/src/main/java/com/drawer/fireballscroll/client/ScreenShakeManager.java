package com.drawer.fireballscroll.client;

import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ScreenShakeManager {
    private static float intensity = 0.0f;
    private static int ticksRemaining = 0;
    private static int totalTicks = 1;

    public static void triggerShake(float newIntensity, int durationTicks) {
        if (newIntensity > intensity || ticksRemaining <= 0) {
            intensity = Mth.clamp(newIntensity, 0.05f, 1.6f);
            totalTicks = Math.max(1, durationTicks);
            ticksRemaining = totalTicks;
        }
    }

    public static void tick() {
        if (ticksRemaining > 0) {
            ticksRemaining--;
            if (ticksRemaining == 0) {
                intensity = 0.0f;
            }
        }
    }

    public static float getCurrentYawOffset(float partialTick) {
        if (ticksRemaining <= 0 || intensity <= 0.0f) {
            return 0.0f;
        }
        float decay = (float) ticksRemaining / (float) totalTicks;
        float time = (totalTicks - ticksRemaining) + partialTick;
        return (float) Math.sin(time * 2.35) * intensity * decay * 4.5f;
    }

    public static float getCurrentPitchOffset(float partialTick) {
        if (ticksRemaining <= 0 || intensity <= 0.0f) {
            return 0.0f;
        }
        float decay = (float) ticksRemaining / (float) totalTicks;
        float time = (totalTicks - ticksRemaining) + partialTick;
        return (float) Math.cos(time * 2.90) * intensity * decay * 3.8f;
    }
}
