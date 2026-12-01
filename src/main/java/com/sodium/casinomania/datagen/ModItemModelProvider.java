package com.sodium.casinomania.datagen;


import com.sodium.casinomania.Casinomania;
import com.sodium.casinomania.item.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredItem;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Casinomania.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // Register all poker cards
        for (DeferredItem<Item> i : ModItems.cards){
            basicItem(i.get());
        }
        
        // Register the unmarked card
        basicItem(ModItems.CARD_UNMARKED_ITEM.get());
    }
}