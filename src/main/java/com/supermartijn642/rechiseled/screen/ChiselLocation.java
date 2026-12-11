package com.supermartijn642.rechiseled.screen;

import com.supermartijn642.rechiseled.Rechiseled;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumHand;

import javax.annotation.Nullable;

public class ChiselLocation {

    public static ChiselLocation hand(EnumHand hand){
        return new ChiselLocation(Type.HAND, hand == EnumHand.MAIN_HAND ? 0 : 1);
    }

    public static ChiselLocation inventory(int index){
        return new ChiselLocation(Type.INVENTORY, index);
    }

    public static @Nullable ChiselLocation find(EntityPlayer player){
        // Hands
        for(EnumHand hand : EnumHand.values()){
            if(player.getHeldItem(hand).getItem() == Rechiseled.chisel)
                return hand(hand);
        }
        // Inventory
        for(int index = 0; index < player.inventory.mainInventory.size(); index++){
            if(player.inventory.getStackInSlot(index).getItem() == Rechiseled.chisel)
                return inventory(index);
        }
        return null;
    }

    public static ChiselLocation read(PacketBuffer buffer){
        return new ChiselLocation(buffer.readEnumValue(Type.class), buffer.readInt());
    }

    private final Type type;
    private final int index;

    public ChiselLocation(Type type, int index){
        this.type = type;
        this.index = index;
    }

    public Type type(){
        return this.type;
    }

    public int index(){
        return this.index;
    }

    public ItemStack get(EntityPlayer player){
        switch(this.type){
            case HAND:
                return player.getHeldItem(this.index == 0 ? EnumHand.MAIN_HAND : EnumHand.OFF_HAND);
            case INVENTORY:
                return player.inventory.getStackInSlot(this.index);
        }
        return ItemStack.EMPTY;
    }

    public void write(PacketBuffer buffer){
        buffer.writeEnumValue(this.type);
        buffer.writeInt(this.index);
    }

    public enum Type {
        HAND, INVENTORY
    }
}
