package com.sodium.casinomania.item;

import com.sodium.casinomania.item.custom.CardItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

import static com.sodium.casinomania.Casinomania.MODID;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredItem<Item> CARD_SA_ITEM = ITEMS.register("card_sa_item",
            ()->new CardItem(new Item.Properties(), "sa"));
    public static final DeferredItem<Item> CARD_S2_ITEM = ITEMS.register("card_s2_item",
            ()->new CardItem(new Item.Properties(), "s2"));
    public static ArrayList<DeferredItem<Item>> cards = new ArrayList<>(Arrays.asList(CARD_SA_ITEM, CARD_S2_ITEM));
    public static DeferredItem<Item> getRandomCard(){
        return cards.get(new Random().nextInt(0, cards.size()));
    }


}
