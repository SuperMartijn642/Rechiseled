package com.supermartijn642.rechiseled.compat.trinkets;

import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.screen.ChiselLocation;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketComponent;
import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class TrinketsIntegration {

    public static @Nullable ChiselLocation findChisel(Player player){
        TrinketComponent component = TrinketsApi.getTrinketComponent(player).orElse(null);
        if(component == null)
            return null;
        for(Tuple<SlotReference,ItemStack> entry : component.getEquipped(Rechiseled.chisel))
            return ChiselLocation.trinkets(entry.getA().inventory().getSlotType().getGroup() + "/" + entry.getA().inventory().getSlotType().getName(), entry.getA().index());
        return null;
    }

    public static ItemStack getStack(Player player, String slot, int index){
        TrinketComponent component = TrinketsApi.getTrinketComponent(player).orElse(null);
        int separator = slot.indexOf('/');
        if(component == null || separator < 0)
            return ItemStack.EMPTY;
        Map<String,TrinketInventory> group = component.getInventory().get(slot.substring(0, separator));
        TrinketInventory inventory = group == null ? null : group.get(slot.substring(separator + 1));
        if(inventory == null || index < 0 || index >= inventory.getContainerSize())
            return ItemStack.EMPTY;
        return inventory.getItem(index);
    }
}
