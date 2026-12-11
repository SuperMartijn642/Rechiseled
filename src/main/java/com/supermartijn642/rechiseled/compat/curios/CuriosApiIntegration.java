package com.supermartijn642.rechiseled.compat.curios;

import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.screen.ChiselLocation;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.InterModComms;
import top.theillusivec4.curios.api.CuriosAPI;
import top.theillusivec4.curios.api.imc.CurioIMCMessage;
import top.theillusivec4.curios.api.inventory.CurioStackHandler;

import javax.annotation.Nullable;
import java.util.Map;

public class CuriosApiIntegration {

    public static void registerSlot(){
        InterModComms.sendTo("curios", CuriosAPI.IMC.REGISTER_TYPE, () -> new CurioIMCMessage("belt").setSize(1).setEnabled(true));
    }

    @Nullable
    public static ChiselLocation findChisel(PlayerEntity player){
        return CuriosAPI.getCuriosHandler(player).map(handler -> {
            for(Map.Entry<String,CurioStackHandler> entry : handler.getCurioMap().entrySet()){
                for(int index = 0; index < entry.getValue().getSlots(); index++){
                    if(entry.getValue().getStackInSlot(index).getItem() == Rechiseled.chisel)
                        return ChiselLocation.curios(entry.getKey(), index);
                }
            }
            return null;
        }).orElse(null);
    }

    public static ItemStack getStack(PlayerEntity player, String slot, int index){
        return CuriosAPI.getCuriosHandler(player).map(handler -> {
            CurioStackHandler stacks = handler.getStackHandler(slot);
            if(stacks == null || index < 0 || index >= stacks.getSlots())
                return ItemStack.EMPTY;
            return stacks.getStackInSlot(index);
        }).orElse(ItemStack.EMPTY);
    }
}
