package com.supermartijn642.rechiseled.compat.curios;

import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.screen.ChiselLocation;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.InterModComms;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotTypeMessage;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import javax.annotation.Nullable;
import java.util.Map;

public class CuriosApiIntegration {

    public static void registerSlot(){
        InterModComms.sendTo("curios", SlotTypeMessage.REGISTER_TYPE, () -> new SlotTypeMessage.Builder("belt").size(1).build());
    }

    @Nullable
    public static ChiselLocation findChisel(PlayerEntity player){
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

    public static ItemStack getStack(PlayerEntity player, String slot, int index){
        ICuriosItemHandler handler = CuriosApi.getCuriosHelper().getCuriosHandler(player).orElse(null);
        ICurioStacksHandler stacksHandler = handler == null ? null : handler.getStacksHandler(slot).orElse(null);
        if(stacksHandler == null || index < 0 || index >= stacksHandler.getStacks().getSlots())
            return ItemStack.EMPTY;
        return stacksHandler.getStacks().getStackInSlot(index);
    }
}
