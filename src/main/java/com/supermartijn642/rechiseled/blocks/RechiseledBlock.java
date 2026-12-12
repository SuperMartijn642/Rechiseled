package com.supermartijn642.rechiseled.blocks;

import com.supermartijn642.core.block.BaseBlock;
import com.supermartijn642.core.block.BlockProperties;
import com.supermartijn642.rechiseled.Rechiseled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Created 22/12/2021 by SuperMartijn642
 */
public class RechiseledBlock extends BaseBlock {

    private static final TagKey<Block> OBSIDIAN_TAG = TagKey.create(Registries.BLOCK, Rechiseled.identifier("obsidian"));

    private final boolean connecting;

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

    @Override
    public boolean isPortalFrame(BlockState state, BlockGetter level, BlockPos pos){
        return state.is(OBSIDIAN_TAG);
    }
}
