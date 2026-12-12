package com.supermartijn642.rechiseled.mixin;

import com.supermartijn642.rechiseled.RechiseledBlocks;
import net.minecraft.world.entity.LightningBolt;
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
        // Also reset Rechiseled copper blocks
        return RechiseledBlocks.getFirstState(state);
    }

    @Redirect(
        method = "randomStepCleaningCopper",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/WeatheringCopper;getPrevious(Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;"
        )
    )
    private static Optional<BlockState> getPrevious(BlockState state){
        // Also clean Rechiseled copper blocks
        return RechiseledBlocks.getPreviousState(state);
    }
}
