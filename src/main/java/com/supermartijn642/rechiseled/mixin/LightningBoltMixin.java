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
        method = "clearCopperOnLightningStrike(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/WeatheringCopper;getFirst(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;"
        )
    )
    private static BlockState getFirstRechiseledCopper(BlockState state){
        Block first = state.getBlock();
        for(Optional<Block> previous = RechiseledBlocks.getPreviousOxidation(first); previous.isPresent(); previous = RechiseledBlocks.getPreviousOxidation(first))
            first = previous.get();
        return first == state.getBlock() ? WeatheringCopper.getFirst(state) : first.withPropertiesOf(state);
    }

    @Redirect(
        method = "randomStepCleaningCopper(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Ljava/util/Optional;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/WeatheringCopper;getPrevious(Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;"
        )
    )
    private static Optional<BlockState> getPreviousRechiseledCopper(BlockState state){
        return RechiseledBlocks.getPreviousOxidation(state.getBlock()).map(block -> block.withPropertiesOf(state)).or(() -> WeatheringCopper.getPrevious(state));
    }
}
