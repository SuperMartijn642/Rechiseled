package com.supermartijn642.rechiseled.compat.curios;

import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.screen.ChiselLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

public class CuriosApiIntegration {

    public static @Nullable ChiselLocation findChisel(Player player){
        ICuriosItemHandler handler = CuriosApi.getCuriosInventory(player).orElse(null);
        if(handler == null)
            return null;
        SlotResult result = handler.findFirstCurio(Rechiseled.chisel).orElse(null);
        if(result == null)
            return null;
        return ChiselLocation.accessory(result.slotContext().identifier(), result.slotContext().index());
    }

    public static ItemStack getStack(Player player, String slot, int index){
        ICuriosItemHandler handler = CuriosApi.getCuriosInventory(player).orElse(null);
        if(handler == null)
            return ItemStack.EMPTY;
        ICurioStacksHandler stacksHandler = handler.getStacksHandler(slot).orElse(null);
        if(stacksHandler == null)
            return ItemStack.EMPTY;
        IDynamicStackHandler stacks = stacksHandler.getStacks();
        return index >= 0 && index < stacks.getSlots() ? stacks.getStackInSlot(index) : ItemStack.EMPTY;
    }
}
