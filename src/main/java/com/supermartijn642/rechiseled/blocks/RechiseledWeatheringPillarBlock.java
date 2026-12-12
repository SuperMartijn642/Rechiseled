package com.supermartijn642.rechiseled.blocks;

import com.supermartijn642.core.block.BlockProperties;
import com.supermartijn642.rechiseled.RechiseledBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;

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
        // Must not look up other blocks, this is called whilst blocks are still being registered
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
}
