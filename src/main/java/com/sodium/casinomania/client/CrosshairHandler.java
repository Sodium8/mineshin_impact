package com.sodium.casinomania.client;

import com.sodium.casinomania.Casinomania;
import com.sodium.casinomania.item.custom.CardItem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = Casinomania.MODID, value = Dist.CLIENT)
public class CrosshairHandler {

    @SubscribeEvent
    public static void onRenderGuiLayerPre(RenderGuiLayerEvent.Pre event) {
        if (!event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) {
            return;
        }

        if (isSpadesCard(player.getMainHandItem()) || isSpadesCard(player.getOffhandItem())) {
            event.setCanceled(true);
        }
    }

    private static boolean isSpadesCard(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof CardItem cardItem)) {
            return false;
        }
        String symbol = cardItem.getCardSymbol();
        return symbol != null && symbol.startsWith("♠");
    }
}