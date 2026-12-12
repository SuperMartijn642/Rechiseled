package com.supermartijn642.rechiseled.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PortalShape.class)
public class PortalShapeMixin {

    @Unique
    private static final TagKey<Block> NETHER_PORTAL_FRAME = TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace("nether_portal_frame"));

    @ModifyReturnValue(
        method = "lambda$static$0",
        at = @At("RETURN")
    )
    private static boolean frame(boolean isFrame, BlockState state, BlockGetter level, BlockPos pos){
        return isFrame || state.is(NETHER_PORTAL_FRAME);
    }
}
