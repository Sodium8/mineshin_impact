package com.sodium.casinomania.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = "casinomania", value = Dist.CLIENT)
public class PlayerCardThrowAnimation {
    
    private static final Map<UUID, Long> throwTimestamps = new HashMap<>();
    private static final float ANIMATION_DURATION = 0.5F; // 0.5 seconds for elegant motion
    
    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        if (event.getEntity() instanceof AbstractClientPlayer player) {
            UUID playerId = player.getUUID();
            long currentTime = System.currentTimeMillis();
            
            // Check if this player has an active throw animation
            Long lastThrow = throwTimestamps.get(playerId);
            if (lastThrow != null) {
                float timeSinceThrow = (currentTime - lastThrow) / 1000.0F;
                float progress = Mth.clamp(timeSinceThrow / ANIMATION_DURATION, 0.0F, 1.0F);
                
                if (progress < 1.0F) {
                    // Apply the custom animation BEFORE the player is rendered
                    applyCustomAnimation(event.getPoseStack(), player, progress);
                    
                    // Debug: print animation progress
                    if (progress < 0.1F) {
                        System.out.println("[Casinomania] Animation active for player " + playerId + ", progress: " + progress);
                    }
                }
            }
        }
    }
    
    private static void applyCustomAnimation(PoseStack poseStack, AbstractClientPlayer player, float progress) {
        // Use the elegant card throw animation definition
        float easedProgress = easeInOutCubic(progress);
        
        // Calculate animation values (reduced angles for elegance)
        float armRotation = Mth.sin(easedProgress * Mth.PI) * 25.0F;
        float forwardMotion = Mth.sin(easedProgress * Mth.PI) * 0.2F;
        float liftMotion = Mth.sin(easedProgress * Mth.PI) * 0.1F;
        float bodyRotation = Mth.sin(easedProgress * Mth.PI) * 6.0F;
        float tiltRotation = Mth.sin(easedProgress * Mth.PI) * 3.0F;
        
        // Apply a simple, consistent animation that works in all directions
        // Use a combination of translations and rotations that are direction-agnostic
        
        // Simple forward motion in the direction the player is facing
        float playerYaw = player.getYHeadRot();
        float yawRadians = (float) Math.toRadians(playerYaw);
        float directionX = Mth.sin(yawRadians);
        float directionZ = Mth.cos(yawRadians);
        
        // Forward motion in the direction the player is facing
        float forwardX = forwardMotion * directionX;
        float forwardZ = forwardMotion * directionZ;
        poseStack.translate(forwardX, 0.0F, forwardZ);
        
        // Upward lift (always vertical)
        poseStack.translate(0.0F, liftMotion, 0.0F);
        
        // Simple body rotation for elegance
        poseStack.mulPose(Axis.YP.rotationDegrees(bodyRotation));
        
        // Simple tilt for elegance
        poseStack.mulPose(Axis.ZP.rotationDegrees(tiltRotation));
    }
    
    /**
     * Smooth easing function for elegant animation
     * cubic ease-in-out: slow start, fast middle, slow end
     */
    private static float easeInOutCubic(float x) {
        return x < 0.5F 
            ? 4.0F * x * x * x 
            : 1.0F - (float) Math.pow(-2.0F * x + 2.0F, 3.0F) / 2.0F;
    }
    
    /**
     * Trigger the throw animation for a player
     * Call this when a card is actually thrown
     */
    public static void triggerThrowAnimation(UUID playerId) {
        throwTimestamps.put(playerId, System.currentTimeMillis());
        System.out.println("[Casinomania] Triggered card throw animation for player: " + playerId);
    }
}