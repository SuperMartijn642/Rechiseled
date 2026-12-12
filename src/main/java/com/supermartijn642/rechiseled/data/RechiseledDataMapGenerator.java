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
        JsonObject oxidizableValues = new JsonObject(), waxableValues = new JsonObject();
        for(RechiseledBlockType[] types : RechiseledBlocks.COPPER_BLOCK_TYPES){
            for(int stage = 0; stage < 4; stage++){
                List<Block> blocks = getBlocks(types[stage]);
                // Oxidation
                if(stage < 3){
                    List<Block> nextBlocks = getBlocks(types[stage + 1]);
                    for(int i = 0; i < blocks.size(); i++){
                        JsonObject entry = new JsonObject();
                        entry.addProperty("next_oxidation_stage", Registries.BLOCKS.getIdentifier(nextBlocks.get(i)).toString());
                        oxidizableValues.add(Registries.BLOCKS.getIdentifier(blocks.get(i)).toString(), entry);
                    }
                }
                // Waxing
                List<Block> waxedBlocks = getBlocks(types[stage + 4]);
                for(int i = 0; i < blocks.size(); i++){
                    JsonObject entry = new JsonObject();
                    entry.addProperty("waxed", Registries.BLOCKS.getIdentifier(waxedBlocks.get(i)).toString());
                    waxableValues.add(Registries.BLOCKS.getIdentifier(blocks.get(i)).toString(), entry);
                }
            }
        }
        this.oxidizables.add("values", oxidizableValues);
        this.waxables.add("values", waxableValues);

        this.cache.trackToBeGeneratedResource(ResourceType.DATA, "neoforge", "data_maps/block", "oxidizables", ".json");
        this.cache.trackToBeGeneratedResource(ResourceType.DATA, "neoforge", "data_maps/block", "waxables", ".json");
    }

    @Override
    public void save(){
        this.cache.saveJsonResource(ResourceType.DATA, this.oxidizables, "neoforge", "data_maps/block", "oxidizables");
        this.cache.saveJsonResource(ResourceType.DATA, this.waxables, "neoforge", "data_maps/block", "waxables");
    }

    static List<Block> getBlocks(RechiseledBlockType type){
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
        return "Rechiseled Data Map Generator: " + this.modName;
    }
}
