package com.supermartijn642.rechiseled.mixin;

import com.supermartijn642.rechiseled.Rechiseled;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.CPlayerDiggingPacket;
import net.minecraft.server.management.PlayerInteractionManager;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerInteractionManager.class)
public class PlayerInteractionManagerMixin {

    @Shadow
    public ServerWorld level;
    @Shadow
    public ServerPlayerEntity player;

    @Inject(
        method = "handleBlockBreakAction(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/network/play/client/CPlayerDiggingPacket$Action;Lnet/minecraft/util/Direction;I)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/server/ServerWorld;mayInteract(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/math/BlockPos;)Z",
            shift = At.Shift.BEFORE,
            ordinal = 0
        ),
        cancellable = true
    )
    private void chiselLeftClickBlock(BlockPos pos, CPlayerDiggingPacket.Action action, Direction direction, int maxY, CallbackInfo ci){
        if(this.player.isSpectator())
            return;
        ItemStack stack = this.player.getMainHandItem();
        if(stack.getItem() != Rechiseled.chisel)
            return;
        if(!this.level.mayInteract(this.player, pos))
            return;
        Rechiseled.chisel.leftClickBlock(this.player, stack, pos, direction, this.player.isShiftKeyDown());
        ci.cancel();
    }
}
