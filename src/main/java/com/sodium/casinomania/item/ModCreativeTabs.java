package com.sodium.casinomania.item;
import com.sodium.casinomania.Casinomania;
import com.sodium.casinomania.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Casinomania.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CASINO_TAB =
            CREATIVE_MODE_TABS.register("casino_tab", () -> CreativeModeTab.builder()

                    .title(Component.translatable("creativetab." + Casinomania.MODID + ".casino_tab"))
                    .icon(() -> new ItemStack(ModBlocks.POKER_TABLE_BLOCK_ITEM.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModBlocks.POKER_TABLE_BLOCK_ITEM.get());
                        output.accept(ModItems.CARD_SA_ITEM.get());
                        output.accept(ModItems.CARD_S2_ITEM.get());
                        output.accept(ModItems.CARD_S3_ITEM.get());
                        output.accept(ModItems.CARD_S4_ITEM.get());
                        output.accept(ModItems.CARD_S5_ITEM.get());
                        output.accept(ModItems.CARD_S6_ITEM.get());
                        output.accept(ModItems.CARD_S7_ITEM.get());
                        output.accept(ModItems.CARD_S8_ITEM.get());
                        output.accept(ModItems.CARD_S9_ITEM.get());
                        output.accept(ModItems.CARD_S10_ITEM.get());
                        output.accept(ModItems.CARD_SJ_ITEM.get());
                        output.accept(ModItems.CARD_SQ_ITEM.get());
                        output.accept(ModItems.CARD_SK_ITEM.get());

                        // Hearts
                        output.accept(ModItems.CARD_HA_ITEM.get());
                        output.accept(ModItems.CARD_H2_ITEM.get());
                        output.accept(ModItems.CARD_H3_ITEM.get());
                        output.accept(ModItems.CARD_H4_ITEM.get());
                        output.accept(ModItems.CARD_H5_ITEM.get());
                        output.accept(ModItems.CARD_H6_ITEM.get());
                        output.accept(ModItems.CARD_H7_ITEM.get());
                        output.accept(ModItems.CARD_H8_ITEM.get());
                        output.accept(ModItems.CARD_H9_ITEM.get());
                        output.accept(ModItems.CARD_H10_ITEM.get());
                        output.accept(ModItems.CARD_HJ_ITEM.get());
                        output.accept(ModItems.CARD_HQ_ITEM.get());
                        output.accept(ModItems.CARD_HK_ITEM.get());

                        // Diamonds
                        output.accept(ModItems.CARD_DA_ITEM.get());
                        output.accept(ModItems.CARD_D2_ITEM.get());
                        output.accept(ModItems.CARD_D3_ITEM.get());
                        output.accept(ModItems.CARD_D4_ITEM.get());
                        output.accept(ModItems.CARD_D5_ITEM.get());
                        output.accept(ModItems.CARD_D6_ITEM.get());
                        output.accept(ModItems.CARD_D7_ITEM.get());
                        output.accept(ModItems.CARD_D8_ITEM.get());
                        output.accept(ModItems.CARD_D9_ITEM.get());
                        output.accept(ModItems.CARD_D10_ITEM.get());
                        output.accept(ModItems.CARD_DJ_ITEM.get());
                        output.accept(ModItems.CARD_DQ_ITEM.get());
                        output.accept(ModItems.CARD_DK_ITEM.get());

                        // Clubs
                        output.accept(ModItems.CARD_CA_ITEM.get());
                        output.accept(ModItems.CARD_C2_ITEM.get());
                        output.accept(ModItems.CARD_C3_ITEM.get());
                        output.accept(ModItems.CARD_C4_ITEM.get());
                        output.accept(ModItems.CARD_C5_ITEM.get());
                        output.accept(ModItems.CARD_C6_ITEM.get());
                        output.accept(ModItems.CARD_C7_ITEM.get());
                        output.accept(ModItems.CARD_C8_ITEM.get());
                        output.accept(ModItems.CARD_C9_ITEM.get());
                        output.accept(ModItems.CARD_C10_ITEM.get());
                        output.accept(ModItems.CARD_CJ_ITEM.get());
                        output.accept(ModItems.CARD_CQ_ITEM.get());
                        output.accept(ModItems.CARD_CK_ITEM.get());

                        // Unmarked Card
                        output.accept(ModItems.CARD_UNMARKED_ITEM.get());
                    })
                    .build()
            );
}