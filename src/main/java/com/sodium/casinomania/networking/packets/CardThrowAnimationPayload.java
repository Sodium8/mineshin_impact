package com.sodium.casinomania.networking.packets;

import com.sodium.casinomania.client.PlayerCardThrowAnimation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

public record CardThrowAnimationPayload(UUID playerId) implements CustomPacketPayload {
    
    public static final Type<CardThrowAnimationPayload> TYPE = 
        new Type<>(ResourceLocation.fromNamespaceAndPath("casinomania", "card_throw_animation"));
    
    public static final StreamCodec<FriendlyByteBuf, CardThrowAnimationPayload> STREAM_CODEC = 
        StreamCodec.of(CardThrowAnimationPayload::write, CardThrowAnimationPayload::read);
    
    private static void write(FriendlyByteBuf buf, CardThrowAnimationPayload payload) {
        buf.writeUUID(payload.playerId());
    }
    
    private static CardThrowAnimationPayload read(FriendlyByteBuf buf) {
        return new CardThrowAnimationPayload(buf.readUUID());
    }
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    
    public static void handleOnClient(CardThrowAnimationPayload payload, IPayloadContext context) {
        PlayerCardThrowAnimation.triggerThrowAnimation(payload.playerId());
    }
}