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

import java.util.Optional;
import java.util.Random;

public class RechiseledWeatheringPillarBlock extends RechiseledPillarBlock implements WeatheringCopper {

    private final WeatheringCopper.WeatherState weatherState;

    public RechiseledWeatheringPillarBlock(boolean connecting, WeatheringCopper.WeatherState weatherState, BlockProperties properties){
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
    public WeatheringCopper.WeatherState getAge(){
        return this.weatherState;
    }

    @Override
    public BlockState getToolModifiedState(BlockState state, Level level, BlockPos pos, Player player, ItemStack stack, ToolAction toolAction){
        BlockState modified = RechiseledBlocks.getToolModifiedState(state, stack, toolAction);
        return modified == null ? super.getToolModifiedState(state, level, pos, player, stack, toolAction) : modified;
    }
}
