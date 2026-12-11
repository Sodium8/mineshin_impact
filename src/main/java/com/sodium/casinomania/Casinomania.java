package com.sodium.casinomania;

import com.sodium.casinomania.block.ModBlocks;
import com.sodium.casinomania.block.entity.ModBlockEntities;
import com.sodium.casinomania.client.particle.ModParticles;
import com.sodium.casinomania.entity.ModProjectiles;
import com.sodium.casinomania.entity.projectile.ClubsBombProjectile;
import com.sodium.casinomania.item.ModCreativeTabs;
import com.sodium.casinomania.item.ModItems;
import com.sodium.casinomania.networking.ModMessages;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(Casinomania.MODID)
public class Casinomania {
    public static final String MODID = "casinomania";

    public Casinomania(IEventBus modEventBus) {
        modEventBus.addListener(this::commonSetup);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModProjectiles.ENTITIES.register(modEventBus);
        ModMessages.register(modEventBus);
        ModParticles.PARTICLE_TYPES.register(modEventBus);
        
        // Register server tick event for area denial zones
        NeoForge.EVENT_BUS.addListener(this::onServerTick);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {

    }
    
    private void onServerTick(ServerTickEvent.Post event) {
        // Tick all active area denial zones
        ClubsBombProjectile.tickAreaDenialZones();
    }
}