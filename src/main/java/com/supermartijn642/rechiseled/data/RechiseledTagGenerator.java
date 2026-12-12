package com.supermartijn642.rechiseled.data;

import com.supermartijn642.core.generator.ResourceCache;
import com.supermartijn642.core.generator.TagGenerator;
import com.supermartijn642.core.registry.Registries;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.registration.RechiseledBlockBuilderImpl;
import com.supermartijn642.rechiseled.registration.RechiseledRegistrationImpl;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RechiseledTagGenerator extends TagGenerator {

    private static final List<String> PLANKS = List.of("acacia_planks", "birch_planks", "cherry_planks", "crimson_planks", "dark_oak_planks", "jungle_planks", "mangrove_planks", "oak_planks", "spruce_planks", "warped_planks");
    private static final List<String> PLANK_TAGS = List.of("doors_materials", "paper_wall_center", "paper_wall_frame", "pillar_materials", "post_materials", "shingles_roof", "shingles_support", "slab_materials", "timber_frames_center", "timber_frames_frame", "trapdoors_materials", "wall_materials");
    private static final List<String> METALS = List.of("amethyst_block", "basalt", "blackstone", "bone_block", "coal_block", "copper_block", "diamond_block", "emerald_block", "gold_block", "iron_block", "lapis_block", "netherite_block", "netherrack", "obsidian", "redstone_block", "quartz_block");
    private static final List<String> WALLS = List.of("end_stone", "purpur_block");
    private static final List<String> DEFAULT_ONLY = List.of("andesite", "cobbled_deepslate", "cobblestone", "dark_prismarine", "diorite", "granite", "nether_bricks", "prismarine_bricks", "red_nether_bricks", "red_sandstone", "sandstone", "stone");

    // Domum Ornamentum material tags by the type tag of the Rechiseled block builders
    private static final Map<String,List<String>> TYPE_TAGS = new HashMap<>();

    static{
        for(String type : PLANKS)
            TYPE_TAGS.put(type, PLANK_TAGS);
        // Quartz blocks are in the forge storage blocks tag, which puts them in the stairs materials on 1.20.1
        for(String type : METALS)
            TYPE_TAGS.put(type, List.of("default", "all_brick_materials", "stairs_materials", "wall_materials"));
        for(String type : WALLS)
            TYPE_TAGS.put(type, List.of("default", "all_brick_materials", "wall_materials"));
        for(String type : DEFAULT_ONLY)
            TYPE_TAGS.put(type, List.of("default", "all_brick_materials"));
        TYPE_TAGS.put("bamboo_planks", List.of("default", "wall_materials"));
        TYPE_TAGS.put("glowstone", List.of("framed_light_center"));
    }

    public RechiseledTagGenerator(ResourceCache cache){
        super("domum_ornamentum", cache);
    }

    @Override
    public void generate(){
        for(RechiseledBlockBuilderImpl builder : ((RechiseledRegistrationImpl)Rechiseled.REGISTRATION).getBlockBuilders()){
            List<String> tags = null;
            for(ResourceLocation typeTag : builder.getBlockTags()){
                if(typeTag.getNamespace().equals(Rechiseled.MODID) && TYPE_TAGS.containsKey(typeTag.getPath()))
                    tags = TYPE_TAGS.get(typeTag.getPath());
            }
            if(tags == null)
                continue;

            List<Block> blocks = new ArrayList<>();
            if(builder.hasRegularVariant())
                blocks.add(builder.getRegularBlock());
            if(builder.hasConnectingVariant())
                blocks.add(builder.getConnectingBlock());
            for(Block block : blocks){
                ResourceLocation identifier = Registries.BLOCKS.getIdentifier(block);
                // Skip vanilla blocks used as regular variants
                if(!identifier.getNamespace().equals(Rechiseled.MODID))
                    continue;
                for(String tag : tags)
                    this.blockTag("domum_ornamentum", tag).addOptional(identifier);
            }
        }
    }

    @Override
    public String getName(){
        return "Rechiseled Tag Generator";
    }
}
