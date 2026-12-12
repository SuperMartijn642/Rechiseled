package com.supermartijn642.rechiseled.blocks;

import com.supermartijn642.core.block.BaseBlock;
import com.supermartijn642.core.block.BlockProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Created 22/12/2021 by SuperMartijn642
 */
public class RechiseledBlock extends BaseBlock {

    private final boolean connecting;
    private boolean portalFrame;

    public RechiseledBlock(boolean connecting, BlockProperties properties){
        super(false, properties);
        this.connecting = connecting;
    }

    public RechiseledBlock(boolean connecting, BlockBehaviour.Properties properties){
        super(false, properties);
        this.connecting = connecting;
    }

    public boolean isConnecting(){
        return this.connecting;
    }

    public void setPortalFrame(boolean portalFrame){
        this.portalFrame = portalFrame;
    }

    @Override
    public boolean isPortalFrame(BlockState state, BlockGetter level, BlockPos pos){
        return this.portalFrame || super.isPortalFrame(state, level, pos);
    }
}
