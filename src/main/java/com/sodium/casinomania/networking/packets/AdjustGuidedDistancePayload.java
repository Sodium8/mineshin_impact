package com.sodium.casinomania.networking.packets;

import com.sodium.casinomania.entity.projectile.SpadesBoomerang;
import com.sodium.casinomania.item.custom.CardItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

public record AdjustGuidedDistancePayload(double delta) implements CustomPacketPayload {
    public static final Type<AdjustGuidedDistancePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("casinomania", "adjust_guided_distance"));

    public static final StreamCodec<FriendlyByteBuf, AdjustGuidedDistancePayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> buf.writeDouble(payload.delta),
                    buf -> new AdjustGuidedDistancePayload(buf.readDouble())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(AdjustGuidedDistancePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!player.isUsingItem()) {
                return;
            }
            ItemStack activeStack = player.getUseItem();
            if (!(activeStack.getItem() instanceof CardItem cardItem) || !"♠K".equals(cardItem.getCardSymbol())) {
                return;
            }

            UUID uuid = CardItem.getGuidedBoomerangUuid(activeStack);
            if (uuid == null) {
                return;
            }

            Entity entity = player.serverLevel().getEntity(uuid);
            if (entity instanceof SpadesBoomerang boomerang && boomerang.isAlive() && boomerang.isGuided()) {
                boomerang.adjustGuidedDistance(payload.delta);
            }
        });
    }
}