package com.supermartijn642.rechiseled.blocks;

import com.supermartijn642.core.block.BaseBlock;
import com.supermartijn642.core.block.BlockProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Created 22/12/2021 by SuperMartijn642
 */
public class RechiseledBlock extends BaseBlock {

    // These tags only exist from 26.3 onwards, so they are checked through the Forge hooks
    public static final TagKey<Block> NETHER_PORTAL_FRAME = TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace("nether_portal_frame"));
    public static final TagKey<Block> CONDUIT_EFFECT_BLOCK = TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace("conduit_effect_block"));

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
        return state.is(NETHER_PORTAL_FRAME) || super.isPortalFrame(state, level, pos);
    }

    @Override
    public boolean isConduitFrame(BlockState state, LevelReader level, BlockPos pos, BlockPos conduit){
        return state.is(CONDUIT_EFFECT_BLOCK) || super.isConduitFrame(state, level, pos, conduit);
    }
}
