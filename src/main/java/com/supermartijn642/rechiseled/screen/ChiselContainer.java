package com.supermartijn642.rechiseled.screen;

import com.supermartijn642.rechiseled.ChiselItem;
import com.supermartijn642.rechiseled.Rechiseled;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

/**
 * Created 25/12/2021 by SuperMartijn642
 */
public class ChiselContainer extends BaseChiselingContainer {

    public final ChiselLocation location;

    public ChiselContainer(PlayerEntity player, ChiselLocation location){
        super(Rechiseled.chisel_container, player);
        this.location = location;
        super.findRecipe();
    }

    @Override
    public ItemStack getCurrentStack(){
        if(this.location == null) // Slot contents may be accessed before the 'location' has been set
            return ItemStack.EMPTY;
        ItemStack chisel = this.location.get(this.player);
        return chisel.getItem() == Rechiseled.chisel ? ChiselItem.getStoredStack(chisel) : ItemStack.EMPTY;
    }

    @Override
    public void setCurrentStack(ItemStack stack){
        ItemStack chisel = this.location.get(this.player);
        if(chisel.getItem() == Rechiseled.chisel)
            ChiselItem.setStoredStack(chisel, stack);
    }

    @Override
    public boolean shouldBeClosed(){
        ItemStack chisel = this.location.get(this.player);
        return chisel.getItem() != Rechiseled.chisel;
    }
}
