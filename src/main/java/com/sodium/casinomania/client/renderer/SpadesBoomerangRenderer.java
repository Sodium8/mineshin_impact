package com.sodium.casinomania.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.sodium.casinomania.Casinomania;
import com.sodium.casinomania.client.particle.ModParticles;
import com.sodium.casinomania.entity.models.flying_card;
import com.sodium.casinomania.entity.projectile.SpadesBoomerang;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SpadesBoomerangRenderer extends EntityRenderer<SpadesBoomerang> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Casinomania.MODID, "textures/entity/flying_card.png");
    
    private final flying_card<SpadesBoomerang> model;
    private final Random random = new Random();
    private static final float maxHalfWidth = 0.12F;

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
        
        // Spawn elegant particles
        spawnParticles(entity, partialTicks);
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
        
        // Color gradient: white -> light gray -> medium gray -> dark gray (elegant monochrome casino theme)
        int[] colors = {
            0xE6E6E6, // Bright white
            0xB3B3B3, // Light gray
            0x808080, // Medium gray
            0x4D4D4D  // Dark gray
        };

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

            // Fade alpha from tail to head
            int alpha0 = (int) (t0 * 200.0F);
            int alpha1 = (int) (t1 * 255.0F);

            // Interpolate color along the trail
            int colorIndex = (int) (t0 * (colors.length - 1));
            float colorLerp = (t0 * (colors.length - 1)) - colorIndex;
            int col0 = interpolateColor(colors[colorIndex], colors[Math.min(colorIndex + 1, colors.length - 1)], colorLerp, alpha0);
            int col1 = interpolateColor(colors[colorIndex], colors[Math.min(colorIndex + 1, colors.length - 1)], colorLerp, alpha1);

            Vec3 relA = a.subtract(baseX, baseY, baseZ);
            Vec3 relB = b.subtract(baseX, baseY, baseZ);

            Vec3 la = relA.add(side.scale(-w0));
            Vec3 ra = relA.add(side.scale(w0));
            Vec3 lb = relB.add(side.scale(-w1));
            Vec3 rb = relB.add(side.scale(w1));

            // Use entityCutoutNoCull with color tinting
            VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
            
            consumer.addVertex(poseStack.last().pose(), (float) la.x, (float) la.y, (float) la.z)
                .setColor(col0).setUv(0, 0).setUv1(0, 0).setUv2(0, 0).setNormal(0, 1, 0);
            consumer.addVertex(poseStack.last().pose(), (float) ra.x, (float) ra.y, (float) ra.z)
                .setColor(col0).setUv(1, 0).setUv1(0, 0).setUv2(0, 0).setNormal(0, 1, 0);
            consumer.addVertex(poseStack.last().pose(), (float) rb.x, (float) rb.y, (float) rb.z)
                .setColor(col1).setUv(1, 1).setUv1(0, 0).setUv2(0, 0).setNormal(0, 1, 0);
            consumer.addVertex(poseStack.last().pose(), (float) lb.x, (float) lb.y, (float) lb.z)
                .setColor(col1).setUv(0, 1).setUv1(0, 0).setUv2(0, 0).setNormal(0, 1, 0);
        }

        poseStack.popPose();
    }

    private int interpolateColor(int color1, int color2, float lerp, int alpha) {
        int r1 = (color1 >> 16) & 0xFF;
        int g1 = (color1 >> 8) & 0xFF;
        int b1 = color1 & 0xFF;
        
        int r2 = (color2 >> 16) & 0xFF;
        int g2 = (color2 >> 8) & 0xFF;
        int b2 = color2 & 0xFF;
        
        int r = (int) (r1 + (r2 - r1) * lerp);
        int g = (int) (g1 + (g2 - g1) * lerp);
        int b = (int) (b1 + (b2 - b1) * lerp);
        
        return (alpha << 24) | (r << 16) | (g << 8) | b;
    }
    
    private void spawnParticles(SpadesBoomerang entity, float partialTicks) {
        if (entity.trailPositions.isEmpty()) {
            return;
        }
        
        // Spawn particles at the head of the trail
        Vec3 headPos = entity.trailPositions.getLast();
        double x = headPos.x + (entity.getX() - entity.xo) * partialTicks;
        double y = headPos.y + (entity.getY() - entity.yo) * partialTicks;
        double z = headPos.z + (entity.getZ() - entity.zo) * partialTicks;
        
        // Spawn 1 particle per frame for elegant subtle effect
        int particleCount = 1;
        for (int i = 0; i < particleCount; i++) {
            double offsetX = (this.random.nextFloat() - 0.5F) * 0.08;
            double offsetY = (this.random.nextFloat() - 0.5F) * 0.08;
            double offsetZ = (this.random.nextFloat() - 0.5F) * 0.08;
            
            double vx = (this.random.nextFloat() - 0.5F) * 0.015;
            double vy = (this.random.nextFloat() - 0.5F) * 0.015 + 0.008;
            double vz = (this.random.nextFloat() - 0.5F) * 0.015;
            
            Minecraft.getInstance().level.addParticle(
                ModParticles.getElegantSpark(),
                x + offsetX, y + offsetY, z + offsetZ,
                vx, vy, vz
            );
        }
    }
}