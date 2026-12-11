package com.supermartijn642.rechiseled.packet;

import com.supermartijn642.core.CommonUtils;
import com.supermartijn642.core.network.BasePacket;
import com.supermartijn642.core.network.PacketContext;
import com.supermartijn642.rechiseled.screen.ChiselContainer;
import com.supermartijn642.rechiseled.screen.ChiselLocation;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketBuffer;

public class PacketOpenChisel implements BasePacket {

    public PacketOpenChisel(){
    }

    @Override
    public void write(PacketBuffer buffer){
    }

    @Override
    public void read(PacketBuffer buffer){
    }

    @Override
    public void handle(PacketContext context){
        PlayerEntity player = context.getPlayer();
        if(!player.isAlive() || player.isSpectator())
            return;
        ChiselLocation location = ChiselLocation.find(player);
        if(location != null)
            CommonUtils.openContainer(new ChiselContainer(player, location));
    }
}
