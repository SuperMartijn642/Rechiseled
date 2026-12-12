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
        at = @At("HEAD"),
        cancellable = true
    )
    private static void getWaxed(BlockState state, CallbackInfoReturnable<Optional<BlockState>> ci){
        // Forge has no registry for waxing copper, so handle the copper blocks from this mod here
        Optional<BlockState> waxed = RechiseledBlocks.getWaxed(state);
        if(waxed.isPresent())
            ci.setReturnValue(waxed);
    }
}
