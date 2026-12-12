package com.supermartijn642.rechiseled.blocks;

import com.supermartijn642.core.block.BaseBlock;
import com.supermartijn642.core.block.BlockProperties;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorldReader;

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
    public boolean isBeaconBase(BlockState state, IWorldReader level, BlockPos pos, BlockPos beacon){
        if(this.sourceBlock == null)
            return false;
        Block source = this.sourceBlock.get();
        return source == Blocks.IRON_BLOCK || source == Blocks.GOLD_BLOCK || source == Blocks.DIAMOND_BLOCK || source == Blocks.EMERALD_BLOCK;
    }

    public boolean isConnecting(){
        return this.connecting;
    }
}
