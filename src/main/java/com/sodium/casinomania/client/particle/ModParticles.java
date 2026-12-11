package com.sodium.casinomania.client.particle;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;

@EventBusSubscriber(modid = "casinomania", value = Dist.CLIENT)
public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, "casinomania");

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ELEGANT_SPARK =
            PARTICLE_TYPES.register("elegant_spark", () -> new SimpleParticleType(false));

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ELEGANT_SPARK.get(), ElegantSparkParticle.Provider::new);
    }

    public static ParticleOptions getElegantSpark() {
        return ELEGANT_SPARK.get();
    }
}