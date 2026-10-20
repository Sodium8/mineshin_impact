package com.sodium.casinomania.item.custom;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Objects;

public class CardItem extends Item {
    private final String card;
    public CardItem(Properties properties, String crd) {
        super(properties);
        card = crd;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        System.out.println("card is"+card);
        return super.use(level, player, usedHand);
    }

}
