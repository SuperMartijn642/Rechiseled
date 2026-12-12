package com.supermartijn642.rechiseled.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PortalShape.class)
public class PortalShapeMixin {

    private static final TagKey<Block> NETHER_PORTAL_FRAME = TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace("nether_portal_frame"));

    // Allow blocks from the nether portal frame tag to be used as portal frame
    @Redirect(
        method = {"getDistanceUntilEdgeAboveFrame", "hasTopFrame", "getDistanceUntilTop"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$StatePredicate;test(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z"
        )
    )
    private static boolean testFrame(BlockBehaviour.StatePredicate predicate, BlockState state, BlockGetter level, BlockPos pos){
        return predicate.test(state, level, pos) || state.is(NETHER_PORTAL_FRAME);
    }
}
