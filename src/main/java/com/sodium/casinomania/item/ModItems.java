package com.sodium.casinomania.item;

import com.sodium.casinomania.item.custom.CardItem;
import com.sodium.casinomania.item.custom.UnmarkedCardItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

import static com.sodium.casinomania.Casinomania.MODID;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    
    // Spades
    public static final DeferredItem<Item> CARD_SA_ITEM = ITEMS.register("card_sa_item", () -> new CardItem("♠A"));
    public static final DeferredItem<Item> CARD_S2_ITEM = ITEMS.register("card_s2_item", () -> new CardItem("♠2"));
    public static final DeferredItem<Item> CARD_S3_ITEM = ITEMS.register("card_s3_item", () -> new CardItem("♠3"));
    public static final DeferredItem<Item> CARD_S4_ITEM = ITEMS.register("card_s4_item", () -> new CardItem("♠4"));
    public static final DeferredItem<Item> CARD_S5_ITEM = ITEMS.register("card_s5_item", () -> new CardItem("♠5"));
    public static final DeferredItem<Item> CARD_S6_ITEM = ITEMS.register("card_s6_item", () -> new CardItem("♠6"));
    public static final DeferredItem<Item> CARD_S7_ITEM = ITEMS.register("card_s7_item", () -> new CardItem("♠7"));
    public static final DeferredItem<Item> CARD_S8_ITEM = ITEMS.register("card_s8_item", () -> new CardItem("♠8"));
    public static final DeferredItem<Item> CARD_S9_ITEM = ITEMS.register("card_s9_item", () -> new CardItem("♠9"));
    public static final DeferredItem<Item> CARD_S10_ITEM = ITEMS.register("card_s10_item", () -> new CardItem("♠10"));
    public static final DeferredItem<Item> CARD_SJ_ITEM = ITEMS.register("card_sj_item", () -> new CardItem("♠J"));
    public static final DeferredItem<Item> CARD_SQ_ITEM = ITEMS.register("card_sq_item", () -> new CardItem("♠Q"));
    public static final DeferredItem<Item> CARD_SK_ITEM = ITEMS.register("card_sk_item", () -> new CardItem("♠K"));
    
    // Hearts
    public static final DeferredItem<Item> CARD_HA_ITEM = ITEMS.register("card_ha_item", () -> new CardItem("♥A"));
    public static final DeferredItem<Item> CARD_H2_ITEM = ITEMS.register("card_h2_item", () -> new CardItem("♥2"));
    public static final DeferredItem<Item> CARD_H3_ITEM = ITEMS.register("card_h3_item", () -> new CardItem("♥3"));
    public static final DeferredItem<Item> CARD_H4_ITEM = ITEMS.register("card_h4_item", () -> new CardItem("♥4"));
    public static final DeferredItem<Item> CARD_H5_ITEM = ITEMS.register("card_h5_item", () -> new CardItem("♥5"));
    public static final DeferredItem<Item> CARD_H6_ITEM = ITEMS.register("card_h6_item", () -> new CardItem("♥6"));
    public static final DeferredItem<Item> CARD_H7_ITEM = ITEMS.register("card_h7_item", () -> new CardItem("♥7"));
    public static final DeferredItem<Item> CARD_H8_ITEM = ITEMS.register("card_h8_item", () -> new CardItem("♥8"));
    public static final DeferredItem<Item> CARD_H9_ITEM = ITEMS.register("card_h9_item", () -> new CardItem("♥9"));
    public static final DeferredItem<Item> CARD_H10_ITEM = ITEMS.register("card_h10_item", () -> new CardItem("♥10"));
    public static final DeferredItem<Item> CARD_HJ_ITEM = ITEMS.register("card_hj_item", () -> new CardItem("♥J"));
    public static final DeferredItem<Item> CARD_HQ_ITEM = ITEMS.register("card_hq_item", () -> new CardItem("♥Q"));
    public static final DeferredItem<Item> CARD_HK_ITEM = ITEMS.register("card_hk_item", () -> new CardItem("♥K"));
    
    // Diamonds
    public static final DeferredItem<Item> CARD_DA_ITEM = ITEMS.register("card_da_item", () -> new CardItem("♦A"));
    public static final DeferredItem<Item> CARD_D2_ITEM = ITEMS.register("card_d2_item", () -> new CardItem("♦2"));
    public static final DeferredItem<Item> CARD_D3_ITEM = ITEMS.register("card_d3_item", () -> new CardItem("♦3"));
    public static final DeferredItem<Item> CARD_D4_ITEM = ITEMS.register("card_d4_item", () -> new CardItem("♦4"));
    public static final DeferredItem<Item> CARD_D5_ITEM = ITEMS.register("card_d5_item", () -> new CardItem("♦5"));
    public static final DeferredItem<Item> CARD_D6_ITEM = ITEMS.register("card_d6_item", () -> new CardItem("♦6"));
    public static final DeferredItem<Item> CARD_D7_ITEM = ITEMS.register("card_d7_item", () -> new CardItem("♦7"));
    public static final DeferredItem<Item> CARD_D8_ITEM = ITEMS.register("card_d8_item", () -> new CardItem("♦8"));
    public static final DeferredItem<Item> CARD_D9_ITEM = ITEMS.register("card_d9_item", () -> new CardItem("♦9"));
    public static final DeferredItem<Item> CARD_D10_ITEM = ITEMS.register("card_d10_item", () -> new CardItem("♦10"));
    public static final DeferredItem<Item> CARD_DJ_ITEM = ITEMS.register("card_dj_item", () -> new CardItem("♦J"));
    public static final DeferredItem<Item> CARD_DQ_ITEM = ITEMS.register("card_dq_item", () -> new CardItem("♦Q"));
    public static final DeferredItem<Item> CARD_DK_ITEM = ITEMS.register("card_dk_item", () -> new CardItem("♦K"));
    
    // Clubs
    public static final DeferredItem<Item> CARD_CA_ITEM = ITEMS.register("card_ca_item", () -> new CardItem("♣A"));
    public static final DeferredItem<Item> CARD_C2_ITEM = ITEMS.register("card_c2_item", () -> new CardItem("♣2"));
    public static final DeferredItem<Item> CARD_C3_ITEM = ITEMS.register("card_c3_item", () -> new CardItem("♣3"));
    public static final DeferredItem<Item> CARD_C4_ITEM = ITEMS.register("card_c4_item", () -> new CardItem("♣4"));
    public static final DeferredItem<Item> CARD_C5_ITEM = ITEMS.register("card_c5_item", () -> new CardItem("♣5"));
    public static final DeferredItem<Item> CARD_C6_ITEM = ITEMS.register("card_c6_item", () -> new CardItem("♣6"));
    public static final DeferredItem<Item> CARD_C7_ITEM = ITEMS.register("card_c7_item", () -> new CardItem("♣7"));
    public static final DeferredItem<Item> CARD_C8_ITEM = ITEMS.register("card_c8_item", () -> new CardItem("♣8"));
    public static final DeferredItem<Item> CARD_C9_ITEM = ITEMS.register("card_c9_item", () -> new CardItem("♣9"));
    public static final DeferredItem<Item> CARD_C10_ITEM = ITEMS.register("card_c10_item", () -> new CardItem("♣10"));
    public static final DeferredItem<Item> CARD_CJ_ITEM = ITEMS.register("card_cj_item", () -> new CardItem("♣J"));
    public static final DeferredItem<Item> CARD_CQ_ITEM = ITEMS.register("card_cq_item", () -> new CardItem("♣Q"));
    public static final DeferredItem<Item> CARD_CK_ITEM = ITEMS.register("card_ck_item", () -> new CardItem("♣K"));

    // Unmarked Card
    public static final DeferredItem<Item> CARD_UNMARKED_ITEM = ITEMS.register("card_unmarked_item", () -> new UnmarkedCardItem(new Item.Properties()));
    
    // Create list of all cards for random selection
    public static final ArrayList<DeferredItem<Item>> cards = new ArrayList<>(Arrays.asList(
        // Spades
        CARD_SA_ITEM, CARD_S2_ITEM, CARD_S3_ITEM, CARD_S4_ITEM, CARD_S5_ITEM, CARD_S6_ITEM, CARD_S7_ITEM, CARD_S8_ITEM, CARD_S9_ITEM, CARD_S10_ITEM, CARD_SJ_ITEM, CARD_SQ_ITEM, CARD_SK_ITEM,
        // Hearts
        CARD_HA_ITEM, CARD_H2_ITEM, CARD_H3_ITEM, CARD_H4_ITEM, CARD_H5_ITEM, CARD_H6_ITEM, CARD_H7_ITEM, CARD_H8_ITEM, CARD_H9_ITEM, CARD_H10_ITEM, CARD_HJ_ITEM, CARD_HQ_ITEM, CARD_HK_ITEM,
        // Diamonds
        CARD_DA_ITEM, CARD_D2_ITEM, CARD_D3_ITEM, CARD_D4_ITEM, CARD_D5_ITEM, CARD_D6_ITEM, CARD_D7_ITEM, CARD_D8_ITEM, CARD_D9_ITEM, CARD_D10_ITEM, CARD_DJ_ITEM, CARD_DQ_ITEM, CARD_DK_ITEM,
        // Clubs
        CARD_CA_ITEM, CARD_C2_ITEM, CARD_C3_ITEM, CARD_C4_ITEM, CARD_C5_ITEM, CARD_C6_ITEM, CARD_C7_ITEM, CARD_C8_ITEM, CARD_C9_ITEM, CARD_C10_ITEM, CARD_CJ_ITEM, CARD_CQ_ITEM, CARD_CK_ITEM
    ));
    
    public static Item getRandomCard(){
        if (cards.isEmpty()) {
            return null;
        }
        Random random = new Random();
        int index = random.nextInt(cards.size());
        return cards.get(index).get();
    }
}