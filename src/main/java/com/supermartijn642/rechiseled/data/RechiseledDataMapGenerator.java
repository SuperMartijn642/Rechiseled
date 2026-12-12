package com.supermartijn642.rechiseled.data;

import com.google.gson.JsonObject;
import com.supermartijn642.core.generator.ResourceCache;
import com.supermartijn642.core.generator.ResourceGenerator;
import com.supermartijn642.core.generator.ResourceType;
import com.supermartijn642.core.registry.Registries;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.RechiseledBlocks;

public class RechiseledDataMapGenerator extends ResourceGenerator {

    private final JsonObject oxidizables = new JsonObject();
    private final JsonObject waxables = new JsonObject();

    public RechiseledDataMapGenerator(ResourceCache cache){
        super(Rechiseled.MODID, cache);
    }

    @Override
    public void generate(){
        RechiseledBlocks.forEachCopperOxidationPair((block, next) -> {
            JsonObject value = new JsonObject();
            value.addProperty("next_oxidation_stage", Registries.BLOCKS.getIdentifier(next).toString());
            this.oxidizables.add(Registries.BLOCKS.getIdentifier(block).toString(), value);
        });
        RechiseledBlocks.forEachCopperWaxingPair((block, waxed) -> {
            JsonObject value = new JsonObject();
            value.addProperty("waxed", Registries.BLOCKS.getIdentifier(waxed).toString());
            this.waxables.add(Registries.BLOCKS.getIdentifier(block).toString(), value);
        });
        this.cache.trackToBeGeneratedResource(ResourceType.DATA, "neoforge", "data_maps/block", "oxidizables", ".json");
        this.cache.trackToBeGeneratedResource(ResourceType.DATA, "neoforge", "data_maps/block", "waxables", ".json");
    }

    @Override
    public void save(){
        JsonObject oxidizables = new JsonObject();
        oxidizables.add("values", this.oxidizables);
        this.cache.saveJsonResource(ResourceType.DATA, oxidizables, "neoforge", "data_maps/block", "oxidizables");
        JsonObject waxables = new JsonObject();
        waxables.add("values", this.waxables);
        this.cache.saveJsonResource(ResourceType.DATA, waxables, "neoforge", "data_maps/block", "waxables");
    }

    @Override
    public String getName(){
        return this.modName + " Data Map Generator";
    }
}
