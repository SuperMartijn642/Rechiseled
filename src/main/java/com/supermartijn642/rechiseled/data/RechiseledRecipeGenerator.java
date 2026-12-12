package com.supermartijn642.rechiseled.data;

import com.supermartijn642.core.generator.RecipeGenerator;
import com.supermartijn642.core.generator.ResourceCache;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.RechiseledBlocks;
import com.supermartijn642.rechiseled.api.blocks.RechiseledBlockType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;

import java.util.List;

/**
 * Created 26/12/2021 by SuperMartijn642
 */
public class RechiseledRecipeGenerator extends RecipeGenerator {

    public RechiseledRecipeGenerator(ResourceCache cache){
        super(Rechiseled.MODID, cache);
    }

    @Override
    public void generate(){
        this.shaped(Rechiseled.chisel)
            .pattern(" A")
            .pattern("B ")
            .input('A', Tags.Items.INGOTS_IRON)
            .input('B', Tags.Items.RODS_WOODEN)
            .unlockedBy(Tags.Items.INGOTS_IRON);

        // Waxed copper blocks
        for(RechiseledBlockType[] types : RechiseledBlocks.COPPER_BLOCK_TYPES){
            for(int stage = 0; stage < 4; stage++){
                List<Block> blocks = RechiseledDataMapGenerator.getBlocks(types[stage]);
                List<Block> waxedBlocks = RechiseledDataMapGenerator.getBlocks(types[stage + 4]);
                for(int i = 0; i < blocks.size(); i++)
                    this.shapeless(waxedBlocks.get(i))
                        .input(blocks.get(i))
                        .input(Items.HONEYCOMB)
                        .unlockedBy(blocks.get(i));
            }
        }
    }
}
