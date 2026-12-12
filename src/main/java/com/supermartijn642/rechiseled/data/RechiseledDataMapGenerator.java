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
            // Oxidation: unaffected, exposed, weathered, oxidized
            for(int stage = 0; stage < 3; stage++)
                this.addPairs(this.oxidizables, "next_oxidation_stage", types[stage], types[stage + 1]);
            // Waxing: every stage into its waxed counterpart
            for(int stage = 0; stage < 4; stage++)
                this.addPairs(this.waxables, "waxed", types[stage], types[stage + 4]);
        }
        this.cache.trackToBeGeneratedResource(ResourceType.DATA, "neoforge", "data_maps/block", "oxidizables", ".json");
        this.cache.trackToBeGeneratedResource(ResourceType.DATA, "neoforge", "data_maps/block", "waxables", ".json");
    }

    @Override
    public void save(){
        this.save(this.oxidizables, "oxidizables");
        this.save(this.waxables, "waxables");
    }

    private void save(JsonObject values, String fileName){
        JsonObject json = new JsonObject();
        json.add("values", values);
        this.cache.saveJsonResource(ResourceType.DATA, json, "neoforge", "data_maps/block", fileName);
    }

    private void addPairs(JsonObject values, String key, RechiseledBlockType from, RechiseledBlockType to){
        List<Block> fromBlocks = getBlocks(from), toBlocks = getBlocks(to);
        for(int i = 0; i < fromBlocks.size(); i++){
            JsonObject entry = new JsonObject();
            entry.addProperty(key, Registries.BLOCKS.getIdentifier(toBlocks.get(i)).toString());
            values.add(Registries.BLOCKS.getIdentifier(fromBlocks.get(i)).toString(), entry);
        }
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

    @Override
    public String getName(){
        return this.modName + " Data Map Generator";
    }
}
