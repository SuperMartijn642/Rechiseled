package com.supermartijn642.rechiseled.compat;

import com.supermartijn642.core.CommonUtils;
import com.supermartijn642.rechiseled.compat.curios.CuriosApiIntegration;
import com.supermartijn642.rechiseled.screen.ChiselLocation;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;

public class RechiseledAccessories {

    public static final boolean IS_CURIOS_LOADED = CommonUtils.isModLoaded("curios");

    @Nullable
    public static ChiselLocation findChisel(PlayerEntity player){
        if(IS_CURIOS_LOADED)
            return CuriosApiIntegration.findChisel(player);
        return null;
    }

    public static ItemStack getStack(PlayerEntity player, ChiselLocation location){
        if(location.type() == ChiselLocation.Type.CURIOS && IS_CURIOS_LOADED)
            return CuriosApiIntegration.getStack(player, location.slot(), location.index());
        return ItemStack.EMPTY;
    }
}
