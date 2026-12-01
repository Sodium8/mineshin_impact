package com.sodium.casinomania.datagen;

import com.sodium.casinomania.Casinomania;
import com.sodium.casinomania.block.ModBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

import static com.sodium.casinomania.Casinomania.MODID;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, MODID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        simpleBlockWithItem(ModBlocks.POKER_TABLE_BLOCK.get(), models().getExistingFile(
                ResourceLocation.fromNamespaceAndPath(MODID, "block/poker_table_block")
        ));
        //blockWithItem(ModBlocks.POKER_TABLE_BLOCK);
    }
    private void blockWithItem(DeferredBlock<?> deferredBlock) {
        simpleBlockWithItem(deferredBlock.get(), cubeAll(deferredBlock.get()));
    }
}