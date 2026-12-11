package com.supermartijn642.rechiseled.screen;

import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.compat.RechiseledAccessories;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public record ChiselLocation(Type type, int index, String slot) {

    public static ChiselLocation hand(InteractionHand hand){
        return new ChiselLocation(Type.HAND, hand == InteractionHand.MAIN_HAND ? 0 : 1, "");
    }

    public static ChiselLocation inventory(int index){
        return new ChiselLocation(Type.INVENTORY, index, "");
    }

    public static ChiselLocation accessory(String slot, int index){
        return new ChiselLocation(Type.ACCESSORY, index, slot);
    }

    public static @Nullable ChiselLocation find(Player player){
        // Hands
        for(InteractionHand hand : InteractionHand.values()){
            if(player.getItemInHand(hand).getItem() == Rechiseled.chisel)
                return hand(hand);
        }
        // Accessories
        ChiselLocation accessory = RechiseledAccessories.findChisel(player);
        if(accessory != null)
            return accessory;
        // Inventory
        for(int index = 0; index < Inventory.INVENTORY_SIZE; index++){
            if(player.getInventory().getItem(index).getItem() == Rechiseled.chisel)
                return inventory(index);
        }
        return null;
    }

    public static ChiselLocation read(FriendlyByteBuf buffer){
        Type type = buffer.readEnum(Type.class);
        int index = buffer.readInt();
        String slot = type == Type.ACCESSORY ? buffer.readUtf() : "";
        return new ChiselLocation(type, index, slot);
    }

    public ItemStack get(Player player){
        return switch(this.type){
            case HAND -> player.getItemInHand(this.index == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
            case INVENTORY -> player.getInventory().getItem(this.index);
            case ACCESSORY -> RechiseledAccessories.getStack(player, this.slot, this.index);
        };
    }

    public void write(FriendlyByteBuf buffer){
        buffer.writeEnum(this.type);
        buffer.writeInt(this.index);
        if(this.type == Type.ACCESSORY)
            buffer.writeUtf(this.slot);
    }

    public enum Type {
        HAND, INVENTORY, ACCESSORY
    }
}
