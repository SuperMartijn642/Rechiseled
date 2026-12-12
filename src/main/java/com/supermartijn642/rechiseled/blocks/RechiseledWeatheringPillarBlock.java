package com.supermartijn642.rechiseled.blocks;

import com.supermartijn642.core.block.BlockProperties;
import com.supermartijn642.rechiseled.RechiseledBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.Random;

public class RechiseledWeatheringPillarBlock extends RechiseledPillarBlock implements WeatheringCopper {

    private final WeatherState weatherState;

    public RechiseledWeatheringPillarBlock(WeatherState weatherState, boolean connecting, BlockProperties properties){
        super(connecting, properties);
        this.weatherState = weatherState;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, Random random){
        this.onRandomTick(state, level, pos, random);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state){
        return RechiseledBlocks.getNextOxidation(state.getBlock()).isPresent();
    }

    @Override
    public Optional<BlockState> getNext(BlockState state){
        return RechiseledBlocks.getNextOxidation(state.getBlock()).map(block -> block.withPropertiesOf(state));
    }

    @Override
    public WeatherState getAge(){
        return this.weatherState;
    }

    @Nullable
    @Override
    public BlockState getToolModifiedState(BlockState state, Level level, BlockPos pos, Player player, ItemStack stack, ToolAction toolAction){
        if(toolAction == ToolActions.AXE_SCRAPE && stack.canPerformAction(toolAction))
            return RechiseledBlocks.getPreviousOxidation(state.getBlock()).map(block -> block.withPropertiesOf(state)).orElse(null);
        return super.getToolModifiedState(state, level, pos, player, stack, toolAction);
    }
}
