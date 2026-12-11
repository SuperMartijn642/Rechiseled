package com.supermartijn642.rechiseled.compat.curios;

import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.screen.ChiselLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.Optional;

public class CuriosApiIntegration {

    public static @Nullable ChiselLocation findChisel(Player player){
        Optional<SlotResult> result = CuriosApi.getCuriosInventory(player).flatMap(inventory -> inventory.findFirstCurio(Rechiseled.chisel));
        return result.map(slot -> ChiselLocation.accessory(slot.slotContext().identifier(), slot.slotContext().index())).orElse(null);
    }

    public static ItemStack getStack(Player player, String slot, int index){
        return CuriosApi.getCuriosInventory(player)
            .flatMap(inventory -> inventory.getStacksHandler(slot))
            .map(handler -> index >= 0 && index < handler.getStacks().getSlots() ? handler.getStacks().getStackInSlot(index) : ItemStack.EMPTY)
            .orElse(ItemStack.EMPTY);
    }
}
