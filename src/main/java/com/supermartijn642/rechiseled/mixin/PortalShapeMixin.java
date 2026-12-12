package com.supermartijn642.rechiseled.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PortalShape.class)
public class PortalShapeMixin {

    @Unique
    private static final TagKey<Block> NETHER_PORTAL_FRAME = TagKey.create(Registries.BLOCK, new ResourceLocation("minecraft", "nether_portal_frame"));

    @Inject(
        method = "lambda$static$0",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void frame(BlockState state, BlockGetter level, BlockPos pos, CallbackInfoReturnable<Boolean> ci){
        // Allow blocks from the nether portal frame tag, i.e. chiseled obsidian, to be used as portal frame
        if(state.is(NETHER_PORTAL_FRAME))
            ci.setReturnValue(true);
    }
}
