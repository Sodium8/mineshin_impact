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
import java.util.concurrent.ConcurrentHashMap;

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
    private static final float KING_EXPLOSION_POWER = 8.0F; // King is more powerful than Ace
    private static final float NUMBER_POWER_PER_RANK = 1F;
    private static final int FUSE_TICKS = 60;
    private static final int MAX_HOMING_TICKS = 240;
    private static final double HOMING_SPEED = 1.45D;
    private static final double HOMING_TURN_LERP = 0.55D;
    private static final float SPLIT_SPEED = 0.85F;
    private static final double SPLIT_UPWARD_BOOST = 0.25D;
    private static final int KING_CHAIN_EXPLOSIONS = 3; // Number of chain explosions for King
    private static final double KING_CHAIN_RADIUS = 3.0D; // Radius for chain explosions
    private static final int KING_AREA_DENIAL_DURATION = 200; // 10 seconds (200 ticks)
    private static final double KING_AREA_DENIAL_RADIUS = 5.0D; // Area denial radius
    private static final float KING_AREA_DENIAL_DAMAGE = 2.0F; // Damage per tick in the zone
    
    // Static tracker for area denial zones
    private static final ConcurrentHashMap<UUID, AreaDenialZone> activeAreaDenialZones = new ConcurrentHashMap<>();
    
    private static class AreaDenialZone {
        final Vec3 center;
        final Entity source;
        final ServerLevel level;
        int ticksRemaining;
        
        AreaDenialZone(Vec3 center, Entity source, ServerLevel level) {
            this.center = center;
            this.source = source;
            this.level = level;
            this.ticksRemaining = KING_AREA_DENIAL_DURATION;
        }
    }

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

    private boolean isClubsKing() {
        return "♣K".equals(this.getCardSym());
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

        if (this.isClubsKing()) {
            // King of Clubs: Royal Demolition - massive explosion with chain reactions
            createKingExplosion(serverLevel, sourceEntity, hitPos);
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
        // Use MOBS explosion interaction to ensure entities take damage
        level.explode(
                source,
                pos.x,
                pos.y,
                pos.z,
                power,
                Level.ExplosionInteraction.MOB
        );
    }

    private void createKingExplosion(ServerLevel level, Entity source, Vec3 centerPos) {
        // Main royal explosion - more powerful than Ace
        createExplosion(level, source, centerPos, KING_EXPLOSION_POWER);
        
        // Create area denial zone
        createAreaDenialZone(level, source, centerPos);
        
        // Chain reaction explosions for royal devastation
        for (int i = 0; i < KING_CHAIN_EXPLOSIONS; i++) {
            // Create chain explosions in a pattern around the main explosion
            double angle = (2.0 * Math.PI * i) / KING_CHAIN_EXPLOSIONS;
            double radius = KING_CHAIN_RADIUS * (0.8 + 0.4 * level.getRandom().nextDouble()); // Vary radius slightly
            
            double chainX = centerPos.x + Math.cos(angle) * radius;
            double chainZ = centerPos.z + Math.sin(angle) * radius;
            double chainY = centerPos.y + (level.getRandom().nextDouble() - 0.5) * 2.0; // Vary height
            
            Vec3 chainPos = new Vec3(chainX, chainY, chainZ);
            
            // Chain explosions are slightly less powerful than the main one
            float chainPower = KING_EXPLOSION_POWER * 0.7F;
            
            // Add delay between chain explosions for dramatic effect
            final int delay = i + 1;
            level.getServer().execute(() -> {
                try {
                    Thread.sleep(100 * delay); // Stagger the explosions
                    createExplosion(level, source, chainPos, chainPower);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
    }
    
    private void createAreaDenialZone(ServerLevel level, Entity source, Vec3 centerPos) {
        // Create a lingering danger zone that damages entities over time
        UUID zoneId = UUID.randomUUID();
        AreaDenialZone zone = new AreaDenialZone(centerPos, source, level);
        activeAreaDenialZones.put(zoneId, zone);
        
        // Create visual marker on the ground to show the danger zone
        createGroundMarker(level, centerPos);
        
        // The zone will be ticked by the static tick method
    }
    
    private void createGroundMarker(ServerLevel level, Vec3 centerPos) {
        // Create a visible marker on the ground to indicate the danger zone
        // Place wither roses or similar dark blocks in a pattern
        
        int radius = (int) Math.ceil(KING_AREA_DENIAL_RADIUS);
        net.minecraft.core.BlockPos center = net.minecraft.core.BlockPos.containing(centerPos);
        
        // Create a circular pattern of wither roses on the ground
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double distance = Math.sqrt(x * x + z * z);
                
                // Place wither roses at the edge of the zone
                if (Math.abs(distance - KING_AREA_DENIAL_RADIUS) < 1.0) {
                    net.minecraft.core.BlockPos pos = center.offset(x, 0, z);
                    
                    // Find ground level
                    net.minecraft.core.BlockPos groundPos = pos;
                    for (int y = 0; y < 5; y++) {
                        if (level.getBlockState(groundPos.below()).isSolid()) {
                            groundPos = groundPos.above();
                            break;
                        }
                        groundPos = groundPos.above();
                    }
                    
                    // Place wither rose if air block
                    if (level.isEmptyBlock(groundPos)) {
                        level.setBlock(groundPos, net.minecraft.world.level.block.Blocks.WITHER_ROSE.defaultBlockState(), 3);
                    }
                }
            }
        }
    }
    
    /**
     * Static method to tick all active area denial zones.
     * This should be called from a server tick event.
     */
    public static void tickAreaDenialZones() {
        activeAreaDenialZones.entrySet().removeIf(entry -> {
            AreaDenialZone zone = entry.getValue();
            zone.ticksRemaining--;
            
            // Apply damage every 10 ticks (0.5 seconds)
            if (zone.ticksRemaining % 10 == 0) {
                applyAreaDenialDamage(zone.level, zone.source, zone.center);
            }
            
            // Remove zone when duration expires
            return zone.ticksRemaining <= 0;
        });
    }
    
    private static void applyAreaDenialDamage(ServerLevel level, Entity source, Vec3 centerPos) {
        // Find all living entities within the area denial radius
        net.minecraft.world.phys.AABB aabb = new net.minecraft.world.phys.AABB(
            centerPos.x - KING_AREA_DENIAL_RADIUS,
            centerPos.y - KING_AREA_DENIAL_RADIUS,
            centerPos.z - KING_AREA_DENIAL_RADIUS,
            centerPos.x + KING_AREA_DENIAL_RADIUS,
            centerPos.y + KING_AREA_DENIAL_RADIUS,
            centerPos.z + KING_AREA_DENIAL_RADIUS
        );
        
        int entitiesAffected = 0;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, aabb)) {
            // Don't damage the owner or players in creative mode
            if (entity == source) continue;
            if (entity instanceof Player player && player.isCreative()) continue;
            
            // Check if entity is within the spherical radius
            double distance = entity.distanceTo(source);
            if (distance <= KING_AREA_DENIAL_RADIUS) {
                entitiesAffected++;
                
                // Apply damage
                entity.hurt(level.damageSources().magic(), KING_AREA_DENIAL_DAMAGE);
                
                // Apply wither effect for elegance (slow damage over time)
                if (entity instanceof LivingEntity living) {
                    living.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.WITHER,
                        100, // 5 seconds
                        0  // Level 1
                    ));
                }
                
                // Spawn wither-style particles for visual feedback
                spawnWitherParticles(level, entity.position());
            }
        }
        
        // Debug logging
        if (entitiesAffected > 0) {
            System.out.println("[King of Clubs] Area denial affecting " + entitiesAffected + " entities at " + centerPos);
        }
        
        // Spawn ambient wither particles in the area to show the danger zone
        spawnAmbientWitherParticles(level, centerPos);
    }
    
    private static void spawnWitherParticles(ServerLevel level, Vec3 pos) {
        // Spawn dark wither-style particles around affected entities
        for (int i = 0; i < 5; i++) {
            double offsetX = (level.getRandom().nextDouble() - 0.5) * 1.0;
            double offsetY = level.getRandom().nextDouble() * 2.0;
            double offsetZ = (level.getRandom().nextDouble() - 0.5) * 1.0;
            
            // Use SOUL_FIRE_FLAME for wither effect (dark, ominous particles)
            level.sendParticles(
                net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME,
                pos.x + offsetX,
                pos.y + offsetY,
                pos.z + offsetZ,
                1,
                0.0,
                0.0,
                0.0,
                0.0
            );
        }
    }
    
    private static void spawnAmbientWitherParticles(ServerLevel level, Vec3 centerPos) {
        // Create a visible danger zone with ambient wither particles
        // Spawn particles in a spherical pattern around the center
        
        int particleCount = 8; // Number of particles per tick
        for (int i = 0; i < particleCount; i++) {
            // Random position within the sphere
            double theta = level.getRandom().nextDouble() * Math.PI * 2;
            double phi = Math.acos(2.0 * level.getRandom().nextDouble() - 1.0);
            double radius = KING_AREA_DENIAL_RADIUS * (0.3 + 0.7 * level.getRandom().nextDouble());
            
            double x = centerPos.x + radius * Math.sin(phi) * Math.cos(theta);
            double y = centerPos.y + radius * Math.cos(phi);
            double z = centerPos.z + radius * Math.sin(phi) * Math.sin(theta);
            
            // Spawn wither-style particles
            level.sendParticles(
                net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME,
                x,
                y,
                z,
                1,
                0.0,
                0.0,
                0.0,
                0.0
            );
        }
        
        // Also spawn some SMOKE particles for additional atmosphere
        if (level.getRandom().nextBoolean()) {
            double offsetX = (level.getRandom().nextDouble() - 0.5) * KING_AREA_DENIAL_RADIUS * 2;
            double offsetY = level.getRandom().nextDouble() * 2.0;
            double offsetZ = (level.getRandom().nextDouble() - 0.5) * KING_AREA_DENIAL_RADIUS * 2;
            
            level.sendParticles(
                net.minecraft.core.particles.ParticleTypes.SMOKE,
                centerPos.x + offsetX,
                centerPos.y + offsetY,
                centerPos.z + offsetZ,
                1,
                0.0,
                0.0,
                0.0,
                0.0
            );
        }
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