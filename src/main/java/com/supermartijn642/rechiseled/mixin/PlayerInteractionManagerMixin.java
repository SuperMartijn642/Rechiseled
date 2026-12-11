package com.supermartijn642.rechiseled.mixin;

import com.supermartijn642.rechiseled.Rechiseled;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.management.PlayerInteractionManager;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameType;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerInteractionManager.class)
public class PlayerInteractionManagerMixin {

    @Shadow
    public World world;
    @Shadow
    public EntityPlayerMP player;
    @Shadow
    private GameType gameType;

    @Inject(
        method = "onBlockClicked",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/management/PlayerInteractionManager;isCreative()Z",
            shift = At.Shift.BEFORE,
            ordinal = 0
        ),
        cancellable = true
    )
    private void chiselLeftClickBlock(BlockPos pos, EnumFacing side, CallbackInfo ci){
        if(this.gameType == GameType.SPECTATOR)
            return;
        ItemStack stack = this.player.getHeldItemMainhand();
        if(stack.getItem() != Rechiseled.chisel)
            return;
        if(this.world.getMinecraftServer().isBlockProtected(this.world, pos, this.player) || !this.world.isBlockModifiable(this.player, pos))
            return;
        Rechiseled.chisel.leftClickBlock(this.player, stack, pos, side, this.player.isSneaking());
        ci.cancel();
    }
}
