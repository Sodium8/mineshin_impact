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
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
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

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

public class ClubsBombProjectile extends Projectile implements ItemSupplier {
    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID =
            SynchedEntityData.defineId(ClubsBombProjectile.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Optional<UUID>> TARGET_UUID =
            SynchedEntityData.defineId(ClubsBombProjectile.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<String> CARD_SYMBOL =
            SynchedEntityData.defineId(ClubsBombProjectile.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> GENERATION =
            SynchedEntityData.defineId(ClubsBombProjectile.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> LANDED =
            SynchedEntityData.defineId(ClubsBombProjectile.class, EntityDataSerializers.BOOLEAN);

    private static final double GRAVITY = 0.045D;
    private static final float BASE_EXPLOSION_POWER = 5F;
    private static final float ACE_EXPLOSION_POWER = 6.0F;
    private static final float NUMBER_POWER_PER_RANK = 1F;
    private static final int FUSE_TICKS = 60;
    private static final int MAX_HOMING_TICKS = 240;
    private static final double HOMING_SPEED = 1.45D;
    private static final double HOMING_TURN_LERP = 0.55D;
    private static final float SPLIT_SPEED = 0.85F;
    private static final double SPLIT_UPWARD_BOOST = 0.25D;

    private static final Vec3[] CARDINAL_DIRS = {
            new Vec3(0.0D, 0.0D, -1.0D),
            new Vec3(1.0D, 0.0D, 0.0D),
            new Vec3(0.0D, 0.0D, 1.0D),
            new Vec3(-1.0D, 0.0D, 0.0D)
    };

    public final AnimationState flyAnimationState = new AnimationState();

    private LivingEntity cachedOwner;
    private Entity cachedTarget;
    private boolean exploded = false;
    private int landedTicks = 0;
    private int homingTicks = 0;

    public ClubsBombProjectile(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
    }

    public ClubsBombProjectile(Level level, LivingEntity owner, String cardSymbol) {
        this(level, owner, cardSymbol, 0);
    }

    public ClubsBombProjectile(Level level, LivingEntity owner, String cardSymbol, int generation) {
        this(ModProjectiles.CLUBS_BOMB.get(), level);
        this.setOwner(owner);
        this.entityData.set(CARD_SYMBOL, cardSymbol != null ? cardSymbol : "♣J");
        this.entityData.set(GENERATION, Math.max(0, generation));
        this.entityData.set(LANDED, false);
        if (owner != null) {
            this.setPos(owner.getX(), owner.getEyeY() - 0.1D, owner.getZ());
        }
    }

    public String getCardSym() {
        return this.entityData.get(CARD_SYMBOL);
    }

    public int getGeneration() {
        return this.entityData.get(GENERATION);
    }

    private void setGeneration(int generation) {
        this.entityData.set(GENERATION, Math.max(0, generation));
    }

    public boolean isLanded() {
        return this.entityData.get(LANDED);
    }

    private void setLanded(boolean landed) {
        this.entityData.set(LANDED, landed);
    }

    public void setHomingTarget(@Nullable Entity target) {
        this.cachedTarget = target;
        this.entityData.set(TARGET_UUID, target != null ? Optional.of(target.getUUID()) : Optional.empty());
    }

    @Nullable
    public Entity getHomingTarget() {
        if (this.cachedTarget != null && this.cachedTarget.isAlive() && !this.cachedTarget.isRemoved()) {
            return this.cachedTarget;
        }
        UUID uuid = this.entityData.get(TARGET_UUID).orElse(null);
        if (uuid == null) {
            return null;
        }
        Entity entity = findEntityByUuid(this.level(), uuid);
        if (entity != null && entity.isAlive() && !entity.isRemoved()) {
            this.cachedTarget = entity;
            return entity;
        }
        return null;
    }

    @Nullable
    private static Entity findEntityByUuid(Level level, UUID uuid) {
        if (level instanceof ServerLevel serverLevel) {
            return serverLevel.getEntity(uuid);
        }

        // Клиент
        if (level instanceof net.minecraft.client.multiplayer.ClientLevel clientLevel) {
            for (Entity entity : clientLevel.entitiesForRendering()) {
                if (uuid.equals(entity.getUUID())) {
                    return entity;
                }
            }
        }

        return null;
    }

    private boolean isTimedNumberCard() {
        String sym = this.getCardSym();
        if (!sym.startsWith("♣") || sym.length() < 2) {
            return false;
        }
        int rank = CardItem.praseCardInt(sym.substring(1).toUpperCase());
        return rank >= 2 && rank <= 10;
    }

    private boolean isClubsAce() {
        return "♣A".equals(this.getCardSym());
    }

    private float getNumberCardExplosionPower() {
        String sym = this.getCardSym();
        int rank = sym.length() > 1 ? CardItem.praseCardInt(sym.substring(1).toUpperCase()) : 2;
        return Math.max(2, Math.min(10, rank)) * NUMBER_POWER_PER_RANK;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER_UUID, Optional.empty());
        builder.define(TARGET_UUID, Optional.empty());
        builder.define(CARD_SYMBOL, "♣J");
        builder.define(GENERATION, 0);
        builder.define(LANDED, false);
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
            Entity entity = findEntityByUuid(this.level(), uuid);
            if (entity instanceof LivingEntity living) {
                this.cachedOwner = living;
                return living;
            }
        }
        Entity superOwner = super.getOwner();
        return superOwner instanceof LivingEntity living ? living : null;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, entity);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            if (this.isLanded()) {
                this.flyAnimationState.stop();
            } else {
                this.flyAnimationState.startIfStopped(this.tickCount);
            }
        }

        if (this.isLanded()) {
            this.setDeltaMovement(Vec3.ZERO);
            if (!this.level().isClientSide() && !this.exploded) {
                this.landedTicks++;
                if (this.landedTicks >= FUSE_TICKS) {
                    explodeNumberCard(this.position());
                }
            }
            return;
        }

        Entity homingTarget = this.getHomingTarget();
        if (!this.level().isClientSide() && !this.exploded) {
            if (homingTarget != null) {
                this.homingTicks++;
                if (this.homingTicks > MAX_HOMING_TICKS) {
                    onImpact(this.position());
                    return;
                }

                Vec3 aimPos = homingTarget.getBoundingBox().getCenter();
                Vec3 toTarget = aimPos.subtract(this.position());
                double dist = toTarget.length();
                if (dist <= 1.1D) {
                    onImpact(aimPos);
                    return;
                }

                Vec3 desiredVel = toTarget.scale(HOMING_SPEED / dist);
                Vec3 currentVel = this.getDeltaMovement();
                Vec3 blendedVel = currentVel.lerp(desiredVel, HOMING_TURN_LERP);
                if (blendedVel.lengthSqr() > 1.0E-6D) {
                    blendedVel = blendedVel.normalize().scale(HOMING_SPEED);
                }
                this.setDeltaMovement(blendedVel);
            } else {
                Vec3 motion = this.getDeltaMovement();
                this.setDeltaMovement(motion.x * 0.99D, motion.y - GRAVITY, motion.z * 0.99D);
            }

            HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hitResult.getType() != HitResult.Type.MISS) {
                this.onHit(hitResult);
                return;
            }
        } else {
            // На клиенте: если это ракета с целью, гравитацию не добавляем, чтобы она не проваливалась
            if (!(this.isClubsAce() && homingTarget != null)) {
                Vec3 motion = this.getDeltaMovement();
                this.setDeltaMovement(motion.x * 0.99D, motion.y - GRAVITY, motion.z * 0.99D);
            }
        }

