package com.supermartijn642.rechiseled.mixin;

import com.supermartijn642.rechiseled.RechiseledBlocks;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.CopyPropertiesProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedStateProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(BlockTransformer.class)
public class BlockTransformerMixin {

    @Inject(
        method = "transformBlock(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;",
        at = @At("HEAD"),
        cancellable = true
    )
    private void transformRechiseledCopper(UseOnContext context, CallbackInfoReturnable<InteractionResult> ci){
        // Only the axe transformer scrapes and removes wax
        Holder<BlockTransformer> holder = context.getItemInHand().get(DataComponents.BLOCK_TRANSFORMER);
        if(holder == null || !holder.is(BlockTransformers.AXE) || holder.value() != (BlockTransformer)(Object)this)
            return;

        Block block = context.getLevel().getBlockState(context.getClickedPos()).getBlock();
        Block scraped = RechiseledBlocks.getPreviousOxidation(block).orElse(null);
        Block unwaxed = RechiseledBlocks.getUnwaxed(block).orElse(null);
        if(scraped == null && unwaxed == null)
            return;

        Block target = scraped == null ? unwaxed : scraped;
        Holder<SoundEvent> sound = scraped == null ? SoundEvents.AXE_WAX_OFF : SoundEvents.AXE_SCRAPE;
        BlockTransformer.TransformParticle particle = scraped == null ? BlockTransformer.TransformParticle.WAX_OFF : BlockTransformer.TransformParticle.SCRAPE;
        BlockTransformer transformer = new BlockTransformer(List.of(
            BlockTransformer.BlockTransformData.builder(
                    RuleBasedStateProvider.builder()
                        .ifTrueThenProvide(BlockPredicate.matchesBlocks(block), new CopyPropertiesProvider(target))
                        .build()
                )
                .sound(sound)
                .particle(particle)
                .build()
        ));
        ci.setReturnValue(transformer.transformBlock(context));
    }
}
