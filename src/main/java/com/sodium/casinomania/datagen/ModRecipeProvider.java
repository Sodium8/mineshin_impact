package com.sodium.casinomania.datagen;


import com.sodium.casinomania.Casinomania;
import com.sodium.casinomania.block.ModBlocks;
import com.sodium.casinomania.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {
        // Shapeless recipe for Unmarked Card: paper + red dye + black dye
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CARD_UNMARKED_ITEM.get())
                .requires(Items.PAPER)
                .requires(Items.RED_DYE)
                .requires(Items.BLACK_DYE)
                .unlockedBy("has_paper", has(Items.PAPER))
                .save(recipeOutput);
    }
}