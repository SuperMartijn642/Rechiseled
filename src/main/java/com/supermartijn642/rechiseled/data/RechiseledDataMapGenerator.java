package com.supermartijn642.rechiseled.data;

import com.google.gson.JsonObject;
import com.supermartijn642.core.generator.ResourceCache;
import com.supermartijn642.core.generator.ResourceGenerator;
import com.supermartijn642.core.generator.ResourceType;
import com.supermartijn642.core.registry.Registries;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.RechiseledBlocks;
import com.supermartijn642.rechiseled.api.blocks.RechiseledBlockType;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class RechiseledDataMapGenerator extends ResourceGenerator {

    private static final List<Function<RechiseledBlockType,Block>> VARIANTS = List.of(
        type -> type.hasRegularVariant() ? type.getRegularBlock() : null,
        type -> type.hasConnectingVariant() ? type.getConnectingBlock() : null,
        type -> type.hasRegularStairs() ? type.getRegularStairs() : null,
        type -> type.hasConnectingStairs() ? type.getConnectingStairs() : null,
        type -> type.hasRegularSlab() ? type.getRegularSlab() : null,
        type -> type.hasConnectingSlab() ? type.getConnectingSlab() : null
    );

    private final JsonObject oxidizables = new JsonObject(), waxables = new JsonObject();

    public RechiseledDataMapGenerator(ResourceCache cache){
        super(Rechiseled.MODID, cache);
    }

    @Override
    public void generate(){
        JsonObject oxidizableValues = new JsonObject(), waxableValues = new JsonObject();
        for(RechiseledBlockType[] types : RechiseledBlocks.COPPER_BLOCK_TYPES){
            for(Function<RechiseledBlockType,Block> variant : VARIANTS){
                List<Block> blocks = new ArrayList<>();
                for(RechiseledBlockType type : types)
                    blocks.add(variant.apply(type));
                // Oxidation: unaffected -> exposed -> weathered -> oxidized
                for(int stage = 0; stage < 3; stage++){
                    if(blocks.get(stage) != null && blocks.get(stage + 1) != null)
                        this.add(oxidizableValues, blocks.get(stage), "next_oxidation_stage", blocks.get(stage + 1));
                }
                // Waxing: every stage into its waxed counterpart
                for(int stage = 0; stage < 4; stage++){
                    if(blocks.get(stage) != null && blocks.get(stage + 4) != null)
                        this.add(waxableValues, blocks.get(stage), "waxed", blocks.get(stage + 4));
                }
            }
        }
        this.oxidizables.add("values", oxidizableValues);
        this.waxables.add("values", waxableValues);

        this.cache.trackToBeGeneratedResource(ResourceType.DATA, "neoforge", "data_maps/block", "oxidizables", ".json");
        this.cache.trackToBeGeneratedResource(ResourceType.DATA, "neoforge", "data_maps/block", "waxables", ".json");
    }

    private void add(JsonObject values, Block from, String key, Block to){
        JsonObject entry = new JsonObject();
        entry.addProperty(key, Registries.BLOCKS.getIdentifier(to).toString());
        values.add(Registries.BLOCKS.getIdentifier(from).toString(), entry);
    }

    @Override
    public void save(){
        this.cache.saveJsonResource(ResourceType.DATA, this.oxidizables, "neoforge", "data_maps/block", "oxidizables");
        this.cache.saveJsonResource(ResourceType.DATA, this.waxables, "neoforge", "data_maps/block", "waxables");
    }

    @Override
    public String getName(){
        return "Data Map Generator: " + this.modName;
    }
}
