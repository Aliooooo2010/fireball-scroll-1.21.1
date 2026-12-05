package com.drawer.fireballscroll.client.renderer;

import com.drawer.fireballscroll.FireballScrollMod;
import com.drawer.fireballscroll.entity.FireballProjectileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class FireballProjectileRenderer extends EntityRenderer<FireballProjectileEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(FireballScrollMod.MOD_ID, "textures/entity/charging_fireball.png");

    public FireballProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(FireballProjectileEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(FireballProjectileEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();

        float charge = entity.getChargeAmount();
        float scale = FireballProjectileEntity.getVisualScale(charge);
        float pulse = 1.0f + (float) Math.sin((entity.tickCount + partialTick) * 0.65) * (0.06f + charge * 0.08f);
        float finalScale = scale * pulse;

        poseStack.translate(0.0, 0.25 * finalScale, 0.0);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0f));
        poseStack.scale(finalScale, finalScale, finalScale);

        PoseStack.Pose lastPose = poseStack.last();
        Matrix4f matrix4f = lastPose.pose();
        Matrix3f normalMatrix = lastPose.normal();

        int red = 255;
        int green = Mth.clamp(220 - Math.round(charge * 110), 90, 255);
        int blue = Mth.clamp(140 - Math.round(charge * 120), 20, 255);

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        addVertex(consumer, matrix4f, normalMatrix, -0.5f, -0.5f, 0.0f, red, green, blue, 0.0f, 1.0f);
        addVertex(consumer, matrix4f, normalMatrix, 0.5f, -0.5f, 0.0f, red, green, blue, 1.0f, 1.0f);
        addVertex(consumer, matrix4f, normalMatrix, 0.5f, 0.5f, 0.0f, red, green, blue, 1.0f, 0.0f);
        addVertex(consumer, matrix4f, normalMatrix, -0.5f, 0.5f, 0.0f, red, green, blue, 0.0f, 0.0f);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    private void addVertex(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                           float x, float y, float z, int r, int g, int b, float u, float v) {
        consumer.addVertex(pose, x, y, z)
                .setColor(r, g, b, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(15728880)
                .setNormal(normal, 0.0f, 1.0f, 0.0f);
    }
}