        this.move(MoverType.SELF, this.getDeltaMovement());
        this.checkInsideBlocks();

        if (!this.level().isClientSide() && !this.exploded && (this.onGround() || this.verticalCollision)) {
            if (this.isTimedNumberCard()) {
                landNumberCard();
            } else {
                onImpact(this.position());
            }
        }
    }

    private void landNumberCard() {
        if (this.isLanded()) {
            return;
        }
        this.setLanded(true);
        this.landedTicks = 0;
        this.setDeltaMovement(Vec3.ZERO);
    }

    private void explodeNumberCard(Vec3 pos) {
        this.exploded = true;
        if (this.level() instanceof ServerLevel serverLevel) {
            Entity sourceEntity = this.getOwner() != null ? this.getOwner() : this;
            createExplosion(serverLevel, sourceEntity, pos, getNumberCardExplosionPower());
        }
        this.discard();
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (!super.canHitEntity(target)) {
            return false;
        }
        return target != this.getOwner();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide() || this.exploded || this.isLanded()) {
            return;
        }
        if (this.isTimedNumberCard()) {
            return;
        }
        onImpact(result.getLocation());
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (this.level().isClientSide() || this.exploded || this.isLanded()) {
            return;
        }
        if (this.isTimedNumberCard()) {
            this.setPos(result.getLocation().x, result.getLocation().y, result.getLocation().z);
            landNumberCard();
            return;
        }
        onImpact(result.getLocation());
    }

    private void onImpact(Vec3 hitPos) {
        this.exploded = true;
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            this.discard();
            return;
        }

        LivingEntity owner = this.getOwner();
        Entity sourceEntity = owner != null ? owner : this;
        String symbol = this.getCardSym();

        if (this.isClubsAce()) {
            createExplosion(serverLevel, sourceEntity, hitPos, ACE_EXPLOSION_POWER);
            this.discard();
            return;
        }

        int gen = this.getGeneration();
        float power = switch (gen) {
            case 0 -> BASE_EXPLOSION_POWER;
            case 1 -> BASE_EXPLOSION_POWER * 0.85F;
            default -> BASE_EXPLOSION_POWER * 0.70F;
        };

        createExplosion(serverLevel, sourceEntity, hitPos, power);

        int maxGenerations = symbol.endsWith("Q") ? 2 : 1;
        if (gen < maxGenerations) {
            spawnSplitProjectiles(serverLevel, owner, symbol, hitPos, gen + 1);
        }

        this.discard();
    }

    private void spawnSplitProjectiles(ServerLevel level, LivingEntity owner, String symbol, Vec3 origin, int nextGen) {
        for (Vec3 dir : CARDINAL_DIRS) {
            ClubsBombProjectile child = new ClubsBombProjectile(level, owner, symbol, nextGen);
            child.setPos(origin.x, origin.y + 0.15D, origin.z);
            child.setDeltaMovement(
                    dir.x * SPLIT_SPEED,
                    SPLIT_UPWARD_BOOST,
                    dir.z * SPLIT_SPEED
            );
            level.addFreshEntity(child);
        }
    }

    public static void createExplosion(Level level, Entity source, Vec3 pos, float power) {
        level.explode(
                source,
                pos.x,
                pos.y,
                pos.z,
                power,
                Level.ExplosionInteraction.TNT
        );
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            this.entityData.set(OWNER_UUID, Optional.of(tag.getUUID("Owner")));
        }
        if (tag.hasUUID("Target")) {
            this.entityData.set(TARGET_UUID, Optional.of(tag.getUUID("Target")));
        }
        if (tag.contains("CardSymbol")) {
            this.entityData.set(CARD_SYMBOL, tag.getString("CardSymbol"));
        }
        this.setGeneration(tag.getInt("Generation"));
        this.setLanded(tag.getBoolean("Landed"));
        this.landedTicks = tag.getInt("LandedTicks");
        this.homingTicks = tag.getInt("HomingTicks");
        this.exploded = tag.getBoolean("Exploded");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.entityData.get(OWNER_UUID).ifPresent(uuid -> tag.putUUID("Owner", uuid));
        this.entityData.get(TARGET_UUID).ifPresent(uuid -> tag.putUUID("Target", uuid));
        tag.putString("CardSymbol", this.getCardSym());
        tag.putInt("Generation", this.getGeneration());
        tag.putBoolean("Landed", this.isLanded());
        tag.putInt("LandedTicks", this.landedTicks);
        tag.putInt("HomingTicks", this.homingTicks);
        tag.putBoolean("Exploded", this.exploded);
    }

    @Override
    public boolean isNoGravity() {
        return this.isClubsAce();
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