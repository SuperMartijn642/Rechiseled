package com.supermartijn642.rechiseled.compat.curios;

import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.screen.ChiselLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

public class CuriosApiIntegration {

    public static @Nullable ChiselLocation findChisel(Player player){
        ICuriosItemHandler handler = CuriosApi.getCuriosInventory(player).orElse(null);
        if(handler == null)
            return null;
        SlotResult result = handler.findFirstCurio(Rechiseled.chisel).orElse(null);
        return result == null ? null : ChiselLocation.accessory(result.slotContext().identifier(), result.slotContext().index());
    }

    public static ItemStack getStack(Player player, String slot, int index){
        ICuriosItemHandler handler = CuriosApi.getCuriosInventory(player).orElse(null);
        if(handler == null)
            return ItemStack.EMPTY;
        return handler.getStacksHandler(slot)
            .filter(stacksHandler -> index >= 0 && index < stacksHandler.getSlots())
            .map(stacksHandler -> stacksHandler.getStacks().getStackInSlot(index))
            .orElse(ItemStack.EMPTY);
    }
}
