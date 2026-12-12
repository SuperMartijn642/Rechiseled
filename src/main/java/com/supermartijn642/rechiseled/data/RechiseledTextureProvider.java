package com.supermartijn642.rechiseled.data;

import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.api.ChiseledTextureProvider;
import com.supermartijn642.rechiseled.texture.TextureMappingTool;
import net.minecraft.data.DataGenerator;
import net.minecraft.resources.Identifier;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.List;

/**
 * Created 24/01/2022 by SuperMartijn642
 */
public class RechiseledTextureProvider extends ChiseledTextureProvider {

    private final List<String> copperBlockSuffixes;

    public RechiseledTextureProvider(DataGenerator generator, ExistingFileHelper existingFileHelper){
        super(Rechiseled.MODID, generator, existingFileHelper);
        this.copperBlockSuffixes = TextureMappingTool.getSuffixes("copper_block", existingFileHelper);
    }

    @Override
    protected void createTextures(){
        this.createPlankTextures(Identifier.fromNamespaceAndPath("minecraft", "block/acacia_planks"), "block/acacia_planks");
        this.createPlankTextures(Identifier.fromNamespaceAndPath("minecraft", "block/birch_planks"), "block/birch_planks");
        this.createPlankTextures(Identifier.fromNamespaceAndPath("minecraft", "block/crimson_planks"), "block/crimson_planks");
        this.createPlankTextures(Identifier.fromNamespaceAndPath("minecraft", "block/dark_oak_planks"), "block/dark_oak_planks");
        this.createPlankTextures(Identifier.fromNamespaceAndPath("minecraft", "block/jungle_planks"), "block/jungle_planks");
        this.createPlankTextures(Identifier.fromNamespaceAndPath("minecraft", "block/mangrove_planks"), "block/mangrove_planks");
        this.createPlankTextures(Identifier.fromNamespaceAndPath("minecraft", "block/spruce_planks"), "block/spruce_planks");
        this.createPlankTextures(Identifier.fromNamespaceAndPath("minecraft", "block/warped_planks"), "block/warped_planks");
        this.createPlankTextures(Identifier.fromNamespaceAndPath("minecraft", "block/bamboo_planks"), "block/bamboo_planks");
        this.createPlankTextures(Identifier.fromNamespaceAndPath("minecraft", "block/cherry_planks"), "block/cherry_planks");
        this.createPlankTextures(Identifier.fromNamespaceAndPath("minecraft", "block/pale_oak_planks"), "block/pale_oak_planks");
        this.createPlankTextures(Identifier.fromNamespaceAndPath("minecraft", "block/poplar_planks"), "block/poplar_planks");

        // Exposed, weathered, and oxidized copper blocks
        for(String suffix : this.copperBlockSuffixes){
            for(String stage : List.of("exposed", "weathered", "oxidized"))
                this.recolorTexture(Rechiseled.identifier("block/copper_block" + suffix), Identifier.fromNamespaceAndPath("minecraft", "block/" + stage + "_cut_copper"), "642:copper_block" + suffix + ":" + stage + ":a", "block/" + stage + "_copper_block" + suffix);
        }
    }
}
