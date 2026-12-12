package com.supermartijn642.rechiseled.blocks;

import com.supermartijn642.core.block.BlockProperties;
import com.supermartijn642.rechiseled.RechiseledBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;

import javax.annotation.Nullable;

public class RechiseledWaxedPillarBlock extends RechiseledPillarBlock {

    public RechiseledWaxedPillarBlock(boolean connecting, BlockProperties properties){
        super(connecting, properties);
    }

    @Nullable
    @Override
    public BlockState getToolModifiedState(BlockState state, Level level, BlockPos pos, Player player, ItemStack stack, ToolAction toolAction){
        if(toolAction == ToolActions.AXE_WAX_OFF && stack.canPerformAction(toolAction))
            return RechiseledBlocks.getUnwaxed(state).orElse(null);
        return super.getToolModifiedState(state, level, pos, player, stack, toolAction);
    }
}
