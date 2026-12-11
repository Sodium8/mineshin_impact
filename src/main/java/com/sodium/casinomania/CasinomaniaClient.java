package com.sodium.casinomania;

import com.sodium.casinomania.client.particle.ModParticles;
import com.sodium.casinomania.client.renderer.ClubsBombRenderer;
import com.sodium.casinomania.client.renderer.SpadesBoomerangRenderer;
import com.sodium.casinomania.entity.ModProjectiles;
import com.sodium.casinomania.entity.models.flying_card;
import com.sodium.casinomania.entity.models.rotating_card;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = Casinomania.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = Casinomania.MODID, value = Dist.CLIENT)
public class CasinomaniaClient {
    public CasinomaniaClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(flying_card.LAYER_LOCATION, flying_card::createBodyLayer);
        event.registerLayerDefinition(rotating_card.LAYER_LOCATION, rotating_card::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModProjectiles.SPADES_BOOMERANG.get(), SpadesBoomerangRenderer::new);
        event.registerEntityRenderer(ModProjectiles.CLUBS_BOMB.get(), ClubsBombRenderer::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
    }
}
