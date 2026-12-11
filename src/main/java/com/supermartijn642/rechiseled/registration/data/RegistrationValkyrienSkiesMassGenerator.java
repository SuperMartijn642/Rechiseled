package com.supermartijn642.rechiseled.registration.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.supermartijn642.core.generator.ResourceCache;
import com.supermartijn642.core.generator.ResourceGenerator;
import com.supermartijn642.core.generator.ResourceType;
import com.supermartijn642.core.registry.Registries;
import com.supermartijn642.rechiseled.registration.RechiseledBlockBuilderImpl;
import com.supermartijn642.rechiseled.registration.RechiseledRegistrationImpl;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class RegistrationValkyrienSkiesMassGenerator extends ResourceGenerator {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    // Ratios Valkyrien Skies uses for its own stairs and slabs
    private static final double STAIRS_RATIO = 0.75, SLAB_RATIO = 0.5;
    private static final Map<Block,MassEntry> MASSES = new HashMap<>();
    private static final Map<Block,MassEntry> STAIRS_MASSES = new HashMap<>();
    private static final Map<Block,MassEntry> SLAB_MASSES = new HashMap<>();

    static{
        // Values copied from Valkyrien Skies 2.4.11's default mass files
        MASSES.put(Blocks.ACACIA_PLANKS, new MassEntry(500, 0.5));
        MASSES.put(Blocks.AMETHYST_BLOCK, new MassEntry(2650, 1));
        MASSES.put(Blocks.BAMBOO_PLANKS, new MassEntry(400, 0.5));
        MASSES.put(Blocks.BIRCH_PLANKS, new MassEntry(500, 0.5));
        MASSES.put(Blocks.BLUE_ICE, new MassEntry(1000, 0));
        MASSES.put(Blocks.BONE_BLOCK, new MassEntry(2000, 0.2));
        MASSES.put(Blocks.CHERRY_PLANKS, new MassEntry(500, 0.5));
        MASSES.put(Blocks.COAL_BLOCK, new MassEntry(1500, 0.7));
        MASSES.put(Blocks.COBBLED_DEEPSLATE, new MassEntry(2750, 0.8));
        MASSES.put(Blocks.COBBLESTONE, new MassEntry(2400, 0.8));
        MASSES.put(Blocks.COPPER_BLOCK.weathering().unaffected(), new MassEntry(9000, 0.2));
        MASSES.put(Blocks.CRIMSON_PLANKS, new MassEntry(500, 0.5));
        MASSES.put(Blocks.DARK_OAK_PLANKS, new MassEntry(500, 0.5));
        MASSES.put(Blocks.DARK_PRISMARINE, new MassEntry(3000, 0.6));
        MASSES.put(Blocks.DIAMOND_BLOCK, new MassEntry(3500, 0.1));
        MASSES.put(Blocks.DIRT, new MassEntry(1250, 0.6));
        MASSES.put(Blocks.EMERALD_BLOCK, new MassEntry(2750, 0.1));
        MASSES.put(Blocks.END_STONE, new MassEntry(1000, 0.6));
        MASSES.put(Blocks.GLOWSTONE, new MassEntry(1000, 0.7));
        MASSES.put(Blocks.GOLD_BLOCK, new MassEntry(19300, 0.2));
        MASSES.put(Blocks.IRON_BLOCK, new MassEntry(7850, 0.2));
        MASSES.put(Blocks.JUNGLE_PLANKS, new MassEntry(500, 0.5));
        MASSES.put(Blocks.LAPIS_BLOCK, new MassEntry(2750, 0.5));
        MASSES.put(Blocks.MANGROVE_PLANKS, new MassEntry(500, 0.5));
        MASSES.put(Blocks.MOSSY_COBBLESTONE, new MassEntry(2400, 0.8));
        MASSES.put(Blocks.NETHER_BRICKS, new MassEntry(2000, 0.5));
        MASSES.put(Blocks.NETHERITE_BLOCK, new MassEntry(89680, 0.2));
        MASSES.put(Blocks.NETHERRACK, new MassEntry(1000, 0.4));
        MASSES.put(Blocks.OAK_PLANKS, new MassEntry(500, 0.5));
        MASSES.put(Blocks.OBSIDIAN, new MassEntry(5000, 0.8));
        MASSES.put(Blocks.POLISHED_ANDESITE, new MassEntry(2500, 0.4));
        MASSES.put(Blocks.POLISHED_BASALT, new MassEntry(3000, 0.4));
        MASSES.put(Blocks.POLISHED_BLACKSTONE, new MassEntry(3500, 0.5));
        MASSES.put(Blocks.POLISHED_DIORITE, new MassEntry(2500, 0.4));
        MASSES.put(Blocks.POLISHED_GRANITE, new MassEntry(2500, 0.4));
        MASSES.put(Blocks.PRISMARINE_BRICKS, new MassEntry(3000, 0.5));
        MASSES.put(Blocks.PURPUR_BLOCK, new MassEntry(100, 0.6));
        MASSES.put(Blocks.QUARTZ_BLOCK, new MassEntry(2400, 0.6));
        MASSES.put(Blocks.RED_NETHER_BRICKS, new MassEntry(2000, 0.5));
        MASSES.put(Blocks.RED_SANDSTONE, new MassEntry(2400, 0.6));
        MASSES.put(Blocks.REDSTONE_BLOCK, new MassEntry(3000, 0.4));
        MASSES.put(Blocks.SANDSTONE, new MassEntry(2400, 0.6));
        MASSES.put(Blocks.SPRUCE_PLANKS, new MassEntry(500, 0.5));
        MASSES.put(Blocks.STONE, new MassEntry(2500, 0.6));
        MASSES.put(Blocks.WARPED_PLANKS, new MassEntry(500, 0.5));

        // Vanilla stairs of the source blocks
        STAIRS_MASSES.put(Blocks.ACACIA_PLANKS, new MassEntry(375, 0.5));
        STAIRS_MASSES.put(Blocks.BAMBOO_PLANKS, new MassEntry(300, 0.5));
        STAIRS_MASSES.put(Blocks.BIRCH_PLANKS, new MassEntry(375, 0.5));
        STAIRS_MASSES.put(Blocks.CHERRY_PLANKS, new MassEntry(375, 0.5));
        STAIRS_MASSES.put(Blocks.COBBLED_DEEPSLATE, new MassEntry(2060.25, 0.8));
        STAIRS_MASSES.put(Blocks.COBBLESTONE, new MassEntry(1800, 0.8));
        STAIRS_MASSES.put(Blocks.CRIMSON_PLANKS, new MassEntry(375, 0.5));
        STAIRS_MASSES.put(Blocks.DARK_OAK_PLANKS, new MassEntry(375, 0.5));
        STAIRS_MASSES.put(Blocks.DARK_PRISMARINE, new MassEntry(2250, 0.6));
        STAIRS_MASSES.put(Blocks.JUNGLE_PLANKS, new MassEntry(375, 0.5));
        STAIRS_MASSES.put(Blocks.MANGROVE_PLANKS, new MassEntry(375, 0.5));
        STAIRS_MASSES.put(Blocks.MOSSY_COBBLESTONE, new MassEntry(1800, 0.8));
        STAIRS_MASSES.put(Blocks.NETHER_BRICKS, new MassEntry(1500, 0.6));
        STAIRS_MASSES.put(Blocks.OAK_PLANKS, new MassEntry(375, 0.5));
        STAIRS_MASSES.put(Blocks.POLISHED_ANDESITE, new MassEntry(1875, 0.5));
        STAIRS_MASSES.put(Blocks.POLISHED_BLACKSTONE, new MassEntry(2625, 0.5));
        STAIRS_MASSES.put(Blocks.POLISHED_DIORITE, new MassEntry(1875, 0.5));
        STAIRS_MASSES.put(Blocks.POLISHED_GRANITE, new MassEntry(1875, 0.5));
        STAIRS_MASSES.put(Blocks.PRISMARINE_BRICKS, new MassEntry(2250, 0.5));
        STAIRS_MASSES.put(Blocks.PURPUR_BLOCK, new MassEntry(75, 0.6));
        STAIRS_MASSES.put(Blocks.QUARTZ_BLOCK, new MassEntry(1800, 0.5));
        STAIRS_MASSES.put(Blocks.RED_NETHER_BRICKS, new MassEntry(1500, 0.6));
        STAIRS_MASSES.put(Blocks.RED_SANDSTONE, new MassEntry(1800, 0.6));
        STAIRS_MASSES.put(Blocks.SANDSTONE, new MassEntry(1800, 0.6));
        STAIRS_MASSES.put(Blocks.SPRUCE_PLANKS, new MassEntry(375, 0.5));
        STAIRS_MASSES.put(Blocks.STONE, new MassEntry(1875, 0.6));
        STAIRS_MASSES.put(Blocks.WARPED_PLANKS, new MassEntry(375, 0.5));

        // Vanilla slabs of the source blocks
        SLAB_MASSES.put(Blocks.ACACIA_PLANKS, new MassEntry(250, 0.5));
        SLAB_MASSES.put(Blocks.BAMBOO_PLANKS, new MassEntry(200, 0.5));
        SLAB_MASSES.put(Blocks.BIRCH_PLANKS, new MassEntry(250, 0.5));
        SLAB_MASSES.put(Blocks.CHERRY_PLANKS, new MassEntry(250, 0.5));
        SLAB_MASSES.put(Blocks.COBBLED_DEEPSLATE, new MassEntry(1375, 0.8));
        SLAB_MASSES.put(Blocks.COBBLESTONE, new MassEntry(1200, 0.8));
        SLAB_MASSES.put(Blocks.CRIMSON_PLANKS, new MassEntry(250, 0.5));
        SLAB_MASSES.put(Blocks.DARK_OAK_PLANKS, new MassEntry(250, 0.5));
        SLAB_MASSES.put(Blocks.DARK_PRISMARINE, new MassEntry(1500, 0.6));
        SLAB_MASSES.put(Blocks.JUNGLE_PLANKS, new MassEntry(250, 0.5));
        SLAB_MASSES.put(Blocks.MANGROVE_PLANKS, new MassEntry(250, 0.5));
        SLAB_MASSES.put(Blocks.MOSSY_COBBLESTONE, new MassEntry(1200, 0.8));
        SLAB_MASSES.put(Blocks.NETHER_BRICKS, new MassEntry(1000, 0.6));
        SLAB_MASSES.put(Blocks.OAK_PLANKS, new MassEntry(250, 0.5));
        SLAB_MASSES.put(Blocks.POLISHED_ANDESITE, new MassEntry(1250, 0.4));
        SLAB_MASSES.put(Blocks.POLISHED_BLACKSTONE, new MassEntry(1750, 0.5));
        SLAB_MASSES.put(Blocks.POLISHED_DIORITE, new MassEntry(1250, 0.4));
        SLAB_MASSES.put(Blocks.POLISHED_GRANITE, new MassEntry(1250, 0.4));
        SLAB_MASSES.put(Blocks.PRISMARINE_BRICKS, new MassEntry(1500, 0.5));
        SLAB_MASSES.put(Blocks.PURPUR_BLOCK, new MassEntry(50, 0.6));
        SLAB_MASSES.put(Blocks.QUARTZ_BLOCK, new MassEntry(1200, 0.5));
        SLAB_MASSES.put(Blocks.RED_NETHER_BRICKS, new MassEntry(1000, 0.6));
        SLAB_MASSES.put(Blocks.RED_SANDSTONE, new MassEntry(1200, 0.6));
        SLAB_MASSES.put(Blocks.SANDSTONE, new MassEntry(1200, 0.6));
        SLAB_MASSES.put(Blocks.SPRUCE_PLANKS, new MassEntry(250, 0.5));
        SLAB_MASSES.put(Blocks.STONE, new MassEntry(1250, 0.6));
        SLAB_MASSES.put(Blocks.WARPED_PLANKS, new MassEntry(250, 0.5));
    }

    private final RechiseledRegistrationImpl registration;
    private final JsonArray entries = new JsonArray();

    public RegistrationValkyrienSkiesMassGenerator(RechiseledRegistrationImpl registration, ResourceCache cache){
        super(registration.getModid(), cache);
        this.registration = registration;
    }

    @Override
    public void generate(){
        if(!this.registration.providersRegistered)
            return;

        for(RechiseledBlockBuilderImpl builder : this.registration.getBlockBuilders()){
            Block source = builder.getMiningTagsBlock();
            MassEntry mass = source == null ? null : MASSES.get(source);
            if(mass == null)
                continue;
            MassEntry stairsMass = STAIRS_MASSES.getOrDefault(source, new MassEntry(mass.mass() * STAIRS_RATIO, mass.friction()));
            MassEntry slabMass = SLAB_MASSES.getOrDefault(source, new MassEntry(mass.mass() * SLAB_RATIO, mass.friction()));

            if(builder.hasRegularVariant()){
                this.addEntry(builder.getRegularBlock(), mass);
                if(builder.hasStairs() && builder.getStairs().hasRegularVariant())
                    this.addEntry(builder.getStairs().getRegularBlock(), stairsMass);
                if(builder.hasSlabs() && builder.getSlabs().hasRegularVariant())
                    this.addEntry(builder.getSlabs().getRegularBlock(), slabMass);
            }
            if(builder.hasConnectingVariant()){
                this.addEntry(builder.getConnectingBlock(), mass);
                if(builder.hasStairs() && builder.getStairs().hasConnectingVariant())
                    this.addEntry(builder.getStairs().getConnectingBlock(), stairsMass);
                if(builder.hasSlabs() && builder.getSlabs().hasConnectingVariant())
                    this.addEntry(builder.getSlabs().getConnectingBlock(), slabMass);
            }
        }

        if(!this.entries.isEmpty())
            this.cache.trackToBeGeneratedResource(ResourceType.DATA, this.modid, "vs_mass", this.modid, ".json");
    }

    private void addEntry(Block block, MassEntry mass){
        // Skip vanilla blocks used as custom variants, Valkyrien Skies already knows their mass
        Identifier identifier = Registries.BLOCKS.getIdentifier(block);
        if(!identifier.getNamespace().equals(this.modid))
            return;

        JsonObject json = new JsonObject();
        json.addProperty("block", identifier.toString());
        json.addProperty("mass", mass.mass());
        json.addProperty("friction", mass.friction());
        this.entries.add(json);
    }

    @Override
    public void save(){
        if(!this.entries.isEmpty())
            this.cache.saveResource(ResourceType.DATA, GSON.toJson(this.entries).getBytes(StandardCharsets.UTF_8), this.modid, "vs_mass", this.modid, ".json");
    }

    @Override
    public String getName(){
        return "Registration Valkyrien Skies Mass Generator: " + this.modName;
    }

    private record MassEntry(double mass, double friction) {
    }
}
