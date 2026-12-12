package com.supermartijn642.rechiseled.data;

import com.supermartijn642.core.generator.ResourceCache;
import com.supermartijn642.core.generator.TagGenerator;
import com.supermartijn642.core.registry.Registries;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.registration.RechiseledBlockBuilderImpl;
import com.supermartijn642.rechiseled.registration.RechiseledRegistrationImpl;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import java.util.HashMap;
import java.util.Map;

public class RechiseledTagGenerator extends TagGenerator {

    private static final String[] PLANKS_TAGS = {"doors_materials", "paper_wall_center", "paper_wall_frame", "pillar_materials", "post_materials", "shingles_roof", "shingles_support", "slab_materials", "timber_frames_center", "timber_frames_frame", "trapdoors_materials", "wall_materials"};
    private static final String[] PLANKS_TYPES = {"acacia_planks", "birch_planks", "cherry_planks", "crimson_planks", "dark_oak_planks", "jungle_planks", "mangrove_planks", "oak_planks", "spruce_planks", "warped_planks"};
    private static final String[] METAL_TAGS = {"default", "all_brick_materials", "stairs_materials", "wall_materials"};
    private static final String[] METAL_TYPES = {"amethyst_block", "basalt", "blackstone", "bone_block", "coal_block", "diamond_block", "emerald_block", "gold_block", "iron_block", "lapis_block", "netherite_block", "netherrack", "obsidian", "redstone_block"};
    private static final String[] WALL_TAGS = {"default", "all_brick_materials", "wall_materials"};
    private static final String[] WALL_TYPES = {"end_stone", "purpur_block", "quartz_block"};
    private static final String[] BRICK_TAGS = {"default", "all_brick_materials"};
    private static final String[] BRICK_TYPES = {"andesite", "cobbled_deepslate", "cobblestone", "dark_prismarine", "diorite", "granite", "nether_bricks", "prismarine_bricks", "red_nether_bricks", "red_sandstone", "sandstone", "stone"};

    private static final Map<String,String[]> TYPE_TAGS = new HashMap<>();

    static{
        for(String type : PLANKS_TYPES)
            TYPE_TAGS.put(type, PLANKS_TAGS);
        for(String type : METAL_TYPES)
            TYPE_TAGS.put(type, METAL_TAGS);
        for(String type : WALL_TYPES)
            TYPE_TAGS.put(type, WALL_TAGS);
        for(String type : BRICK_TYPES)
            TYPE_TAGS.put(type, BRICK_TAGS);
        TYPE_TAGS.put("bamboo_planks", new String[]{"default", "wall_materials"});
        TYPE_TAGS.put("copper_block", new String[]{"copper", "stairs_materials"});
        TYPE_TAGS.put("glowstone", new String[]{"framed_light_center"});
    }

    public RechiseledTagGenerator(ResourceCache cache){
        super(Rechiseled.MODID, cache);
    }

    @Override
    public void generate(){
        for(RechiseledBlockBuilderImpl builder : ((RechiseledRegistrationImpl)Rechiseled.REGISTRATION).getBlockBuilders()){
            String[] tags = null;
            for(ResourceLocation tag : builder.getBlockTags()){
                if(tag.getNamespace().equals(Rechiseled.MODID) && TYPE_TAGS.containsKey(tag.getPath()))
                    tags = TYPE_TAGS.get(tag.getPath());
            }
            if(tags == null)
                continue;
            if(builder.hasRegularVariant())
                this.addBlock(tags, builder.getRegularBlock());
            if(builder.hasConnectingVariant())
                this.addBlock(tags, builder.getConnectingBlock());
        }
    }

    private void addBlock(String[] tags, Block block){
        ResourceLocation identifier = Registries.BLOCKS.getIdentifier(block);
        // Skip the vanilla blocks used as regular variants
        if(!identifier.getNamespace().equals(Rechiseled.MODID))
            return;
        for(String tag : tags)
            this.blockTag("domum_ornamentum", tag).addOptional(identifier);
    }

    @Override
    public String getName(){
        return "Rechiseled Tag Generator";
    }
}
