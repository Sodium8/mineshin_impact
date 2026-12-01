package com.sodium.casinomania.block.custom;

import com.sodium.casinomania.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PokerTable extends Block {
    private static final VoxelShape TOP = Block.box(1, 9, 1, 15, 11, 15);
    private static final VoxelShape LEG = Block.box(7, 1, 7, 9, 9, 9);
    private static final VoxelShape BOTTOM = Block.box(2, 0, 14, 2, 1, 14);
    private static final VoxelShape SHAPE = Shapes.or(TOP, LEG, BOTTOM);

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
    
    public PokerTable(Properties properties) {
        super(properties);
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide()) {
            // Check if the held item is an unmarked card
            if (stack.getItem() == ModItems.CARD_UNMARKED_ITEM.get()) {
                // Convert unmarked card to a random poker card
                Item randomCard = ModItems.getRandomCard();
                
                // Replace the unmarked card with the random card
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
                
                // Give the player the new random card
                player.addItem(new ItemStack(randomCard));
                
                return ItemInteractionResult.SUCCESS;
            }
        }
        
        return ItemInteractionResult.FAIL;
    }
}