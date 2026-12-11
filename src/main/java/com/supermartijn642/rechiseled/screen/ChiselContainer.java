package com.supermartijn642.rechiseled.screen;

import com.supermartijn642.rechiseled.ChiselItem;
import com.supermartijn642.rechiseled.Rechiseled;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Created 25/12/2021 by SuperMartijn642
 */
public class ChiselContainer extends BaseChiselingContainer {

    public final ChiselLocation location;

    public ChiselContainer(Player player, ChiselLocation location){
        super(Rechiseled.chisel_container, player);
        this.location = location;
        super.findRecipe();
    }

    @Override
    public ItemStack getCurrentStack(){
        if(this.location == null) // Ledger accesses slot contents immediately when added, so the 'location' won't have been set yet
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
