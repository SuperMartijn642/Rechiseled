package com.supermartijn642.rechiseled.blocks;

import com.supermartijn642.core.block.BlockProperties;
import com.supermartijn642.rechiseled.RechiseledBlocks;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
import org.jetbrains.annotations.Nullable;

public class RechiseledWaxedPillarBlock extends RechiseledPillarBlock {

    public RechiseledWaxedPillarBlock(boolean connecting, BlockProperties properties){
        super(connecting, properties);
    }

    @Nullable
    @Override
    public BlockState getToolModifiedState(BlockState state, UseOnContext context, ToolAction toolAction, boolean simulate){
        if(toolAction == ToolActions.AXE_WAX_OFF && context.getItemInHand().canPerformAction(toolAction))
            return RechiseledBlocks.getUnwaxed(state.getBlock()).map(block -> block.withPropertiesOf(state)).orElse(null);
        return super.getToolModifiedState(state, context, toolAction, simulate);
    }
}
