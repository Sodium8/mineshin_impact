package com.sodium.casinomania.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sodium.casinomania.item.custom.CardItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import javax.annotation.Nullable;
import java.util.List;

@EventBusSubscriber(modid = "casinomania", value = Dist.CLIENT)
public class ClubsAceTargetHighlightHandler {
    private static final double MAX_TARGET_RANGE = 1000.0D;

    @Nullable
    private static Entity currentTarget = null;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) {
            currentTarget = null;
            return;
        }

        if (!isHoldingClubsAce(player)) {
            currentTarget = null;
            return;
        }

        currentTarget = findLookedAtEntity(player, MAX_TARGET_RANGE);
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        Entity target = currentTarget;
        if (player == null || target == null || !target.isAlive() || target.isRemoved()) {
            return;
        }

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Vec3 camPos = event.getCamera().getPosition();

        double x = target.xOld + (target.getX() - target.xOld) * partialTick - camPos.x;
        double y = target.yOld + (target.getY() - target.yOld) * partialTick - camPos.y;
        double z = target.zOld + (target.getZ() - target.zOld) * partialTick - camPos.z;

        AABB box = target.getBoundingBox()
                .move(-target.getX(), -target.getY(), -target.getZ())
                .move(x, y, z)
                .inflate(0.08D);

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        VertexConsumer buffer = mc.renderBuffers().bufferSource().getBuffer(RenderType.lines());
        // Ярко-салатовый/зелёный контур вокруг цели
        LevelRenderer.renderLineBox(poseStack, buffer, box, 0.2F, 1.0F, 0.3F, 1.0F);
        mc.renderBuffers().bufferSource().endBatch(RenderType.lines());
        poseStack.popPose();
    }

    public static boolean isHoldingClubsAce(Player player) {
        return isClubsAceStack(player.getMainHandItem()) || isClubsAceStack(player.getOffhandItem());
    }

    private static boolean isClubsAceStack(ItemStack stack) {
        return stack.getItem() instanceof CardItem cardItem && "♣A".equals(cardItem.getCardSymbol());
    }

    @Nullable
    public static Entity findLookedAtEntity(Player player, double maxRange) {
        Vec3 eyePos = player.getEyePosition(1.0F);
        Vec3 lookVec = player.getLookAngle().normalize();
        Vec3 endPos = eyePos.add(lookVec.scale(maxRange));

        BlockHitResult blockHit = player.level().clip(new ClipContext(
                eyePos,
                endPos,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                player
        ));

        double maxDistSqr = maxRange * maxRange;
        if (blockHit.getType() != HitResult.Type.MISS) {
            maxDistSqr = blockHit.getLocation().distanceToSqr(eyePos);
        }

        AABB searchBox = player.getBoundingBox().expandTowards(lookVec.scale(maxRange)).inflate(1.5D);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                player,
                eyePos,
                endPos,
                searchBox,
                entity -> entity instanceof LivingEntity living && living.isAlive() && living != player && !living.isSpectator(),
                maxDistSqr
        );

        if (entityHit != null) {
            return entityHit.getEntity();
        }

        // Запасной поиск: ближайшая сущность в узком конусе взгляда
        List<Entity> candidates = player.level().getEntities(
                player,
                searchBox,
                entity -> entity instanceof LivingEntity living && living.isAlive() && living != player && !living.isSpectator()
        );

        Entity best = null;
        double bestDot = 0.965D; // около 15 градусов от центра прицела
        for (Entity candidate : candidates) {
            if (candidate.distanceToSqr(eyePos) > maxDistSqr) {
                continue;
            }
            Vec3 toCenter = candidate.getBoundingBox().getCenter().subtract(eyePos).normalize();
            double dot = lookVec.dot(toCenter);
            if (dot > bestDot) {
                bestDot = dot;
                best = candidate;
            }
        }
        return best;
    }
}