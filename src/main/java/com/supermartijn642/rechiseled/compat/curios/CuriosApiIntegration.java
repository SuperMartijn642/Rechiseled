package com.supermartijn642.rechiseled.compat.curios;

import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.screen.ChiselLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

public class CuriosApiIntegration {

    public static ChiselLocation findChisel(Player player){
        ICuriosItemHandler handler = CuriosApi.getCuriosInventory(player).orElse(null);
        if(handler == null)
            return null;
        for(String slot : handler.getCurios().keySet()){
            ICurioStacksHandler stacksHandler = handler.getCurios().get(slot);
            for(int index = 0; index < stacksHandler.getStacks().getSlots(); index++){
                if(stacksHandler.getStacks().getStackInSlot(index).getItem() == Rechiseled.chisel)
                    return ChiselLocation.accessory(slot, index);
            }
        }
        return null;
    }

    public static ItemStack getStack(Player player, String slot, int index){
        ICuriosItemHandler handler = CuriosApi.getCuriosInventory(player).orElse(null);
        if(handler == null)
            return ItemStack.EMPTY;
        ICurioStacksHandler stacksHandler = handler.getCurios().get(slot);
        if(stacksHandler == null || index < 0 || index >= stacksHandler.getStacks().getSlots())
            return ItemStack.EMPTY;
        return stacksHandler.getStacks().getStackInSlot(index);
    }
}
