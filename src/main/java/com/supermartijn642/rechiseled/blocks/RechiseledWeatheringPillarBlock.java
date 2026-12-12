package com.supermartijn642.rechiseled.blocks;

import com.supermartijn642.core.block.BlockProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class RechiseledWeatheringPillarBlock extends RechiseledPillarBlock implements WeatheringCopper {

    private final WeatheringCopper.WeatherState weatherState;

    public RechiseledWeatheringPillarBlock(WeatheringCopper.WeatherState weatherState, boolean connecting, BlockProperties properties){
        super(connecting, properties);
        this.weatherState = weatherState;
    }

    public RechiseledWeatheringPillarBlock(WeatheringCopper.WeatherState weatherState, boolean connecting, BlockBehaviour.Properties properties){
        super(connecting, properties);
        this.weatherState = weatherState;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random){
        this.changeOverTime(state, level, pos, random);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state){
        return WeatheringCopper.getNext(state.getBlock()).isPresent();
    }

    @Override
    public WeatheringCopper.WeatherState getAge(){
        return this.weatherState;
    }
}
