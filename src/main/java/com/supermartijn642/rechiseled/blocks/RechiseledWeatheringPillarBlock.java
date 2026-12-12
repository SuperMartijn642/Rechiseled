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
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random){
        this.onRandomTick(state, level, pos, random);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state){
        return RechiseledBlocks.getNextOxidation(state.getBlock()).isPresent();
    }

    @Override
    public WeatheringCopper.WeatherState getAge(){
        return this.weatherState;
    }

    @Override
    public Optional<BlockState> getNext(BlockState state){
        return RechiseledBlocks.getNextOxidation(state.getBlock()).map(block -> block.withPropertiesOf(state));
    }

    @Nullable
    @Override
    public BlockState getToolModifiedState(BlockState state, UseOnContext context, ToolAction toolAction, boolean simulate){
        if(toolAction == ToolActions.AXE_SCRAPE && context.getItemInHand().canPerformAction(toolAction))
            return RechiseledBlocks.getPreviousState(state).orElse(null);
        return super.getToolModifiedState(state, context, toolAction, simulate);
    }
}
