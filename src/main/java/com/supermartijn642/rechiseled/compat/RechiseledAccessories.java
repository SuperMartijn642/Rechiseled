package com.supermartijn642.rechiseled.compat;

import com.supermartijn642.core.CommonUtils;
import com.supermartijn642.rechiseled.compat.trinkets.TrinketsUpdatedIntegration;
import com.supermartijn642.rechiseled.screen.ChiselLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class RechiseledAccessories {

    private static final boolean IS_TRINKETS_UPDATED_LOADED = CommonUtils.isModLoaded("trinkets_updated");

    public static @Nullable ChiselLocation findChisel(Player player){
        if(IS_TRINKETS_UPDATED_LOADED)
            return TrinketsUpdatedIntegration.findChisel(player);
        return null;
    }

    public static ItemStack getStack(Player player, ChiselLocation location){
        if(location.type() == ChiselLocation.Type.TRINKETS && IS_TRINKETS_UPDATED_LOADED)
            return TrinketsUpdatedIntegration.getStack(player, location.slot(), location.index());
        return ItemStack.EMPTY;
    }
}
