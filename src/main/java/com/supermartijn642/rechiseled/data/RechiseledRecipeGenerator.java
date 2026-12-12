package com.supermartijn642.rechiseled.data;

import com.supermartijn642.core.generator.RecipeGenerator;
import com.supermartijn642.core.generator.ResourceCache;
import com.supermartijn642.core.registry.Registries;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.RechiseledBlocks;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.Tags;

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
        RechiseledBlocks.forEachCopperWaxingPair((block, waxed) ->
            this.shapeless(Registries.ITEMS.getIdentifier(waxed.asItem()).withSuffix("_from_honeycomb"), waxed)
                .input(block)
                .input(Items.HONEYCOMB)
                .unlockedBy(Items.HONEYCOMB)
        );
    }
}
