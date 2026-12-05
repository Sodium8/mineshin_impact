package com.sodium.casinomania.client;

import com.sodium.casinomania.item.custom.CardItem;
import com.sodium.casinomania.networking.packets.AdjustGuidedDistancePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = "casinomania", value = Dist.CLIENT)
public class GuidedCardScrollHandler {
    private static final double DISTANCE_STEP_PER_SCROLL = 0.75D;

    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.screen != null) {
            return;
        }

        if (!player.isUsingItem()) {
            return;
        }

        ItemStack useItem = player.getUseItem();
        if (!(useItem.getItem() instanceof CardItem cardItem) || !"♠K".equals(cardItem.getCardSymbol())) {
            return;
        }

        // Отменяем стандартное поведение колесика, чтобы не менялся слот хотбара
        event.setCanceled(true);

        // Крутим колесико вверх (scrollDeltaY > 0) -> уменьшаем расстояние; вниз -> увеличиваем
        double scrollY = event.getScrollDeltaY();
        if (scrollY != 0.0D) {
            double delta = scrollY * DISTANCE_STEP_PER_SCROLL;
            PacketDistributor.sendToServer(new AdjustGuidedDistancePayload(delta));
        }
    }
    @SubscribeEvent
    public static void onMovementInputUpdate(MovementInputUpdateEvent event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || !player.isUsingItem()) {
            return;
        }

        ItemStack useItem = player.getUseItem();
        if (!(useItem.getItem() instanceof CardItem cardItem) || !"♠K".equals(cardItem.getCardSymbol())) {
            return;
        }

        // В ванильном Minecraft при использовании предмета ввод умножается на 0.2F.
        // Возвращаем исходное значение (делим на 0.2F, если игрок не крадётся).
        Input input = event.getInput();
        if (!player.isShiftKeyDown()) {
            input.forwardImpulse /= 0.2F;
            input.leftImpulse /= 0.2F;
        }
    }
}