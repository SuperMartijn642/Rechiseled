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

import java.util.Map;
import java.util.TreeMap;

public class RechiseledDataMapGenerator extends ResourceGenerator {

    private final Map<String,String> oxidizables = new TreeMap<>(), waxables = new TreeMap<>();

    public RechiseledDataMapGenerator(ResourceCache cache){
        super(Rechiseled.MODID, cache);
    }

    @Override
    public void generate(){
        for(RechiseledBlockType[] types : RechiseledBlocks.COPPER_BLOCK_TYPES){
            // Per kind of block: unaffected, exposed, weathered, oxidized, waxed, waxed exposed, waxed weathered, waxed oxidized
            Block[] regularBlocks = new Block[types.length], connectingBlocks = new Block[types.length];
            Block[] regularStairs = new Block[types.length], connectingStairs = new Block[types.length];
            Block[] regularSlabs = new Block[types.length], connectingSlabs = new Block[types.length];
            for(int i = 0; i < types.length; i++){
                RechiseledBlockType type = types[i];
                if(type.hasRegularVariant())
                    regularBlocks[i] = type.getRegularBlock();
                if(type.hasConnectingVariant())
                    connectingBlocks[i] = type.getConnectingBlock();
                if(type.hasRegularStairs())
                    regularStairs[i] = type.getRegularStairs();
                if(type.hasConnectingStairs())
                    connectingStairs[i] = type.getConnectingStairs();
                if(type.hasRegularSlab())
                    regularSlabs[i] = type.getRegularSlab();
                if(type.hasConnectingSlab())
                    connectingSlabs[i] = type.getConnectingSlab();
            }
            this.addPairs(regularBlocks);
            this.addPairs(connectingBlocks);
            this.addPairs(regularStairs);
            this.addPairs(connectingStairs);
            this.addPairs(regularSlabs);
            this.addPairs(connectingSlabs);
        }

        this.cache.trackToBeGeneratedResource(ResourceType.DATA, "neoforge", "data_maps/block", "oxidizables", ".json");
        this.cache.trackToBeGeneratedResource(ResourceType.DATA, "neoforge", "data_maps/block", "waxables", ".json");
    }

    private void addPairs(Block[] blocks){
        // The first four are the unaffected, exposed, weathered, and oxidized blocks, the last four are their waxed versions
        for(int i = 0; i < 4; i++){
            if(blocks[i] == null)
                continue;
            if(i < 3)
                this.oxidizables.put(this.getId(blocks[i]), this.getId(blocks[i + 1]));
            this.waxables.put(this.getId(blocks[i]), this.getId(blocks[i + 4]));
        }
    }

    private String getId(Block block){
        return Registries.BLOCKS.getIdentifier(block).toString();
    }

    @Override
    public void save(){
        this.cache.saveJsonResource(ResourceType.DATA, this.createJson("next_oxidation_stage", this.oxidizables), "neoforge", "data_maps/block", "oxidizables");
        this.cache.saveJsonResource(ResourceType.DATA, this.createJson("waxed", this.waxables), "neoforge", "data_maps/block", "waxables");
    }

    private JsonObject createJson(String key, Map<String,String> entries){
        JsonObject values = new JsonObject();
        entries.forEach((block, target) -> {
            JsonObject entry = new JsonObject();
            entry.addProperty(key, target);
            values.add(block, entry);
        });
        JsonObject json = new JsonObject();
        json.add("values", values);
        return json;
    }

    @Override
    public String getName(){
        return "Rechiseled Data Map Generator: " + this.modName;
    }
}
