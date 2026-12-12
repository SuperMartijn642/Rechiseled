package com.supermartijn642.rechiseled.mixin;

import com.supermartijn642.rechiseled.RechiseledBlocks;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(HoneycombItem.class)
public class HoneycombItemMixin {

    @Inject(
        method = "getWaxed",
        at = @At("RETURN"),
        cancellable = true
    )
    private static void getRechiseledWaxed(BlockState state, CallbackInfoReturnable<Optional<BlockState>> ci){
        if(ci.getReturnValue().isEmpty())
            ci.setReturnValue(RechiseledBlocks.getWaxed(state.getBlock()).map(block -> block.withPropertiesOf(state)));
    }
}
