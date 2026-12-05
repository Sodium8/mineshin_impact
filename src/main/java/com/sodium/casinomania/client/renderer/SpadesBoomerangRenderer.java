package com.sodium.casinomania.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.sodium.casinomania.Casinomania;
import com.sodium.casinomania.entity.models.flying_card;
import com.sodium.casinomania.entity.projectile.SpadesBoomerang;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import java.util.ArrayList;
import java.util.List;

public class SpadesBoomerangRenderer extends EntityRenderer<SpadesBoomerang> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Casinomania.MODID, "textures/entity/flying_card.png");

    private final flying_card<SpadesBoomerang> model;

    public SpadesBoomerangRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new flying_card<>(context.bakeLayer(flying_card.LAYER_LOCATION));
    }

    @Override
    public void render(SpadesBoomerang entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {

        poseStack.pushPose();

        // Поворот по направлению движения сущности
        float yaw = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
        float pitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));

        // В Blockbench pivot стоит на y = 24 (уровень пола в координатах модели), поднимаем к центру сущности
        poseStack.translate(0.0F, -1.5F, 0.0F);

        float ageInTicks = entity.tickCount + partialTicks;
        this.model.setupAnim(entity, 0.0F, 0.0F, ageInTicks, 0.0F, 0.0F);

        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
        renderTrail(entity, partialTicks, poseStack, bufferSource);
    }

    @Override
    public ResourceLocation getTextureLocation(SpadesBoomerang entity) {
        return TEXTURE;
    }
    private void renderTrail(SpadesBoomerang entity, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource) {
        if (entity.trailPositions.size() < 2) {
            return;
        }

        double baseX = Mth.lerp(partialTicks, entity.xo, entity.getX());
        double baseY = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double baseZ = Mth.lerp(partialTicks, entity.zo, entity.getZ());

        Vec3 headPos = new Vec3(baseX, baseY + 0.12D, baseZ);

        List<Vec3> pts = new ArrayList<>();
        for (Vec3 p : entity.trailPositions) {
            if (pts.isEmpty() || pts.get(pts.size() - 1).distanceToSqr(p) > 1.0E-6D) {
                pts.add(p);
            }
        }
        if (pts.isEmpty() || pts.get(pts.size() - 1).distanceToSqr(headPos) > 1.0E-6D) {
            pts.add(headPos);
        }
        if (pts.size() < 2) {
            return;
        }

        poseStack.pushPose();
        Matrix4f matrix = poseStack.last().pose();
        // Используем debugQuads (POSITION_COLOR) — чистая геометрия с цветом и альфой без текстуры
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.debugQuads());

        float maxHalfWidth = 0.08F;

        for (int i = 0; i < pts.size() - 1; i++) {
            Vec3 a = pts.get(i);
            Vec3 b = pts.get(i + 1);

            Vec3 segDir = b.subtract(a);
            // Перпендикуляр в горизонтальной плоскости к текущему отрезку движения
            Vec3 side = new Vec3(-segDir.z, 0.0D, segDir.x);
            if (side.lengthSqr() < 1.0E-8D) {
                continue;
            }
            side = side.normalize();

            float t0 = (float) i / (pts.size() - 1);
            float t1 = (float) (i + 1) / (pts.size() - 1);

            float w0 = maxHalfWidth * t0;
            float w1 = maxHalfWidth * t1;

            int alpha0 = (int) (t0 * 180.0F);
            int alpha1 = (int) (t1 * 250.0F);

            int col0 = (alpha0 << 24) | 0x00FFFFFF;
            int col1 = (alpha1 << 24) | 0x00FFFFFF;

            Vec3 relA = a.subtract(baseX, baseY, baseZ);
            Vec3 relB = b.subtract(baseX, baseY, baseZ);

            Vec3 la = relA.add(side.scale(-w0));
            Vec3 ra = relA.add(side.scale(w0));
            Vec3 lb = relB.add(side.scale(-w1));
            Vec3 rb = relB.add(side.scale(w1));

            consumer.addVertex(matrix, (float) la.x, (float) la.y, (float) la.z).setColor(col0);
            consumer.addVertex(matrix, (float) ra.x, (float) ra.y, (float) ra.z).setColor(col0);
            consumer.addVertex(matrix, (float) rb.x, (float) rb.y, (float) rb.z).setColor(col1);
            consumer.addVertex(matrix, (float) lb.x, (float) lb.y, (float) lb.z).setColor(col1);
        }

        poseStack.popPose();
    }

    private static void emitQuad(
            VertexConsumer consumer,
            Matrix4f matrix,
            Vec3 p0,
            Vec3 p1,
            Vec3 p2,
            Vec3 p3,
            int colStart,
            int colEnd
    ) {
        consumer.addVertex(matrix, (float) p0.x, (float) p0.y, (float) p0.z)
                .setColor(colStart)
                .setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);

        consumer.addVertex(matrix, (float) p1.x, (float) p1.y, (float) p1.z)
                .setColor(colStart)
                .setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);

        consumer.addVertex(matrix, (float) p2.x, (float) p2.y, (float) p2.z)
                .setColor(colEnd)
                .setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);

        consumer.addVertex(matrix, (float) p3.x, (float) p3.y, (float) p3.z)
                .setColor(colEnd)
                .setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);
    }
}