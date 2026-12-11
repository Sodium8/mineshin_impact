package com.sodium.casinomania.item.custom;

import com.sodium.casinomania.entity.projectile.ClubsBombProjectile;
import com.sodium.casinomania.entity.projectile.SpadesBoomerang;
import com.sodium.casinomania.networking.packets.CardThrowAnimationPayload;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CardItem extends Item {
    private static final float LAUNCH_INACCURACY = 0.5F;
    private static final float FAN_STEP_YAW = 10.0F;
    private static final float ACE_STEP_YAW = 10.0F;
    private static final double KING_SPAWN_DISTANCE = 2.0D;
    private static final float CLUBS_THROW_VELOCITY = 1.25F;
    private static final String TAG_GUIDED_BOOMERANG_UUID = "GuidedBoomerangUuid";

    private final String card;

    public CardItem(String crd) {
        super(new Item.Properties());
        card = crd;
    }

    public static int praseCardInt(String rank) {
        return switch (rank) {
            case "2" -> 2;
            case "3" -> 3;
            case "4" -> 4;
            case "5" -> 5;
            case "6" -> 6;
            case "7" -> 7;
            case "8" -> 8;
            case "9" -> 9;
            case "10" -> 10;
            case "J" -> 11;
            case "Q" -> 12;
            case "K" -> 13;
            case "A" -> 14;
            default -> 1;
        };
    }

    public String getCardSymbol() {
        return card;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        if ("♠K".equals(card)) {
            return 72000;
        }
        return super.getUseDuration(stack, entity);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        if ("♠K".equals(card)) {
            return UseAnim.BOW;
        }
        return super.getUseAnimation(stack);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack itemstack = player.getItemInHand(usedHand);

        if ("♠K".equals(card)) {
            level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.TRIDENT_THROW,
                    SoundSource.PLAYERS,
                    0.8F,
                    1.0F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
            );

            if (!level.isClientSide()) {
                // Send animation packet to all clients
                if (player instanceof ServerPlayer serverPlayer) {
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                        serverPlayer,
                        new CardThrowAnimationPayload(serverPlayer.getUUID())
                    );
                }
                
                releaseActiveGuidedBoomerang(level, itemstack);

                Vec3 spawnPos = player.getEyePosition().add(player.getLookAngle().normalize().scale(KING_SPAWN_DISTANCE));
                SpadesBoomerang boomerang = new SpadesBoomerang(level, player, card);
                boomerang.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
                boomerang.setGuided(true);
                boomerang.returnable = true;
                level.addFreshEntity(boomerang);

                saveGuidedBoomerangUuid(itemstack, boomerang.getUUID());
            }

            player.startUsingItem(usedHand);
            player.awardStat(Stats.ITEM_USED.get(this));
            return InteractionResultHolder.consume(itemstack);
        }

        if (card.startsWith("♠")) {
            String rank = card.substring(1).toUpperCase();
            float launchVelocity = 1.5F;

            level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.TRIDENT_THROW,
                    SoundSource.PLAYERS,
                    0.8F,
                    1.0F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
            );

            if (!level.isClientSide()) {
                // Send animation packet to all clients
                if (player instanceof ServerPlayer serverPlayer) {
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                        serverPlayer,
                        new CardThrowAnimationPayload(serverPlayer.getUUID())
                    );
                }
                
                List<float[]> angles = getShotAngles(player, rank);
                boolean chosen = false;
                for (float[] yawPitch : angles) {
                    SpadesBoomerang boomerang = new SpadesBoomerang(level, player, card);
                    boomerang.setPos(player.getX(), player.getEyeY() - 0.1D, player.getZ());
                    boomerang.shootFromRotation(
                            player,
                            yawPitch[1],
                            yawPitch[0],
                            0.0F,
                            launchVelocity,
                            LAUNCH_INACCURACY
                    );
                    if (chosen) {
                        boomerang.returnable = false;
                    }
                    level.addFreshEntity(boomerang);
                    chosen = true;
                }
            }

            player.awardStat(Stats.ITEM_USED.get(this));

            if (!player.getAbilities().instabuild) {
                itemstack.shrink(1);
            }

            return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
        }

        if (card.startsWith("♣")) {
            String rank = card.substring(1).toUpperCase();
            int rankValue = praseCardInt(rank);

            // 2-10: взрыв на месте, сила пропорциональна номиналу
            if (rankValue >= 2 && rankValue <= 10) {
                level.playSound(
                        null,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        SoundEvents.EGG_THROW,
                        SoundSource.PLAYERS,
                        0.8F,
                        1.0F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
                );

                if (!level.isClientSide()) {
                    // Send animation packet to all clients
                    if (player instanceof ServerPlayer serverPlayer) {
                        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                            serverPlayer,
                            new CardThrowAnimationPayload(serverPlayer.getUUID())
                        );
                    }
                    
                    ClubsBombProjectile bomb = new ClubsBombProjectile(level, player, card);
                    bomb.setPos(player.getX(), player.getEyeY() - 0.1D, player.getZ());
                    bomb.setDeltaMovement(Vec3.ZERO);
                    level.addFreshEntity(bomb);
                }

                player.awardStat(Stats.ITEM_USED.get(this));
                if (!player.getAbilities().instabuild) {
                    itemstack.shrink(1);
                }
                return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
            }

            // Король (K): королевское разрушение - мощнейший взрыв с цепной реакцией
            if ("K".equals(rank)) {
                level.playSound(
                        null,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        SoundEvents.GENERIC_EXPLODE,
                        SoundSource.PLAYERS,
                        1.0F,
                        0.8F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
                );

                if (!level.isClientSide()) {
                    // Send animation packet to all clients
                    if (player instanceof ServerPlayer serverPlayer) {
                        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                            serverPlayer,
                            new CardThrowAnimationPayload(serverPlayer.getUUID())
                        );
                    }
                    
                    ClubsBombProjectile kingBomb = new ClubsBombProjectile(level, player, card);
                    kingBomb.shootFromRotation(
                            player,
                            player.getXRot(),
                            player.getYRot(),
                            0.0F,
                            CLUBS_THROW_VELOCITY * 1.2F, // Slightly faster for royal elegance
                            LAUNCH_INACCURACY * 0.5F // More accurate for a king
                    );
                    level.addFreshEntity(kingBomb);
                }

                player.awardStat(Stats.ITEM_USED.get(this));
                if (!player.getAbilities().instabuild) {
                    itemstack.shrink(1);
                }
                return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
            }

            // Валет (J) и Дама (Q): метательный снаряд с гравитацией и каскадными взрывами
            if ("J".equals(rank) || "Q".equals(rank)) {
                level.playSound(
                        null,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        SoundEvents.EGG_THROW,
                        SoundSource.PLAYERS,
                        0.8F,
                        1.0F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
                );

                if (!level.isClientSide()) {
                    // Send animation packet to all clients
                    if (player instanceof ServerPlayer serverPlayer) {
                        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                            serverPlayer,
                            new CardThrowAnimationPayload(serverPlayer.getUUID())
                        );
                    }
                    
                    ClubsBombProjectile bomb = new ClubsBombProjectile(level, player, card);
                    bomb.shootFromRotation(
                            player,
                            player.getXRot(),
                            player.getYRot(),
                            0.0F,
                            CLUBS_THROW_VELOCITY,
                            LAUNCH_INACCURACY
                    );
                    level.addFreshEntity(bomb);
                }

                player.awardStat(Stats.ITEM_USED.get(this));
                if (!player.getAbilities().instabuild) {
                    itemstack.shrink(1);
                }
                return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
            }
            if ("A".equals(rank)) {
                level.playSound(
                        null,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        SoundEvents.FIREWORK_ROCKET_LAUNCH,
                        SoundSource.PLAYERS,
                        0.9F,
                        1.0F
                );

                if (!level.isClientSide()) {
                    // Send animation packet to all clients
                    if (player instanceof ServerPlayer serverPlayer) {
                        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                            serverPlayer,
                            new CardThrowAnimationPayload(serverPlayer.getUUID())
                        );
                    }
                    
                    Entity target = findTargetEntity(player, 1000.0D);
                    ClubsBombProjectile rocket = new ClubsBombProjectile(level, player, card);
                    rocket.setPos(player.getX(), player.getEyeY() - 0.1D, player.getZ());
                    if (target != null) {
                        rocket.setHomingTarget(target);
                        Vec3 dir = target.getBoundingBox().getCenter().subtract(rocket.position()).normalize();
                        rocket.setDeltaMovement(dir.scale(1.45D));
                    } else {
                        rocket.shootFromRotation(
                                player,
                                player.getYRot(),
                                player.getXRot(),
                                0.0F,
                                1.45F,
                                LAUNCH_INACCURACY
                        );
                    }
                    level.addFreshEntity(rocket);
                }

                player.awardStat(Stats.ITEM_USED.get(this));
                if (!player.getAbilities().instabuild) {
                    itemstack.shrink(1);
                }
                return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
            }
        }

        return super.use(level, player, usedHand);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        if ("♠K".equals(card) && !level.isClientSide()) {
            releaseActiveGuidedBoomerang(level, stack);
        }
        super.releaseUsing(stack, level, livingEntity, timeCharged);
    }

    @Nullable
    public static UUID getGuidedBoomerangUuid(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return null;
        }
        CompoundTag tag = customData.copyTag();
        return tag.hasUUID(TAG_GUIDED_BOOMERANG_UUID) ? tag.getUUID(TAG_GUIDED_BOOMERANG_UUID) : null;
    }
    @Nullable
    private static Entity findTargetEntity(Player player, double maxRange) {
        Vec3 eyePos = player.getEyePosition();
        Vec3 lookVec = player.getLookAngle().normalize();
        Vec3 endPos = eyePos.add(lookVec.scale(maxRange));

        net.minecraft.world.phys.BlockHitResult blockHit = player.level().clip(new net.minecraft.world.level.ClipContext(
                eyePos,
                endPos,
                net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE,
                player
        ));

        double maxDistSqr = maxRange * maxRange;
        if (blockHit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
            maxDistSqr = blockHit.getLocation().distanceToSqr(eyePos);
        }

        net.minecraft.world.phys.AABB searchBox = player.getBoundingBox().expandTowards(lookVec.scale(maxRange)).inflate(1.5D);
        net.minecraft.world.phys.EntityHitResult entityHit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(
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

        Entity best = null;
        double bestDot = 0.965D;
        for (Entity candidate : player.level().getEntities(
                player,
                searchBox,
                entity -> entity instanceof LivingEntity living && living.isAlive() && living != player && !living.isSpectator()
        )) {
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
    private void saveGuidedBoomerangUuid(ItemStack stack, UUID uuid) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putUUID(TAG_GUIDED_BOOMERANG_UUID, uuid));
    }

    private void releaseActiveGuidedBoomerang(Level level, ItemStack stack) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        UUID uuid = getGuidedBoomerangUuid(stack);
        if (uuid == null) {
            return;
        }

        Entity entity = serverLevel.getEntity(uuid);
        if (entity instanceof SpadesBoomerang boomerang && boomerang.isAlive()) {
            boomerang.releaseGuidance();
        }

        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(TAG_GUIDED_BOOMERANG_UUID));
    }

    private List<float[]> getShotAngles(Player player, String rank) {
        float baseYaw = player.getYRot();
        float basePitch = player.getXRot();
        List<float[]> result = new ArrayList<>();

        if ("A".equals(rank)) {
            int steps = Math.max(1, Math.round(360.0F / ACE_STEP_YAW));
            for (int i = 0; i < steps; i++) {
                float yaw = Mth.wrapDegrees(baseYaw + i * ACE_STEP_YAW);
                result.add(new float[]{yaw, 0.0F});
            }
            return result;
        }

        int count = switch (rank) {
            case "J" -> 3;
            case "Q" -> 5;
            default -> 1;
        };

        float startOffset = -((count - 1) * FAN_STEP_YAW) / 2.0F;
        for (int i = 0; i < count; i++) {
            float yaw = Mth.wrapDegrees(baseYaw + startOffset + i * FAN_STEP_YAW);
            result.add(new float[]{yaw, basePitch});
        }
        return result;
    }

}