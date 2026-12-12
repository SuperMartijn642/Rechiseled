package com.supermartijn642.rechiseled.mixin;

import com.supermartijn642.rechiseled.RechiseledBlocks;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

@Mixin(LightningBolt.class)
public class LightningBoltMixin {

    @Redirect(
        method = "clearCopperOnLightningStrike",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/WeatheringCopper;getFirst(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;"
        )
    )
    private static BlockState getFirst(BlockState state){
        Block first = RechiseledBlocks.getFirstOxidation(state.getBlock());
        return first == state.getBlock() ? WeatheringCopper.getFirst(state) : first.withPropertiesOf(state);
    }

    @Redirect(
        method = "randomStepCleaningCopper",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/WeatheringCopper;getPrevious(Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;"
        )
    )
    private static Optional<BlockState> getPrevious(BlockState state){
        Optional<BlockState> previous = RechiseledBlocks.getPreviousOxidation(state.getBlock()).map(block -> block.withPropertiesOf(state));
        return previous.isPresent() ? previous : WeatheringCopper.getPrevious(state);
    }
}
