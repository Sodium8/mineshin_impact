package com.sodium.casinomania.entity.projectile;

import com.sodium.casinomania.entity.ModProjectiles;
import com.sodium.casinomania.item.ModItems;
import com.sodium.casinomania.item.custom.CardItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import java.util.UUID;

public class SpadesBoomerang extends Projectile implements ItemSupplier {
    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID =
            SynchedEntityData.defineId(SpadesBoomerang.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> RETURNING =
            SynchedEntityData.defineId(SpadesBoomerang.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> GUIDED =
            SynchedEntityData.defineId(SpadesBoomerang.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> GUIDED_DISTANCE =
            SynchedEntityData.defineId(SpadesBoomerang.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> BONUS_DAMAGE =
            SynchedEntityData.defineId(SpadesBoomerang.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> CARD_SYMBOL =
            SynchedEntityData.defineId(SpadesBoomerang.class, EntityDataSerializers.STRING);

    private static final int DAMAGE_PER_CARD_RANK = 2;
    private static final int MAX_RETURN_TICKS = 300;
    private static final int MAX_GUIDED_TICKS = 600;
    private static final double DEFAULT_GUIDED_DISTANCE = 4.5D;
    private static final double MIN_GUIDED_DISTANCE = 1.0D;
    private static final double MAX_GUIDED_DISTANCE = 12.0D;
    private static final double GUIDED_FOLLOW_SPEED = 0.85D;

    public Deque<Vec3> trailPositions = new ArrayDeque<>();
    private static final int MAX_TRAIL_POINTS = 120;
    public boolean returnable = true;
    public final AnimationState flyAnimationState = new AnimationState();

    private int maxFlightTicks = 40;
    private LivingEntity cachedOwner;
    private int flightTicks = 0;
    private int returnTicks = 0;
    private int guidedTicks = 0;

    public SpadesBoomerang(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
    }

    public SpadesBoomerang(Level level, LivingEntity owner, String cardSymbol) {
        this(ModProjectiles.SPADES_BOOMERANG.get(), level);
        this.setOwner(owner);
        String safeSymbol = cardSymbol != null ? cardSymbol : "";
        this.entityData.set(CARD_SYMBOL, safeSymbol);

        String rankPart = safeSymbol.length() > 1 ? safeSymbol.substring(1) : "";
        float rankValue = 1.0F;
        try {
            rankValue = CardItem.praseCardInt(rankPart);
        } catch (Throwable ignored) {
        }

        this.maxFlightTicks = Math.max(5, (int) (30.0D * ((double) rankValue / 10.0D)));
        this.setPos(owner.getX(), owner.getEyeY() - 0.1D, owner.getZ());
        this.entityData.set(BONUS_DAMAGE, parseCardBonusDamage(safeSymbol));
    }

    private static int parseCardBonusDamage(String cardSymbol) {
        if (cardSymbol == null || cardSymbol.isEmpty()) {
            return 0;
        }
        if (cardSymbol.contains("A")) {
            return 10;
        } else if (cardSymbol.contains("J")) {
            return 8;
        } else if (cardSymbol.contains("Q")) {
            return 6;
        } else if (cardSymbol.contains("K")) {
            return 4;
        } else {
            try {
                int rank = Integer.parseInt(cardSymbol.substring(1));
                return Math.max(0, rank * DAMAGE_PER_CARD_RANK);
            } catch (NumberFormatException | IndexOutOfBoundsException ignored) {
                return 0;
            }
        }
    }

    public String getCardSym() {
        return this.entityData.get(CARD_SYMBOL);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER_UUID, Optional.empty());
        builder.define(RETURNING, false);
        builder.define(GUIDED, false);
        builder.define(GUIDED_DISTANCE, (float) DEFAULT_GUIDED_DISTANCE);
        builder.define(BONUS_DAMAGE, 0);
        builder.define(CARD_SYMBOL, "");
    }

    public double getGuidedDistance() {
        return this.entityData.get(GUIDED_DISTANCE);
    }

    public void setGuidedDistance(double distance) {
        float clamped = (float) Mth.clamp(distance, MIN_GUIDED_DISTANCE, MAX_GUIDED_DISTANCE);
        this.entityData.set(GUIDED_DISTANCE, clamped);
    }

    public void adjustGuidedDistance(double delta) {
        setGuidedDistance(getGuidedDistance() + delta);
    }

    @Override
    public void setOwner(Entity owner) {
        super.setOwner(owner);
        if (owner instanceof LivingEntity living) {
            this.cachedOwner = living;
            this.entityData.set(OWNER_UUID, Optional.of(living.getUUID()));
        } else if (owner == null) {
            this.cachedOwner = null;
            this.entityData.set(OWNER_UUID, Optional.empty());
        }
    }

    @Override
    public LivingEntity getOwner() {
        if (this.cachedOwner != null && this.cachedOwner.isAlive()) {
            return this.cachedOwner;
        }
        UUID uuid = this.entityData.get(OWNER_UUID).orElse(null);
        if (uuid != null) {
            if (this.level() instanceof ServerLevel serverLevel) {
                Entity entity = serverLevel.getEntity(uuid);
                if (entity instanceof LivingEntity living) {
                    this.cachedOwner = living;
                    return living;
                }
            } else {
                for (Player player : this.level().players()) {
                    if (player.getUUID().equals(uuid)) {
                        this.cachedOwner = player;
                        return player;
                    }
                }
            }
        }
        Entity superOwner = super.getOwner();
        return superOwner instanceof LivingEntity living ? living : null;
    }

    public boolean isReturning() {
        return this.entityData.get(RETURNING);
    }

    private void setReturning(boolean returning) {
        this.entityData.set(RETURNING, returning);
    }

    public boolean isGuided() {
        return this.entityData.get(GUIDED);
    }

    public void setGuided(boolean guided) {
        this.entityData.set(GUIDED, guided);
        if (guided) {
            this.setReturning(false);
            this.setGuidedDistance(DEFAULT_GUIDED_DISTANCE);
            this.guidedTicks = 0;
        }
    }

    public void releaseGuidance() {
        if (!this.level().isClientSide() && this.isGuided()) {
            this.setGuided(false);
            this.startReturning();
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, entity);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            this.flyAnimationState.startIfStopped(this.tickCount);
            Vec3 currentPos = this.position().add(0.0D, -0.1D, 0.0D);
            this.trailPositions.addLast(currentPos);
            while (this.trailPositions.size() > MAX_TRAIL_POINTS) {
                this.trailPositions.removeFirst();
            }
        }

        LivingEntity owner = this.getOwner();
        if (!this.level().isClientSide() && (owner == null || !owner.isAlive())) {
            this.discard();
            return;
        }

        if (this.isReturning()) {
            this.returnTicks++;
            if (this.returnTicks > MAX_RETURN_TICKS || owner == null) {
                if (!this.level().isClientSide()) {
                    this.discard();
                }
                return;
            }

            Vec3 targetPos = owner.position().add(0.0D, owner.getEyeHeight() * 0.5D, 0.0D);
            Vec3 toOwner = targetPos.subtract(this.position());
            double dist = toOwner.length();

            if (dist < 1.25D) {
                if (!this.level().isClientSide()) {
                    String symbol = this.getCardSym();
                    if (!symbol.isEmpty() && this.returnable) {
                        ItemEntity item = new ItemEntity(
                                this.level(),
                                owner.getX(),
                                owner.getY(),
                                owner.getZ(),
                                new ItemStack(ModItems.getCardBySymbol(symbol))
                        );
                        this.level().addFreshEntity(item);
                    }
                    this.discard();
                }
                return;
            }

            Vec3 dir = toOwner.scale(1.0D / dist);
            this.setDeltaMovement(dir.scale(1.4D));
            this.move(MoverType.SELF, this.getDeltaMovement());
        } else if (this.isGuided()) {
            this.guidedTicks++;

            if (!(owner instanceof Player player) || !player.isUsingItem() || this.guidedTicks > MAX_GUIDED_TICKS) {
                if (!this.level().isClientSide()) {
                    this.releaseGuidance();
                }
                return;
            }

            double distance = this.getGuidedDistance();
            Vec3 desiredPos = player.getEyePosition().add(player.getLookAngle().normalize().scale(distance));
            Vec3 toDesired = desiredPos.subtract(this.position());
            double dist = toDesired.length();
            if (dist > 0.001D) {
                double speed = Math.min(GUIDED_FOLLOW_SPEED, dist * 0.65D);
                this.setDeltaMovement(toDesired.scale(speed / dist));
            } else {
                this.setDeltaMovement(Vec3.ZERO);
            }

            HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hitResult.getType() != HitResult.Type.MISS) {
                this.onGuidedHit(hitResult);
            }

            this.move(MoverType.SELF, this.getDeltaMovement());
            this.checkInsideBlocks();
        } else {
            this.flightTicks++;
            if (this.flightTicks > this.maxFlightTicks) {
                if (!this.level().isClientSide()) {
                    this.startReturning();
                }
            }

            HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hitResult.getType() != HitResult.Type.MISS) {
                this.onHit(hitResult);
            }

            this.move(MoverType.SELF, this.getDeltaMovement());
            this.checkInsideBlocks();
        }
    }

    private void onGuidedHit(HitResult hitResult) {
        if (this.level().isClientSide() || !(hitResult instanceof EntityHitResult entityHit)) {
            return;
        }

        Entity target = entityHit.getEntity();
        LivingEntity owner = this.getOwner();
        if (owner == null || target == owner || !this.canHitEntity(target)) {
            return;
        }

        DamageSource damageSource = (owner instanceof Player player)
                ? this.level().damageSources().playerAttack(player)
                : this.level().damageSources().mobAttack(owner);

        float damage = calculateDamage(owner);
        if (target.hurt(damageSource, damage)) {
            Vec3 knockback = target.position().subtract(this.position()).normalize();
            target.push(knockback.x * 0.45D, 0.3D, knockback.z * 0.45D);
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (!super.canHitEntity(target)) {
            return false;
        }
        LivingEntity owner = this.getOwner();
        return target != owner;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide()) {
            return;
        }

        Entity target = result.getEntity();
        LivingEntity owner = this.getOwner();
        if (owner == null || target == owner) {
            return;
        }

        DamageSource damageSource = (owner instanceof Player player)
                ? this.level().damageSources().playerAttack(player)
                : this.level().damageSources().mobAttack(owner);

        float damage = calculateDamage(owner);
        if (target.hurt(damageSource, damage)) {
            Vec3 knockback = target.position().subtract(this.position()).normalize();
            target.push(knockback.x * 0.5D, 0.35D, knockback.z * 0.5D);
        }

        this.startReturning();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide() && !this.isReturning() && !this.isGuided()) {
            this.startReturning();
        }
    }

