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

public class RechiseledDataMapGenerator extends ResourceGenerator {

    private final JsonObject oxidizables = new JsonObject(), waxables = new JsonObject();

    public RechiseledDataMapGenerator(ResourceCache cache){
        super(Rechiseled.MODID, cache);
    }

    @Override
    public void generate(){
        for(RechiseledBlockType[] types : RechiseledBlocks.COPPER_BLOCK_TYPES){
            // Unaffected, exposed, weathered, oxidized, waxed, waxed exposed, waxed weathered, waxed oxidized
            List<List<Block>> stages = new ArrayList<>();
            for(RechiseledBlockType type : types)
                stages.add(getBlocks(type));

            for(int variant = 0; variant < stages.get(0).size(); variant++){
                for(int stage = 0; stage < 3; stage++)
                    addEntry(this.oxidizables, "next_oxidation_stage", stages.get(stage).get(variant), stages.get(stage + 1).get(variant));
                for(int stage = 0; stage < 4; stage++)
                    addEntry(this.waxables, "waxed", stages.get(stage).get(variant), stages.get(stage + 4).get(variant));
            }
        }

        this.cache.trackToBeGeneratedResource(ResourceType.DATA, "neoforge", "data_maps/block", "oxidizables", ".json");
        this.cache.trackToBeGeneratedResource(ResourceType.DATA, "neoforge", "data_maps/block", "waxables", ".json");
    }

    private static List<Block> getBlocks(RechiseledBlockType type){
        List<Block> blocks = new ArrayList<>();
        if(type.hasRegularVariant())
            blocks.add(type.getRegularBlock());
        if(type.hasConnectingVariant())
            blocks.add(type.getConnectingBlock());
        if(type.hasRegularStairs())
            blocks.add(type.getRegularStairs());
        if(type.hasConnectingStairs())
            blocks.add(type.getConnectingStairs());
        if(type.hasRegularSlab())
            blocks.add(type.getRegularSlab());
        if(type.hasConnectingSlab())
            blocks.add(type.getConnectingSlab());
        return blocks;
    }

    private static void addEntry(JsonObject map, String key, Block from, Block to){
        JsonObject entry = new JsonObject();
        entry.addProperty(key, Registries.BLOCKS.getIdentifier(to).toString());
        map.add(Registries.BLOCKS.getIdentifier(from).toString(), entry);
    }

    @Override
    public void save(){
        this.saveDataMap("oxidizables", this.oxidizables);
        this.saveDataMap("waxables", this.waxables);
    }

    private void saveDataMap(String name, JsonObject values){
        JsonObject json = new JsonObject();
        json.add("values", values);
        this.cache.saveJsonResource(ResourceType.DATA, json, "neoforge", "data_maps/block", name);
    }

    @Override
    public String getName(){
        return "Data Map Generator: " + this.modName;
    }
}
