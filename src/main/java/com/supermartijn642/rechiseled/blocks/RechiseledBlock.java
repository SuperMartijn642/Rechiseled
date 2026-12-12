package com.supermartijn642.rechiseled.blocks;

import com.supermartijn642.core.block.BaseBlock;
import com.supermartijn642.core.block.BlockProperties;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;

import java.util.function.Supplier;

/**
 * Created 22/12/2021 by SuperMartijn642
 */
public class RechiseledBlock extends BaseBlock {

    private final boolean connecting;
    public Supplier<Block> sourceBlock;

    public RechiseledBlock(boolean connecting, BlockProperties properties){
        super(false, properties);
        this.connecting = connecting;
    }

    public RechiseledBlock(boolean connecting, Properties properties){
        super(false, properties);
        this.connecting = connecting;
    }

    @Override
    public boolean isPortalFrame(BlockState state, IBlockReader level, BlockPos pos){
        return this.sourceBlock != null && this.sourceBlock.get() == Blocks.OBSIDIAN;
    }

    public boolean isConnecting(){
        return this.connecting;
    }
}
