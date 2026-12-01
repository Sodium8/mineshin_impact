package com.sodium.casinomania.block;

import com.sodium.casinomania.block.custom.PokerTable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.sodium.casinomania.Casinomania.MODID;
import static com.sodium.casinomania.item.ModItems.ITEMS;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredBlock<Block> POKER_TABLE_BLOCK = BLOCKS.register("poker_table_block",
            ()->new PokerTable(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).noOcclusion()));
    public static final DeferredItem<BlockItem> POKER_TABLE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "poker_table_block",
            POKER_TABLE_BLOCK
    );
}
