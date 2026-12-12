package com.supermartijn642.rechiseled.mixin;

import com.supermartijn642.rechiseled.RechiseledBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(AxeItem.class)
public class AxeItemMixin {

    @Inject(
        method = "evaluateNewBlockState",
        at = @At("HEAD"),
        cancellable = true
    )
    private void evaluateNewBlockState(Level level, BlockPos pos, @Nullable Player player, BlockState state, CallbackInfoReturnable<Optional<BlockState>> ci){
        // Scrape oxidized Rechiseled copper blocks
        Optional<Block> previous = RechiseledBlocks.getPreviousOxidation(state.getBlock());
        if(previous.isPresent()){
            level.playSound(player, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.levelEvent(player, 3005, pos, 0);
            ci.setReturnValue(Optional.of(previous.get().withPropertiesOf(state)));
            return;
        }

        // Remove the wax from waxed Rechiseled copper blocks
        Optional<BlockState> unwaxed = RechiseledBlocks.getUnwaxed(state);
        if(unwaxed.isPresent()){
            level.playSound(player, pos, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.levelEvent(player, 3004, pos, 0);
            ci.setReturnValue(unwaxed);
        }
    }
}
