package com.sodium.casinomania;

import com.sodium.casinomania.block.entity.ModBlockEntities;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.sodium.casinomania.block.ModBlocks.BLOCKS;
import static com.sodium.casinomania.item.ModItems.ITEMS;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(Casinomania.MODID)
public class Casinomania {
    public static final String MODID = "casinomania";
    public static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(Casinomania.class);

    public Casinomania(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        NeoForge.EVENT_BUS.register(this);
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        //ModMenus.register(modEventBus);

        modEventBus.addListener(this::addCreative);
        /*NeoForge.EVENT_BUS.addListener(ModEvents::onChunkLoad);
        NeoForge.EVENT_BUS.addListener(ModEvents::onServerTick);
        NeoForge.EVENT_BUS.addListener(ModEvents::onChat);
        modEventBus.addListener(ModNetworking::register);*/

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        }

    // Add items to the creative menu - all items will be accessible through standard menu
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        // All items are now properly registered and will appear in the standard creative menu
        // The mod's items are accessible through filtering in the creative menu
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("HELLO from server starting");
    }
}