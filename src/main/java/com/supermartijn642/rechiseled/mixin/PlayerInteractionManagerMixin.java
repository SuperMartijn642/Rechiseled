package com.supermartijn642.rechiseled.mixin;

import com.supermartijn642.rechiseled.Rechiseled;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.CPlayerDiggingPacket;
import net.minecraft.server.management.PlayerInteractionManager;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerInteractionManager.class)
public class PlayerInteractionManagerMixin {

    @Shadow
    public ServerPlayerEntity player;
    @Shadow
    private GameType gameModeForPlayer;

    @Inject(
        method = "handleBlockBreakAction(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/network/play/client/CPlayerDiggingPacket$Action;Lnet/minecraft/util/Direction;I)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/management/PlayerInteractionManager;isCreative()Z",
            shift = At.Shift.BEFORE,
            ordinal = 1
        ),
        cancellable = true
    )
    private void chiselLeftClickBlock(BlockPos pos, CPlayerDiggingPacket.Action action, Direction direction, int maxY, CallbackInfo ci){
        if(this.gameModeForPlayer == GameType.SPECTATOR)
            return;
        ItemStack stack = this.player.getMainHandItem();
        if(stack.getItem() != Rechiseled.chisel)
            return;
        Rechiseled.chisel.leftClickBlock(this.player, stack, pos, direction, this.player.isShiftKeyDown());
        ci.cancel();
    }
}
