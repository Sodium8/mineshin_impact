package com.sodium.casinomania.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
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
}