    private void startReturning() {
        this.setReturning(true);
        this.returnTicks = 0;

        if (!this.level().isClientSide()) {
            this.level().playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    SoundEvents.TRIDENT_RETURN,
                    this.getSoundSource(),
                    1.0F,
                    1.0F
            );
        }
    }

    private float calculateDamage(LivingEntity owner) {
        float baseDamage = 2.0F + this.entityData.get(BONUS_DAMAGE);
        if (owner.getMainHandItem().getItem() instanceof CardItem cardItem) {
            baseDamage += parseCardBonusDamage(cardItem.getCardSymbol());
        }
        return baseDamage;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            this.entityData.set(OWNER_UUID, Optional.of(tag.getUUID("Owner")));
        }
        this.setReturning(tag.getBoolean("Returning"));
        this.setGuided(tag.getBoolean("Guided"));
        if (tag.contains("GuidedDistance")) {
            this.setGuidedDistance(tag.getFloat("GuidedDistance"));
        }
        this.returnTicks = tag.getInt("ReturnTicks");
        this.flightTicks = tag.getInt("FlightTicks");
        this.guidedTicks = tag.getInt("GuidedTicks");
        if (tag.contains("MaxFlightTicks")) {
            this.maxFlightTicks = tag.getInt("MaxFlightTicks");
        }
        this.entityData.set(BONUS_DAMAGE, tag.getInt("BonusDamage"));
        if (tag.contains("CardSymbol")) {
            this.entityData.set(CARD_SYMBOL, tag.getString("CardSymbol"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.entityData.get(OWNER_UUID).ifPresent(uuid -> tag.putUUID("Owner", uuid));
        tag.putBoolean("Returning", this.isReturning());
        tag.putBoolean("Guided", this.isGuided());
        tag.putFloat("GuidedDistance", (float) this.getGuidedDistance());
        tag.putInt("ReturnTicks", this.returnTicks);
        tag.putInt("FlightTicks", this.flightTicks);
        tag.putInt("GuidedTicks", this.guidedTicks);
        tag.putInt("MaxFlightTicks", this.maxFlightTicks);
        tag.putInt("BonusDamage", this.entityData.get(BONUS_DAMAGE));
        tag.putString("CardSymbol", this.getCardSym());
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public ItemStack getItem() {
        String symbol = this.getCardSym();
        return symbol.isEmpty() ? ItemStack.EMPTY : new ItemStack(ModItems.getCardBySymbol(symbol));
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 4096.0D;
    }
}