package com.sodium.casinomania.networking;

import com.sodium.casinomania.Casinomania;
import com.sodium.casinomania.networking.packets.AdjustGuidedDistancePayload;
import com.sodium.casinomania.networking.packets.CardThrowAnimationPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ModMessages {
    private static final String PROTOCOL_VERSION = "1.0";

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModMessages::registerPayloads);
    }

    private static void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToServer(
                AdjustGuidedDistancePayload.TYPE,
                AdjustGuidedDistancePayload.STREAM_CODEC,
                AdjustGuidedDistancePayload::handleOnServer
        );
        registrar.playToClient(
                CardThrowAnimationPayload.TYPE,
                CardThrowAnimationPayload.STREAM_CODEC,
                CardThrowAnimationPayload::handleOnClient
        );
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Casinomania.MODID, path);
    }
}