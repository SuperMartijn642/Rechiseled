package com.supermartijn642.rechiseled.data;

import com.supermartijn642.core.generator.RecipeGenerator;
import com.supermartijn642.core.generator.ResourceCache;
import com.supermartijn642.core.registry.Registries;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.RechiseledBlocks;
import com.supermartijn642.rechiseled.api.blocks.RechiseledBlockType;
import net.minecraft.world.item.Item;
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
        for(RechiseledBlockType[] types : RechiseledBlocks.COPPER_BLOCK_TYPES){
            for(int stage = 0; stage < 4; stage++){
                this.waxingRecipe(types[stage].getRegularItem(), types[stage + 4].getRegularItem());
                this.waxingRecipe(types[stage].getConnectingItem(), types[stage + 4].getConnectingItem());
                this.waxingRecipe(types[stage].getRegularStairsItem(), types[stage + 4].getRegularStairsItem());
                this.waxingRecipe(types[stage].getConnectingStairsItem(), types[stage + 4].getConnectingStairsItem());
                this.waxingRecipe(types[stage].getRegularSlabItem(), types[stage + 4].getRegularSlabItem());
                this.waxingRecipe(types[stage].getConnectingSlabItem(), types[stage + 4].getConnectingSlabItem());
            }
        }
    }

    private void waxingRecipe(Item input, Item output){
        if(input == null || output == null)
            return;
        this.shapeless(Registries.ITEMS.getIdentifier(output).getPath() + "_from_honeycomb", output)
            .input(input)
            .input(Items.HONEYCOMB)
            .unlockedBy(input);
    }
}
