package com.sodium.casinomania.entity;

import com.sodium.casinomania.Casinomania;
import com.sodium.casinomania.entity.projectile.ClubsBombProjectile;
import com.sodium.casinomania.entity.projectile.SpadesBoomerang;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModProjectiles {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, Casinomania.MODID);

    public static final Supplier<EntityType<SpadesBoomerang>> SPADES_BOOMERANG = ENTITIES.register(
            "spades_boomerang",
            () -> EntityType.Builder.<SpadesBoomerang>of(SpadesBoomerang::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("spades_boomerang")
    );
    public static final Supplier<EntityType<ClubsBombProjectile>> CLUBS_BOMB = ENTITIES.register(
            "clubs_bomb",
            () -> EntityType.Builder.<ClubsBombProjectile>of(ClubsBombProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("clubs_bomb")
    );
}