package com.supermartijn642.rechiseled.compat.curios;

import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.screen.ChiselLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.InterModComms;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotTypeMessage;
import top.theillusivec4.curios.api.SlotTypePreset;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.Map;

public class CuriosApiIntegration {

    public static void registerSlots(){
        InterModComms.sendTo("curios", SlotTypeMessage.REGISTER_TYPE, () -> SlotTypePreset.BELT.getMessageBuilder().build());
    }

    public static @Nullable ChiselLocation findChisel(Player player){
        ICuriosItemHandler handler = CuriosApi.getCuriosHelper().getCuriosHandler(player).orElse(null);
        if(handler == null)
            return null;
        for(Map.Entry<String,ICurioStacksHandler> entry : handler.getCurios().entrySet()){
            IDynamicStackHandler stacks = entry.getValue().getStacks();
            for(int index = 0; index < stacks.getSlots(); index++){
                if(stacks.getStackInSlot(index).getItem() == Rechiseled.chisel)
                    return ChiselLocation.curios(entry.getKey(), index);
            }
        }
        return null;
    }

    public static ItemStack getStack(Player player, String slot, int index){
        ICuriosItemHandler handler = CuriosApi.getCuriosHelper().getCuriosHandler(player).orElse(null);
        ICurioStacksHandler stacksHandler = handler == null ? null : handler.getStacksHandler(slot).orElse(null);
        if(stacksHandler == null || index < 0 || index >= stacksHandler.getStacks().getSlots())
            return ItemStack.EMPTY;
        return stacksHandler.getStacks().getStackInSlot(index);
    }
}
