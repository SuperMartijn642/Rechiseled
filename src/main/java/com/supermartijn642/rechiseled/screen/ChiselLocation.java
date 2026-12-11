package com.supermartijn642.rechiseled.screen;

import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.compat.RechiseledAccessories;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.Hand;

import javax.annotation.Nullable;

public class ChiselLocation {

    public static ChiselLocation hand(Hand hand){
        return new ChiselLocation(Type.HAND, hand == Hand.MAIN_HAND ? 0 : 1, "");
    }

    public static ChiselLocation inventory(int index){
        return new ChiselLocation(Type.INVENTORY, index, "");
    }

    public static ChiselLocation curios(String slot, int index){
        return new ChiselLocation(Type.CURIOS, index, slot);
    }

    @Nullable
    public static ChiselLocation find(PlayerEntity player){
        // Hands
        for(Hand hand : Hand.values()){
            if(player.getItemInHand(hand).getItem() == Rechiseled.chisel)
                return hand(hand);
        }
        // Accessory slots
        ChiselLocation location = RechiseledAccessories.findChisel(player);
        if(location != null)
            return location;
        // Inventory
        for(int index = 0; index < player.inventory.items.size(); index++){
            if(player.inventory.getItem(index).getItem() == Rechiseled.chisel)
                return inventory(index);
        }
        return null;
    }

    public static ChiselLocation read(PacketBuffer buffer){
        return new ChiselLocation(buffer.readEnum(Type.class), buffer.readInt(), buffer.readUtf());
    }

    private final Type type;
    private final int index;
    private final String slot;

    public ChiselLocation(Type type, int index, String slot){
        this.type = type;
        this.index = index;
        this.slot = slot;
    }

    public Type type(){
        return this.type;
    }

    public int index(){
        return this.index;
    }

    public String slot(){
        return this.slot;
    }

    public ItemStack get(PlayerEntity player){
        switch(this.type){
            case HAND:
                return player.getItemInHand(this.index == 0 ? Hand.MAIN_HAND : Hand.OFF_HAND);
            case INVENTORY:
                return this.index >= 0 && this.index < player.inventory.items.size() ? player.inventory.getItem(this.index) : ItemStack.EMPTY;
            case CURIOS:
                return RechiseledAccessories.getStack(player, this);
        }
        return ItemStack.EMPTY;
    }

    public void write(PacketBuffer buffer){
        buffer.writeEnum(this.type);
        buffer.writeInt(this.index);
        buffer.writeUtf(this.slot);
    }

    public enum Type {
        HAND, INVENTORY, CURIOS
    }
}
