package com.supermartijn642.rechiseled.mixin;

import com.supermartijn642.rechiseled.RechiseledBlocks;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolAction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AxeItem.class)
public class AxeItemMixin {

    @Redirect(
        method = "useOn",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getToolModifiedState(Lnet/minecraft/world/item/context/UseOnContext;Lnet/minecraftforge/common/ToolAction;Z)Lnet/minecraft/world/level/block/state/BlockState;",
            ordinal = 1
        )
    )
    private BlockState scrapeState(BlockState state, UseOnContext context, ToolAction action, boolean simulate){
        // Scrape oxidized Rechiseled copper blocks
        BlockState result = state.getToolModifiedState(context, action, simulate);
        if(result == null)
            return RechiseledBlocks.getPreviousOxidation(state.getBlock()).map(block -> block.withPropertiesOf(state)).orElse(null);
        return result;
    }

    @Redirect(
        method = "useOn",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getToolModifiedState(Lnet/minecraft/world/item/context/UseOnContext;Lnet/minecraftforge/common/ToolAction;Z)Lnet/minecraft/world/level/block/state/BlockState;",
            ordinal = 2
        )
    )
    private BlockState waxOffState(BlockState state, UseOnContext context, ToolAction action, boolean simulate){
        // Remove the wax from waxed Rechiseled copper blocks
        BlockState result = state.getToolModifiedState(context, action, simulate);
        if(result == null)
            return RechiseledBlocks.getUnwaxed(state).orElse(null);
        return result;
    }
}
