package com.supermartijn642.rechiseled.blocks;

import com.supermartijn642.core.block.BlockProperties;
import com.supermartijn642.rechiseled.RechiseledBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class RechiseledWeatheringPillarBlock extends RechiseledPillarBlock implements WeatheringCopper {

    private final WeatheringCopper.WeatherState weatherState;

    public RechiseledWeatheringPillarBlock(WeatheringCopper.WeatherState weatherState, boolean connecting, BlockProperties properties){
        super(connecting, properties);
        this.weatherState = weatherState;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random){
        this.changeOverTime(state, level, pos, random);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state){
        // Don't look up the next block here, the registry may not be complete yet when block states are initialized
        return this.weatherState != WeatheringCopper.WeatherState.OXIDIZED;
    }

    @Override
    public Optional<BlockState> getNext(BlockState state){
        return RechiseledBlocks.getNextOxidation(state.getBlock()).map(block -> block.withPropertiesOf(state));
    }

    @Override
    public WeatheringCopper.WeatherState getAge(){
        return this.weatherState;
    }

    @Nullable
    @Override
    public BlockState getToolModifiedState(BlockState state, UseOnContext context, ToolAction toolAction, boolean simulate){
        if(toolAction == ToolActions.AXE_SCRAPE && context.getItemInHand().canPerformAction(toolAction))
            return RechiseledBlocks.getPreviousOxidation(state.getBlock()).map(block -> block.withPropertiesOf(state)).orElse(null);
        return super.getToolModifiedState(state, context, toolAction, simulate);
    }
}
