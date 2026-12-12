package com.supermartijn642.rechiseled.data;

import com.supermartijn642.core.generator.RecipeGenerator;
import com.supermartijn642.core.generator.ResourceCache;
import com.supermartijn642.core.registry.Registries;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.RechiseledBlocks;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;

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

        // Waxing copper blocks with honeycomb
        RechiseledBlocks.forEachCopperWaxingPair((block, waxed) -> {
            String identifier = Registries.BLOCKS.getIdentifier(waxed).getPath();
            this.shapeless(identifier + "_from_honeycomb", waxed)
                .input(block)
                .input(Items.HONEYCOMB)
                .group(identifier)
                .unlockedBy(block);
        });
    }
}
