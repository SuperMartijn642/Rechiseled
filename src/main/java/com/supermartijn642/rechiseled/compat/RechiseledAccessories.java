package com.supermartijn642.rechiseled.compat;

import com.supermartijn642.core.CommonUtils;
import com.supermartijn642.rechiseled.compat.curios.CuriosApiIntegration;
import com.supermartijn642.rechiseled.screen.ChiselLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class RechiseledAccessories {

    private static final boolean IS_CURIOS_LOADED = CommonUtils.isModLoaded("curios");

    public static void registerSlots(){
        if(IS_CURIOS_LOADED)
            CuriosApiIntegration.registerSlots();
    }

    public static @Nullable ChiselLocation findChisel(Player player){
        if(IS_CURIOS_LOADED)
            return CuriosApiIntegration.findChisel(player);
        return null;
    }

    public static ItemStack getStack(Player player, ChiselLocation location){
        if(location.type() == ChiselLocation.Type.CURIOS && IS_CURIOS_LOADED)
            return CuriosApiIntegration.getStack(player, location.slot(), location.index());
        return ItemStack.EMPTY;
    }
}
