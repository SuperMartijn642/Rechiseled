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
            // Oxidation: unaffected -> exposed -> weathered -> oxidized
            for(int stage = 0; stage < 3; stage++)
                this.addPairs(this.oxidizables, "next_oxidation_stage", types[stage], types[stage + 1]);
            // Waxing: every unwaxed stage -> its waxed counterpart
            for(int stage = 0; stage < 4; stage++)
                this.addPairs(this.waxables, "waxed", types[stage], types[stage + 4]);
        }

        this.cache.trackToBeGeneratedResource(ResourceType.DATA, "neoforge", "data_maps/block", "oxidizables", ".json");
        this.cache.trackToBeGeneratedResource(ResourceType.DATA, "neoforge", "data_maps/block", "waxables", ".json");
    }

    private void addPairs(JsonObject values, String key, RechiseledBlockType from, RechiseledBlockType to){
        List<Block> fromBlocks = new ArrayList<>(), toBlocks = new ArrayList<>();
        if(from.hasRegularVariant()){
            fromBlocks.add(from.getRegularBlock());
            toBlocks.add(to.getRegularBlock());
        }
        if(from.hasConnectingVariant()){
            fromBlocks.add(from.getConnectingBlock());
            toBlocks.add(to.getConnectingBlock());
        }
        if(from.hasRegularStairs()){
            fromBlocks.add(from.getRegularStairs());
            toBlocks.add(to.getRegularStairs());
        }
        if(from.hasConnectingStairs()){
            fromBlocks.add(from.getConnectingStairs());
            toBlocks.add(to.getConnectingStairs());
        }
        if(from.hasRegularSlab()){
            fromBlocks.add(from.getRegularSlab());
            toBlocks.add(to.getRegularSlab());
        }
        if(from.hasConnectingSlab()){
            fromBlocks.add(from.getConnectingSlab());
            toBlocks.add(to.getConnectingSlab());
        }

        for(int i = 0; i < fromBlocks.size(); i++){
            JsonObject entry = new JsonObject();
            entry.addProperty(key, Registries.BLOCKS.getIdentifier(toBlocks.get(i)).toString());
            values.add(Registries.BLOCKS.getIdentifier(fromBlocks.get(i)).toString(), entry);
        }
    }

    @Override
    public void save(){
        JsonObject oxidizablesFile = new JsonObject(), waxablesFile = new JsonObject();
        oxidizablesFile.add("values", this.oxidizables);
        waxablesFile.add("values", this.waxables);
        this.cache.saveJsonResource(ResourceType.DATA, oxidizablesFile, "neoforge", "data_maps/block", "oxidizables");
        this.cache.saveJsonResource(ResourceType.DATA, waxablesFile, "neoforge", "data_maps/block", "waxables");
    }

    @Override
    public String getName(){
        return "Rechiseled Data Map Generator: " + this.modName;
    }
}
