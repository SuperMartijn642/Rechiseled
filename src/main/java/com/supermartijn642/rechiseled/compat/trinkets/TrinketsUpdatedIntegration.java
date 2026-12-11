package com.supermartijn642.rechiseled.compat.trinkets;

import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.screen.ChiselLocation;
import eu.pb4.trinkets.api.TrinketInventory;
import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class TrinketsUpdatedIntegration {

    public static @Nullable ChiselLocation findChisel(Player player){
        for(TrinketInventory inventory : TrinketsApi.getAttachment(player).getInventories().values()){
            for(int index = 0; index < inventory.getContainerSize(); index++){
                if(inventory.getItem(index).getItem() == Rechiseled.chisel)
                    return ChiselLocation.trinkets(inventory.slotType().getId(), index);
            }
        }
        return null;
    }

    public static ItemStack getStack(Player player, String slot, int index){
        TrinketInventory inventory = TrinketsApi.getAttachment(player).getInventory(slot);
        if(inventory == null || index < 0 || index >= inventory.getContainerSize())
            return ItemStack.EMPTY;
        return inventory.getItem(index);
    }
}
