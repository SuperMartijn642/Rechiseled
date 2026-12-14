package com.supermartijn642.rechiseled;

import com.supermartijn642.core.block.BlockProperties;
import com.supermartijn642.rechiseled.api.BaseChiselingRecipes;
import com.supermartijn642.rechiseled.api.blocks.BlockSpecification;
import com.supermartijn642.rechiseled.api.blocks.RechiseledBlockBuilder;
import com.supermartijn642.rechiseled.api.blocks.RechiseledBlockType;
import com.supermartijn642.rechiseled.registration.RechiseledBlockBuilderImpl;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopperCollection;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Created 18/04/2023 by SuperMartijn642
 */
@SuppressWarnings("unused")
public class RechiseledBlocks {

    // Amethyst block
    private static final Consumer<BlockProperties> AMETHYST_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.COLOR_PURPLE).destroyTime(1.5F).explosionResistance(1.5F).sound(BlockSoundSets.AMETHYST_BLOCK).requiresCorrectTool();
    private static final Consumer<RechiseledBlockBuilder> AMETHYST_CONFIGURER = b -> b.properties(AMETHYST_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.AMETHYST_BLOCK).recipe(BaseChiselingRecipes.AMETHYST_BLOCK).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).blockTag(BlockTags.CRYSTAL_SOUND_BLOCKS.location(), false).blockTag(BlockTags.VIBRATION_RESONATORS.location(), false).itemAndBlockTag(Rechiseled.identifier("amethyst_block")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("amethyst_block_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("amethyst_block_slabs")));
    public static final RechiseledBlockType AMETHYST_BLOCK_BEAMS = create("amethyst_block_beams", "Amethyst Beams").configure(AMETHYST_CONFIGURER).build();
    public static final RechiseledBlockType AMETHYST_BLOCK_BORDERED_DIAGONAL_TILES = create("amethyst_block_bordered_diagonal_tiles", "Bordered Diagonal Amethyst Tiles").configure(AMETHYST_CONFIGURER).build();
    public static final RechiseledBlockType AMETHYST_BLOCK_BRICKS = create("amethyst_block_bricks", "Amethyst Bricks").configure(AMETHYST_CONFIGURER).build();
    public static final RechiseledBlockType AMETHYST_BLOCK_CUT = create("amethyst_block_cut", "Cut Block of Amethyst").configure(AMETHYST_CONFIGURER).build();
    public static final RechiseledBlockType AMETHYST_BLOCK_DIAGONAL_TILES = create("amethyst_block_diagonal_tiles", "Diagonal Amethyst Tiles").configure(AMETHYST_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType AMETHYST_BLOCK_EDGED = create("amethyst_block_edged", "Edged Block of Amethyst").configure(AMETHYST_CONFIGURER).build();
    public static final RechiseledBlockType AMETHYST_BLOCK_JEWEL = create("amethyst_block_jewel", "Amethyst Jewel Block").configure(AMETHYST_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType AMETHYST_BLOCK_PILLAR = create("amethyst_block_pillar", "Amethyst Pillar").configure(AMETHYST_CONFIGURER).specification(BlockSpecification.PILLAR).build();
    public static final RechiseledBlockType AMETHYST_BLOCK_POLISHED = create("amethyst_block_polished", "Polished Block of Amethyst").configure(AMETHYST_CONFIGURER).build();
    public static final RechiseledBlockType AMETHYST_BLOCK_SHINY = create("amethyst_block_shiny", "Shiny Block of Amethyst").configure(AMETHYST_CONFIGURER).build();
    public static final RechiseledBlockType AMETHYST_BLOCK_SMOOTH = create("amethyst_block_smooth", "Smooth Amethyst").configure(AMETHYST_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType AMETHYST_BLOCK_TILES = create("amethyst_block_tiles", "Amethyst Tiles").configure(AMETHYST_CONFIGURER).build();
    // Acacia planks
    private static final Consumer<BlockProperties> ACACIA_PLANKS_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).destroyTime(2.0F).explosionResistance(3.0F).sound(BlockSoundSets.WOOD).ignitedByLava();
    private static final Consumer<RechiseledBlockBuilder> ACACIA_PLANKS_CONFIGURER = b -> b.properties(ACACIA_PLANKS_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.ACACIA_PLANKS).recipe(BaseChiselingRecipes.ACACIA_PLANKS).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("acacia_planks")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("acacia_planks_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("acacia_planks_slabs")));
    public static final RechiseledBlockType ACACIA_PLANKS_BEAMS = create("acacia_planks_beams", "Acacia Plank Beams").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_BRICK_PATTERN = create("acacia_planks_brick_pattern", "Acacia Plank Brick Pattern").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_BRICK_PAVING = create("acacia_planks_brick_paving", "Acacia Plank Brick Paving").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_BRICKS = create("acacia_planks_bricks", "Acacia Plank Bricks").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_CRATE = create("acacia_planks_crate", "Acacia Planks Crate").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_DIAGONAL_STRIPES = create("acacia_planks_diagonal_stripes", "Diagonal Acacia Plank Stripes").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_DIAGONAL_TILES = create("acacia_planks_diagonal_tiles", "Diagonal Acacia Plank Tiles").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_DOTTED = create("acacia_planks_dotted", "Dotted Acacia Planks").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_FLOORING = create("acacia_planks_flooring", "Acacia Plank Flooring").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_LARGE_TILES = create("acacia_planks_large_tiles", "Large Acacia Plank Tiles").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_MOSAIC = create("acacia_planks_mosaic", "Acacia Plank Mosaic").configure(ACACIA_PLANKS_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType ACACIA_PLANKS_PATTERN = create("acacia_planks_pattern", "Acacia Plank Pattern").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_ROTATED_BRICKS = create("acacia_planks_rotated_bricks", "Rotated Acacia Plank Bricks").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_SMALL_BRICKS = create("acacia_planks_small_bricks", "Small Acacia Plank Bricks").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_SMALL_TILES = create("acacia_planks_small_tiles", "Small Acacia Plank Tiles").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_SQUARES = create("acacia_planks_squares", "Acacia Plank Squares").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_TILES = create("acacia_planks_tiles", "Acacia Plank Tiles").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_WAVY = create("acacia_planks_wavy", "Wavy Acacia Planks").configure(ACACIA_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType ACACIA_PLANKS_WOVEN = create("acacia_planks_woven", "Woven Acacia Planks").configure(ACACIA_PLANKS_CONFIGURER).build();
    // Andesite
    private static final Consumer<BlockProperties> ANDESITE_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(1.5F).explosionResistance(6.0F);
    private static final Consumer<RechiseledBlockBuilder> ANDESITE_CONFIGURER = b -> b.properties(ANDESITE_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.POLISHED_ANDESITE).recipe(BaseChiselingRecipes.ANDESITE).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("andesite")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("andesite_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("andesite_slabs")));
    public static final RechiseledBlockType ANDESITE_BRICK_PATTERN = create("andesite_brick_pattern", "Andesite Brick Pattern").configure(ANDESITE_CONFIGURER).build();
    public static final RechiseledBlockType ANDESITE_BRICK_PAVING = create("andesite_brick_paving", "Andesite Brick Paving").configure(ANDESITE_CONFIGURER).build();
    public static final RechiseledBlockType ANDESITE_BRICKS = create("andesite_bricks", "Andesite Bricks").configure(ANDESITE_CONFIGURER).build();
    public static final RechiseledBlockType ANDESITE_DIAGONAL_BRICKS = create("andesite_diagonal_bricks", "Diagonal Andesite Bricks").configure(ANDESITE_CONFIGURER).build();
    public static final RechiseledBlockType ANDESITE_DOTTED = create("andesite_dotted", "Dotted Andesite").configure(ANDESITE_CONFIGURER).build();
    public static final RechiseledBlockType ANDESITE_PAVING = create("andesite_paving", "Andesite Paving").configure(ANDESITE_CONFIGURER).build();
    public static final RechiseledBlockType ANDESITE_POLISHED = create("andesite_polished", "Polished Andesite").configure(ANDESITE_CONFIGURER).regularVariant(() -> Blocks.POLISHED_ANDESITE, () -> Blocks.POLISHED_ANDESITE_STAIRS, () -> Blocks.POLISHED_ANDESITE_SLAB).build();
    public static final RechiseledBlockType ANDESITE_ROTATED_BRICKS = create("andesite_rotated_bricks", "Rotated Andesite Bricks").configure(ANDESITE_CONFIGURER).build();
    public static final RechiseledBlockType ANDESITE_SQUARES = create("andesite_squares", "Andesite Squares").configure(ANDESITE_CONFIGURER).build();
    public static final RechiseledBlockType ANDESITE_TILES = create("andesite_tiles", "Andesite Tiles").configure(ANDESITE_CONFIGURER).build();
    public static final RechiseledBlockType ANDESITE_WAVY = create("andesite_wavy", "Wavy Andesite").configure(ANDESITE_CONFIGURER).build();
    // Basalt
    private static final Consumer<BlockProperties> BASALT_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(1.25F).explosionResistance(4.2F).sound(BlockSoundSets.BASALT);
    private static final Consumer<RechiseledBlockBuilder> BASALT_CONFIGURER = b -> b.properties(BASALT_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.POLISHED_BASALT).recipe(BaseChiselingRecipes.BASALT).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("basalt")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("basalt_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("basalt_slabs")));
    public static final RechiseledBlockType BASALT_BEAMS = create("basalt_beams", "Basalt Beams").configure(BASALT_CONFIGURER).build();
    public static final RechiseledBlockType BASALT_BORDERED = create("basalt_bordered", "Bordered Basalt").configure(BASALT_CONFIGURER).build();
    public static final RechiseledBlockType BASALT_BORDERED_POLISHED = create("basalt_bordered_polished", "Bordered Polished Basalt").configure(BASALT_CONFIGURER).build();
    public static final RechiseledBlockType BASALT_BRICKS = create("basalt_bricks", "Basalt Bricks").configure(BASALT_CONFIGURER).build();
    public static final RechiseledBlockType BASALT_CHISELED_PIGLIN = create("basalt_chiseled_piglin", "Chiseled Basalt Piglin").configure(BASALT_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType BASALT_DIAGONAL_TILES = create("basalt_diagonal_tiles", "Diagonal Basalt Tiles").configure(BASALT_CONFIGURER).build();
    public static final RechiseledBlockType BASALT_PATTERN = create("basalt_pattern", "Basalt Pattern").configure(BASALT_CONFIGURER).build();
    public static final RechiseledBlockType BASALT_PATTERNED = create("basalt_patterned", "Patterned Basalt").configure(BASALT_CONFIGURER).build();
    public static final RechiseledBlockType BASALT_TILES = create("basalt_tiles", "Basalt Tiles").configure(BASALT_CONFIGURER).build();
    // Bamboo planks
    private static final Consumer<BlockProperties> BAMBOO_PLANKS_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASS).destroyTime(2.0F).explosionResistance(3.0F).sound(BlockSoundSets.BAMBOO_WOOD).ignitedByLava();
    private static final Consumer<RechiseledBlockBuilder> BAMBOO_PLANKS_CONFIGURER = b -> b.properties(BAMBOO_PLANKS_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.BAMBOO_PLANKS).recipe(BaseChiselingRecipes.BAMBOO_PLANKS).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("bamboo_planks")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("bamboo_planks_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("bamboo_planks_slabs")));
    public static final RechiseledBlockType BAMBOO_PLANKS_BEAMS = create("bamboo_planks_beams", "Bamboo Plank Beams").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_BRICK_PATTERN = create("bamboo_planks_brick_pattern", "Bamboo Plank Brick Pattern").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_BRICK_PAVING = create("bamboo_planks_brick_paving", "Bamboo Plank Brick Paving").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_BRICKS = create("bamboo_planks_bricks", "Bamboo Plank Bricks").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_CRATE = create("bamboo_planks_crate", "Bamboo Planks Crate").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_DIAGONAL_STRIPES = create("bamboo_planks_diagonal_stripes", "Diagonal Bamboo Plank Stripes").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_DIAGONAL_TILES = create("bamboo_planks_diagonal_tiles", "Diagonal Bamboo Plank Tiles").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_DOTTED = create("bamboo_planks_dotted", "Dotted Bamboo Planks").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_FLOORING = create("bamboo_planks_flooring", "Bamboo Plank Flooring").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_LARGE_TILES = create("bamboo_planks_large_tiles", "Large Bamboo Plank Tiles").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_PATTERN = create("bamboo_planks_pattern", "Bamboo Plank Pattern").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_ROTATED_BRICKS = create("bamboo_planks_rotated_bricks", "Rotated Bamboo Plank Bricks").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_SMALL_BRICKS = create("bamboo_planks_small_bricks", "Small Bamboo Plank Bricks").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_SMALL_TILES = create("bamboo_planks_small_tiles", "Small Bamboo Plank Tiles").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_SQUARES = create("bamboo_planks_squares", "Bamboo Plank Squares").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_TILES = create("bamboo_planks_tiles", "Bamboo Plank Tiles").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_WAVY = create("bamboo_planks_wavy", "Wavy Bamboo Planks").configure(BAMBOO_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BAMBOO_PLANKS_WOVEN = create("bamboo_planks_woven", "Woven Bamboo Planks").configure(BAMBOO_PLANKS_CONFIGURER).build();
    // Birch planks
    private static final Consumer<BlockProperties> BIRCH_PLANKS_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).destroyTime(2.0F).explosionResistance(3.0F).sound(BlockSoundSets.WOOD).ignitedByLava();
    private static final Consumer<RechiseledBlockBuilder> BIRCH_PLANKS_CONFIGURER = b -> b.properties(BIRCH_PLANKS_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.BIRCH_PLANKS).recipe(BaseChiselingRecipes.BIRCH_PLANKS).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("birch_planks")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("birch_planks_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("birch_planks_slabs")));
    public static final RechiseledBlockType BIRCH_PLANKS_BEAMS = create("birch_planks_beams", "Birch Plank Beams").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_BRICK_PATTERN = create("birch_planks_brick_pattern", "Birch Plank Brick Pattern").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_BRICK_PAVING = create("birch_planks_brick_paving", "Birch Plank Brick Paving").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_BRICKS = create("birch_planks_bricks", "Birch Plank Bricks").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_CRATE = create("birch_planks_crate", "Birch Planks Crate").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_DIAGONAL_STRIPES = create("birch_planks_diagonal_stripes", "Diagonal Birch Plank Stripes").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_DIAGONAL_TILES = create("birch_planks_diagonal_tiles", "Diagonal Birch Plank Tiles").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_DOTTED = create("birch_planks_dotted", "Dotted Birch Planks").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_FLOORING = create("birch_planks_flooring", "Birch Plank Flooring").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_LARGE_TILES = create("birch_planks_large_tiles", "Large Birch Plank Tiles").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_MOSAIC = create("birch_planks_mosaic", "Birch Plank Mosaic").configure(BIRCH_PLANKS_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType BIRCH_PLANKS_PATTERN = create("birch_planks_pattern", "Birch Plank Pattern").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_ROTATED_BRICKS = create("birch_planks_rotated_bricks", "Rotated Birch Plank Bricks").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_SMALL_BRICKS = create("birch_planks_small_bricks", "Small Birch Plank Bricks").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_SMALL_TILES = create("birch_planks_small_tiles", "Small Birch Plank Tiles").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_SQUARES = create("birch_planks_squares", "Birch Plank Squares").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_TILES = create("birch_planks_tiles", "Birch Plank Tiles").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_WAVY = create("birch_planks_wavy", "Wavy Birch Planks").configure(BIRCH_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType BIRCH_PLANKS_WOVEN = create("birch_planks_woven", "Woven Birch Planks").configure(BIRCH_PLANKS_CONFIGURER).build();
    // Blackstone
    private static final Consumer<BlockProperties> BLACKSTONE_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(2.0F).explosionResistance(6.0F);
    private static final Consumer<RechiseledBlockBuilder> BLACKSTONE_CONFIGURER = b -> b.properties(BLACKSTONE_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.POLISHED_BLACKSTONE).recipe(BaseChiselingRecipes.BLACKSTONE).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("blackstone")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("blackstone_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("blackstone_slabs")));
    public static final RechiseledBlockType BLACKSTONE_BRICK_PATTERN = create("blackstone_brick_pattern", "Blackstone Brick Pattern").configure(BLACKSTONE_CONFIGURER).build();
    public static final RechiseledBlockType BLACKSTONE_BRICK_PAVING = create("blackstone_brick_paving", "Blackstone Brick Paving").configure(BLACKSTONE_CONFIGURER).build();
    public static final RechiseledBlockType BLACKSTONE_DIAGONAL_BRICKS = create("blackstone_diagonal_bricks", "Diagonal Blackstone Bricks").configure(BLACKSTONE_CONFIGURER).build();
    public static final RechiseledBlockType BLACKSTONE_POLISHED = create("blackstone_polished", "Polished Blackstone").configure(BLACKSTONE_CONFIGURER).regularVariant(() -> Blocks.POLISHED_BLACKSTONE, () -> Blocks.POLISHED_BLACKSTONE_STAIRS, () -> Blocks.POLISHED_BLACKSTONE_SLAB).build();
    public static final RechiseledBlockType BLACKSTONE_TILES = create("blackstone_tiles", "Blackstone Tiles").configure(BLACKSTONE_CONFIGURER).build();
    public static final RechiseledBlockType BLACKSTONE_ROTATED_BRICKS = create("blackstone_rotated_bricks", "Rotated Blackstone Bricks").configure(BLACKSTONE_CONFIGURER).build();
    // Blue ice
    private static final Consumer<BlockProperties> BLUE_ICE_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.ICE).strength(2.8F).friction(0.989F).sound(BlockSoundSets.BLUE_ICE);
    private static final Consumer<RechiseledBlockBuilder> BLUE_ICE_CONFIGURER = b -> b.properties(BLUE_ICE_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.BLUE_ICE).recipe(BaseChiselingRecipes.BLUE_ICE).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("blue_ice")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("blue_ice_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("blue_ice_slabs")));
    public static final RechiseledBlockType BLUE_ICE_BORDERED = create("blue_ice_bordered", "Bordered Blue Ice").configure(BLUE_ICE_CONFIGURER).build();
    public static final RechiseledBlockType BLUE_ICE_BRICKS = create("blue_ice_bricks", "Blue Ice Bricks").configure(BLUE_ICE_CONFIGURER).build();
    public static final RechiseledBlockType BLUE_ICE_CHISELED = create("blue_ice_chiseled", "Chiseled Blue Ice").configure(BLUE_ICE_CONFIGURER).build();
    public static final RechiseledBlockType BLUE_ICE_CONE = create("blue_ice_cone", "Blue Ice Cone").configure(BLUE_ICE_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType BLUE_ICE_CRACKED = create("blue_ice_cracked", "Cracked Blue Ice").configure(BLUE_ICE_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType BLUE_ICE_PATTERNED = create("blue_ice_patterned", "Patterned Blue Ice").configure(BLUE_ICE_CONFIGURER).build();
    public static final RechiseledBlockType BLUE_ICE_PILLAR = create("blue_ice_pillar", "Blue Ice Pillar").configure(BLUE_ICE_CONFIGURER).specification(BlockSpecification.PILLAR).build();
    public static final RechiseledBlockType BLUE_ICE_ROCKY = create("blue_ice_rocky", "Rocky Blue Ice").configure(BLUE_ICE_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType BLUE_ICE_SLANTED_TILES = create("blue_ice_slanted_tiles", "Slanted Blue Ice Tiles").configure(BLUE_ICE_CONFIGURER).build();
    public static final RechiseledBlockType BLUE_ICE_TILES = create("blue_ice_tiles", "Blue Ice Tiles").configure(BLUE_ICE_CONFIGURER).build();
    // Bone block
    private static final Consumer<BlockProperties> BONE_BLOCK_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.SAND).instrument(NoteBlockInstrument.XYLOPHONE).requiresCorrectTool().strength(2.0F).sound(BlockSoundSets.BONE_BLOCK);
    private static final Consumer<RechiseledBlockBuilder> BONE_BLOCK_CONFIGURER = b -> b.properties(BONE_BLOCK_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.BONE_BLOCK).recipe(BaseChiselingRecipes.BONE_BLOCK).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("bone_block")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("bone_block_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("bone_block_slabs")));
    public static final RechiseledBlockType BONE_BLOCK_BORDERED = create("bone_block_bordered", "Bordered Bone Block").configure(BONE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType BONE_BLOCK_BUNDLED = create("bone_block_bundled", "Bundled Bone Block").configure(BONE_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType BONE_BLOCK_CHISELED = create("bone_block_chiseled", "Chiseled Bone Block").configure(BONE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType BONE_BLOCK_CONNECTING = create("bone_block_connecting", "Bone Block").configure(BONE_BLOCK_CONFIGURER).specification(BlockSpecification.PILLAR).regularVariant(() -> Blocks.BONE_BLOCK).build();
    public static final RechiseledBlockType BONE_BLOCK_CRACKED = create("bone_block_cracked", "Cracked Bone Block").configure(BONE_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType BONE_BLOCK_DECORATED = create("bone_block_decorated", "Decorated Bone Block").configure(BONE_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType BONE_BLOCK_DECORATED_BORDERED = create("bone_block_decorated_bordered", "Bordered Decorated Bone Block").configure(BONE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType BONE_BLOCK_INVERTED_TILES = create("bone_block_inverted_tiles", "Inverted Bone Block Tiles").configure(BONE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType BONE_BLOCK_PATTERNED = create("bone_block_patterned", "Patterned Bone Block").configure(BONE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType BONE_BLOCK_PILLAR = create("bone_block_pillar", "Bone Block Pillar").configure(BONE_BLOCK_CONFIGURER).specification(BlockSpecification.PILLAR).build();
    public static final RechiseledBlockType BONE_BLOCK_RIB = create("bone_block_rib", "Bone Block Ribs").configure(BONE_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType BONE_BLOCK_SKULL = create("bone_block_skull", "Bone Block Skull").configure(BONE_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType BONE_BLOCK_SMOOTH = create("bone_block_smooth", "Smooth Bone Block").configure(BONE_BLOCK_CONFIGURER).noConnectingVariant().build();
    // Cherry planks
    private static final Consumer<BlockProperties> CHERRY_PLANKS_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASS).destroyTime(2.0F).explosionResistance(3.0F).sound(BlockSoundSets.CHERRY_WOOD).ignitedByLava();
    private static final Consumer<RechiseledBlockBuilder> CHERRY_PLANKS_CONFIGURER = b -> b.properties(CHERRY_PLANKS_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.CHERRY_PLANKS).recipe(BaseChiselingRecipes.CHERRY_PLANKS).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("cherry_planks")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("cherry_planks_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("cherry_planks_slabs")));
    public static final RechiseledBlockType CHERRY_PLANKS_BEAMS = create("cherry_planks_beams", "Cherry Plank Beams").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_BRICK_PATTERN = create("cherry_planks_brick_pattern", "Cherry Plank Brick Pattern").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_BRICK_PAVING = create("cherry_planks_brick_paving", "Cherry Plank Brick Paving").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_BRICKS = create("cherry_planks_bricks", "Cherry Plank Bricks").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_CRATE = create("cherry_planks_crate", "Cherry Planks Crate").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_DIAGONAL_STRIPES = create("cherry_planks_diagonal_stripes", "Diagonal Cherry Plank Stripes").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_DIAGONAL_TILES = create("cherry_planks_diagonal_tiles", "Diagonal Cherry Plank Tiles").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_DOTTED = create("cherry_planks_dotted", "Dotted Cherry Planks").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_FLOORING = create("cherry_planks_flooring", "Cherry Plank Flooring").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_LARGE_TILES = create("cherry_planks_large_tiles", "Large Cherry Plank Tiles").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_MOSAIC = create("cherry_planks_mosaic", "Cherry Plank Mosaic").configure(CHERRY_PLANKS_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType CHERRY_PLANKS_PATTERN = create("cherry_planks_pattern", "Cherry Plank Pattern").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_ROTATED_BRICKS = create("cherry_planks_rotated_bricks", "Rotated Cherry Plank Bricks").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_SMALL_BRICKS = create("cherry_planks_small_bricks", "Small Cherry Plank Bricks").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_SMALL_TILES = create("cherry_planks_small_tiles", "Small Cherry Plank Tiles").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_SQUARES = create("cherry_planks_squares", "Cherry Plank Squares").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_TILES = create("cherry_planks_tiles", "Cherry Plank Tiles").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_WAVY = create("cherry_planks_wavy", "Wavy Cherry Planks").configure(CHERRY_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CHERRY_PLANKS_WOVEN = create("cherry_planks_woven", "Woven Cherry Planks").configure(CHERRY_PLANKS_CONFIGURER).build();
    // Coal block
    private static final Consumer<BlockProperties> COAL_BLOCK_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(5.0F).explosionResistance(6.0F);
    private static final Consumer<RechiseledBlockBuilder> COAL_BLOCK_CONFIGURER = b -> b.properties(COAL_BLOCK_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.COAL_BLOCK).recipe(BaseChiselingRecipes.COAL_BLOCK).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("coal_block")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("coal_block_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("coal_block_slabs")));
    public static final RechiseledBlockType COAL_BLOCK_CARVED = create("coal_block_carved", "Carved Block of Coal").configure(COAL_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType COAL_BLOCK_CHISELED = create("coal_block_chiseled", "Chiseled Block of Coal").configure(COAL_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType COAL_BLOCK_CIRCLES = create("coal_block_circles", "Coal Block Circles").configure(COAL_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType COAL_BLOCK_COMPACTED = create("coal_block_compacted", "Compacted Block of Coal").configure(COAL_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType COAL_BLOCK_OVALS = create("coal_block_ovals", "Coal Block Ovals").configure(COAL_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType COAL_BLOCK_PATTERN = create("coal_block_pattern", "Coal Block Pattern").configure(COAL_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType COAL_BLOCK_PILLAR = create("coal_block_pillar", "Coal Block Pillar").configure(COAL_BLOCK_CONFIGURER).specification(BlockSpecification.PILLAR).build();
    public static final RechiseledBlockType COAL_BLOCK_POLISHED = create("coal_block_polished", "Polished Block of Coal").configure(COAL_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType COAL_BLOCK_ROTATED_BRICKS = create("coal_block_rotated_bricks", "Rotated Coal Bricks").configure(COAL_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType COAL_BLOCK_SMALL_TILES = create("coal_block_small_tiles", "Small Coal Block Tiles").configure(COAL_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType COAL_BLOCK_STRIPES = create("coal_block_stripes", "Coal Block Stripes").configure(COAL_BLOCK_CONFIGURER).build();
    // Cobbled deepslate
    private static final Consumer<BlockProperties> COBBLED_DEEPSLATE_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(3.5F).explosionResistance(6.0F).sound(BlockSoundSets.DEEPSLATE);
    private static final Consumer<RechiseledBlockBuilder> COBBLED_DEEPSLATE_CONFIGURER = b -> b.properties(COBBLED_DEEPSLATE_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.COBBLED_DEEPSLATE).recipe(BaseChiselingRecipes.COBBLED_DEEPSLATE).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("cobbled_deepslate")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("cobbled_deepslate_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("cobbled_deepslate_slabs")));
    public static final RechiseledBlockType COBBLED_DEEPSLATE_BEAMS = create("cobbled_deepslate_beams", "Cobbled Deepslate Beams").configure(COBBLED_DEEPSLATE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLED_DEEPSLATE_BRICK_PATTERN = create("cobbled_deepslate_brick_pattern", "Cobbled Deepslate Brick Pattern").configure(COBBLED_DEEPSLATE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLED_DEEPSLATE_BRICK_PAVING = create("cobbled_deepslate_brick_paving", "Cobbled Deepslate Brick Paving").configure(COBBLED_DEEPSLATE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLED_DEEPSLATE_BRICKS = create("cobbled_deepslate_bricks", "Cobbled Deepslate Bricks").configure(COBBLED_DEEPSLATE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLED_DEEPSLATE_LARGE_TILES = create("cobbled_deepslate_large_tiles", "Large Cobbled Deepslate Tiles").configure(COBBLED_DEEPSLATE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLED_DEEPSLATE_PAVING = create("cobbled_deepslate_paving", "Cobbled Deepslate Paving").configure(COBBLED_DEEPSLATE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLED_DEEPSLATE_PILLAR = create("cobbled_deepslate_pillar", "Cobbled Deepslate Pillar").configure(COBBLED_DEEPSLATE_CONFIGURER).specification(BlockSpecification.PILLAR).build();
    public static final RechiseledBlockType COBBLED_DEEPSLATE_PULVERIZED = create("cobbled_deepslate_pulverized", "Pulverized Cobbled Deepslate").configure(COBBLED_DEEPSLATE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLED_DEEPSLATE_ROTATED_BRICKS = create("cobbled_deepslate_rotated_bricks", "Rotated Cobbled Deepslate Bricks").configure(COBBLED_DEEPSLATE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLED_DEEPSLATE_SMALL_TILES = create("cobbled_deepslate_small_tiles", "Small Cobbled Deepslate Tiles").configure(COBBLED_DEEPSLATE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLED_DEEPSLATE_SQUARES = create("cobbled_deepslate_squares", "Cobbled Deepslate Squares").configure(COBBLED_DEEPSLATE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLED_DEEPSLATE_STRIPES = create("cobbled_deepslate_stripes", "Cobbled Deepslate Stripes").configure(COBBLED_DEEPSLATE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLED_DEEPSLATE_TILES = create("cobbled_deepslate_tiles", "Cobbled Deepslate Tiles").configure(COBBLED_DEEPSLATE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLED_DEEPSLATE_WORN_STRIPES = create("cobbled_deepslate_worn_stripes", "Weathered Cobbled Deepslate Stripes").configure(COBBLED_DEEPSLATE_CONFIGURER).build();
    // Cobblestone
    private static final Consumer<BlockProperties> COBBLESTONE_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(2.0F).explosionResistance(6.0F);
    private static final Consumer<RechiseledBlockBuilder> COBBLESTONE_CONFIGURER = b -> b.properties(COBBLESTONE_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.COBBLESTONE).recipe(BaseChiselingRecipes.COBBLESTONE).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("cobblestone")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("cobblestone_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("cobblestone_slabs")));
    public static final RechiseledBlockType COBBLESTONE_BEAMS = create("cobblestone_beams", "Cobblestone Beams").configure(COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLESTONE_BRICK_PATTERN = create("cobblestone_brick_pattern", "Cobblestone Brick Pattern").configure(COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLESTONE_BRICK_PAVING = create("cobblestone_brick_paving", "Cobblestone Brick Paving").configure(COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLESTONE_CHISELED_BORDER = create("cobblestone_chiseled_border", "Chiseled Bordered Cobblestone").configure(COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLESTONE_CROSSES = create("cobblestone_crosses", "Cobblestone Crosses").configure(COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLESTONE_DENTED = create("cobblestone_dented", "Dented Cobblestone").configure(COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLESTONE_INVERTED_DENTED = create("cobblestone_inverted_dented", "Inverted Dented Cobblestone").configure(COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLESTONE_LARGE_SQUARES = create("cobblestone_large_squares", "Large Cobblestone Squares").configure(COBBLESTONE_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType COBBLESTONE_PAVING = create("cobblestone_paving", "Cobblestone Paving").configure(COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLESTONE_PILLAR = create("cobblestone_pillar", "Cobblestone Pillar").configure(COBBLESTONE_CONFIGURER).specification(BlockSpecification.PILLAR).build();
    public static final RechiseledBlockType COBBLESTONE_POLISHED = create("cobblestone_polished", "Polished Cobblestone").configure(COBBLESTONE_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType COBBLESTONE_PULVERIZED = create("cobblestone_pulverized", "Pulverized Cobblestone").configure(COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLESTONE_ROTATED_BRICKS = create("cobblestone_rotated_bricks", "Rotated Cobblestone Bricks").configure(COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLESTONE_SHEARED = create("cobblestone_sheared", "Sheared Cobblestone").configure(COBBLESTONE_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType COBBLESTONE_SMALL_TILES = create("cobblestone_small_tiles", "Small Cobblestone Tiles").configure(COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLESTONE_SQUARES = create("cobblestone_squares", "Cobblestone Squares").configure(COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLESTONE_STRIPES = create("cobblestone_stripes", "Cobblestone Stripes").configure(COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLESTONE_TILES = create("cobblestone_tiles", "Cobblestone Tiles").configure(COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType COBBLESTONE_WORN_STRIPES = create("cobblestone_worn_stripes", "Weathered Cobblestone Stripes").configure(COBBLESTONE_CONFIGURER).build();
    // Copper block
    private static final Consumer<BlockProperties> COPPER_BLOCK_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.COLOR_ORANGE).requiresCorrectTool().destroyTime(3.0F).explosionResistance(6.0F).sound(BlockSoundSets.COPPER);
    private static final WeatheringCopperCollection<CopperStage> COPPER_BLOCK_STAGES = new WeatheringCopperCollection<>(
        new WeatheringCopperCollection.ByState<>(
            new CopperStage(WeatheringCopper.WeatherState.UNAFFECTED, false, BaseChiselingRecipes.COPPER_BLOCK, ""),
            new CopperStage(WeatheringCopper.WeatherState.EXPOSED, false, BaseChiselingRecipes.EXPOSED_COPPER_BLOCK, "Exposed "),
            new CopperStage(WeatheringCopper.WeatherState.WEATHERED, false, BaseChiselingRecipes.WEATHERED_COPPER_BLOCK, "Weathered "),
            new CopperStage(WeatheringCopper.WeatherState.OXIDIZED, false, BaseChiselingRecipes.OXIDIZED_COPPER_BLOCK, "Oxidized ")
        ),
        new WeatheringCopperCollection.ByState<>(
            new CopperStage(WeatheringCopper.WeatherState.UNAFFECTED, true, BaseChiselingRecipes.WAXED_COPPER_BLOCK, "Waxed "),
            new CopperStage(WeatheringCopper.WeatherState.EXPOSED, true, BaseChiselingRecipes.WAXED_EXPOSED_COPPER_BLOCK, "Waxed Exposed "),
            new CopperStage(WeatheringCopper.WeatherState.WEATHERED, true, BaseChiselingRecipes.WAXED_WEATHERED_COPPER_BLOCK, "Waxed Weathered "),
            new CopperStage(WeatheringCopper.WeatherState.OXIDIZED, true, BaseChiselingRecipes.WAXED_OXIDIZED_COPPER_BLOCK, "Waxed Oxidized ")
        )
    );
    private static final WeatheringCopperCollection.ByState<MapColor> COPPER_BLOCK_MAP_COLORS = new WeatheringCopperCollection.ByState<>(MapColor.COLOR_ORANGE, MapColor.TERRACOTTA_LIGHT_GRAY, MapColor.WARPED_STEM, MapColor.WARPED_NYLIUM);
    private static final List<CopperShape> COPPER_BLOCK_SHAPES = new ArrayList<>();
    public static final RechiseledBlockType COPPER_BLOCK_BARS = copper("copper_block_bars", "Copper Bars Block", b -> {});
    public static final RechiseledBlockType COPPER_BLOCK_CIRCLES = copper("copper_block_circles", "Copper Block Circles", b -> {});
    public static final RechiseledBlockType COPPER_BLOCK_CONE = copper("copper_block_cone", "Copper Cone Block", RechiseledBlockBuilder::noConnectingVariant);
    public static final RechiseledBlockType COPPER_BLOCK_GEARS = copper("copper_block_gears", "Copper Block Gears", b -> {});
    public static final RechiseledBlockType COPPER_BLOCK_LINES = copper("copper_block_lines", "Copper Block Lines", b -> {});
    public static final RechiseledBlockType COPPER_BLOCK_PATTERN = copper("copper_block_pattern", "Copper Block Pattern", b -> {});
    public static final RechiseledBlockType COPPER_BLOCK_PILLAR = copper("copper_block_pillar", "Copper Block Pillar", b -> b.specification(BlockSpecification.PILLAR));
    public static final RechiseledBlockType COPPER_BLOCK_POLISHED = copper("copper_block_polished", "Polished Block of Copper", b -> {});
    public static final RechiseledBlockType COPPER_BLOCK_SHAFTS = copper("copper_block_shafts", "Copper Shafts Block", b -> {});
    public static final RechiseledBlockType COPPER_BLOCK_SMALL_BRICKS = copper("copper_block_small_bricks", "Small Copper Bricks", b -> {});
    public static final RechiseledBlockType COPPER_BLOCK_SMOOTH = copper("copper_block_smooth", "Smooth Block of Copper", RechiseledBlockBuilder::noConnectingVariant);
    private static final List<WeatheringCopperCollection<RechiseledBlockType>> COPPER_BLOCKS = createCopperStages();
    private static Map<Block,Block> copperOxidations, copperOxidationReversals, copperWaxings, copperWaxingReversals;
    // Crimson planks
    private static final Consumer<BlockProperties> CRIMSON_PLANKS_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.CRIMSON_STEM).instrument(NoteBlockInstrument.BASS).destroyTime(2.0F).explosionResistance(3.0F).sound(BlockSoundSets.NETHER_WOOD);
    private static final Consumer<RechiseledBlockBuilder> CRIMSON_PLANKS_CONFIGURER = b -> b.properties(CRIMSON_PLANKS_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.CRIMSON_PLANKS).recipe(BaseChiselingRecipes.CRIMSON_PLANKS).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("crimson_planks")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("crimson_planks_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("crimson_planks_slabs")));
    public static final RechiseledBlockType CRIMSON_PLANKS_BEAMS = create("crimson_planks_beams", "Crimson Plank Beams").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_BRICK_PATTERN = create("crimson_planks_brick_pattern", "Crimson Plank Brick Pattern").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_BRICK_PAVING = create("crimson_planks_brick_paving", "Crimson Plank Brick Paving").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_BRICKS = create("crimson_planks_bricks", "Crimson Plank Bricks").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_CRATE = create("crimson_planks_crate", "Crimson Planks Crate").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_DIAGONAL_STRIPES = create("crimson_planks_diagonal_stripes", "Diagonal Crimson Plank Stripes").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_DIAGONAL_TILES = create("crimson_planks_diagonal_tiles", "Diagonal Crimson Plank Tiles").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_DOTTED = create("crimson_planks_dotted", "Dotted Crimson Planks").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_FLOORING = create("crimson_planks_flooring", "Crimson Plank Flooring").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_LARGE_TILES = create("crimson_planks_large_tiles", "Large Crimson Plank Tiles").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_MOSAIC = create("crimson_planks_mosaic", "Crimson Plank Mosaic").configure(CRIMSON_PLANKS_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType CRIMSON_PLANKS_PATTERN = create("crimson_planks_pattern", "Crimson Plank Pattern").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_ROTATED_BRICKS = create("crimson_planks_rotated_bricks", "Rotated Crimson Plank Bricks").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_SMALL_BRICKS = create("crimson_planks_small_bricks", "Small Crimson Plank Bricks").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_SMALL_TILES = create("crimson_planks_small_tiles", "Small Crimson Plank Tiles").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_SQUARES = create("crimson_planks_squares", "Crimson Plank Squares").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_TILES = create("crimson_planks_tiles", "Crimson Plank Tiles").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_WAVY = create("crimson_planks_wavy", "Wavy Crimson Planks").configure(CRIMSON_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType CRIMSON_PLANKS_WOVEN = create("crimson_planks_woven", "Woven Crimson Planks").configure(CRIMSON_PLANKS_CONFIGURER).build();
    // Dark oak planks
    private static final Consumer<BlockProperties> DARK_OAK_PLANKS_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS).destroyTime(2.0F).explosionResistance(3.0F).sound(BlockSoundSets.WOOD).ignitedByLava();
    private static final Consumer<RechiseledBlockBuilder> DARK_OAK_PLANKS_CONFIGURER = b -> b.properties(DARK_OAK_PLANKS_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.DARK_OAK_PLANKS).recipe(BaseChiselingRecipes.DARK_OAK_PLANKS).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("dark_oak_planks")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("dark_oak_planks_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("dark_oak_planks_slabs")));
    public static final RechiseledBlockType DARK_OAK_PLANKS_BEAMS = create("dark_oak_planks_beams", "Dark Oak Plank Beams").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_BRICK_PATTERN = create("dark_oak_planks_brick_pattern", "Dark Oak Plank Brick Pattern").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_BRICK_PAVING = create("dark_oak_planks_brick_paving", "Dark Oak Plank Brick Paving").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_BRICKS = create("dark_oak_planks_bricks", "Dark Oak Plank Bricks").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_CRATE = create("dark_oak_planks_crate", "Dark Oak Planks Crate").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_DIAGONAL_STRIPES = create("dark_oak_planks_diagonal_stripes", "Diagonal Dark Oak Plank Stripes").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_DIAGONAL_TILES = create("dark_oak_planks_diagonal_tiles", "Diagonal Dark Oak Plank Tiles").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_DOTTED = create("dark_oak_planks_dotted", "Dotted Dark Oak Planks").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_FLOORING = create("dark_oak_planks_flooring", "Dark Oak Plank Flooring").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_LARGE_TILES = create("dark_oak_planks_large_tiles", "Large Dark Oak Plank Tiles").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_MOSAIC = create("dark_oak_planks_mosaic", "Dark Oak Plank Mosaic").configure(DARK_OAK_PLANKS_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_PATTERN = create("dark_oak_planks_pattern", "Dark Oak Plank Pattern").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_ROTATED_BRICKS = create("dark_oak_planks_rotated_bricks", "Rotated Dark Oak Plank Bricks").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_SMALL_BRICKS = create("dark_oak_planks_small_bricks", "Small Dark Oak Plank Bricks").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_SMALL_TILES = create("dark_oak_planks_small_tiles", "Small Dark Oak Plank Tiles").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_SQUARES = create("dark_oak_planks_squares", "Dark Oak Plank Squares").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_TILES = create("dark_oak_planks_tiles", "Dark Oak Plank Tiles").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_WAVY = create("dark_oak_planks_wavy", "Wavy Dark Oak Planks").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType DARK_OAK_PLANKS_WOVEN = create("dark_oak_planks_woven", "Woven Dark Oak Planks").configure(DARK_OAK_PLANKS_CONFIGURER).build();
    // Dark prismarine
    private static final Consumer<BlockProperties> DARK_PRISMARINE_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.DIAMOND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(1.5F).explosionResistance(6.0F);
    private static final Consumer<RechiseledBlockBuilder> DARK_PRISMARINE_CONFIGURER = b -> b.properties(DARK_PRISMARINE_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.DARK_PRISMARINE).recipe(BaseChiselingRecipes.DARK_PRISMARINE).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).blockTag(BlockTags.CONDUIT_EFFECT_BLOCK.location(), false).itemAndBlockTag(Rechiseled.identifier("dark_prismarine")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("dark_prismarine_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("dark_prismarine_slabs")));
    public static final RechiseledBlockType DARK_PRISMARINE_BEAMS = create("dark_prismarine_beams", "Dark Prismarine Beams").configure(DARK_PRISMARINE_CONFIGURER).build();
    public static final RechiseledBlockType DARK_PRISMARINE_BRICK_PAVING = create("dark_prismarine_brick_paving", "Dark Prismarine Brick Paving").configure(DARK_PRISMARINE_CONFIGURER).build();
    public static final RechiseledBlockType DARK_PRISMARINE_BRICKS = create("dark_prismarine_bricks", "Dark Prismarine Bricks").configure(DARK_PRISMARINE_CONFIGURER).build();
    public static final RechiseledBlockType DARK_PRISMARINE_DOTTED = create("dark_prismarine_dotted", "Dotted Dark Prismarine").configure(DARK_PRISMARINE_CONFIGURER).build();
    public static final RechiseledBlockType DARK_PRISMARINE_FABRIC = create("dark_prismarine_fabric", "Dark Prismarine Fabric").configure(DARK_PRISMARINE_CONFIGURER).build();
    public static final RechiseledBlockType DARK_PRISMARINE_LARGE_TILES = create("dark_prismarine_large_tiles", "Large Dark Prismarine Tiles").configure(DARK_PRISMARINE_CONFIGURER).build();
    public static final RechiseledBlockType DARK_PRISMARINE_ROTATED_BRICKS = create("dark_prismarine_rotated_bricks", "Rotated Dark Prismarine Bricks").configure(DARK_PRISMARINE_CONFIGURER).build();
    public static final RechiseledBlockType DARK_PRISMARINE_ROWS = create("dark_prismarine_rows", "Dark Prismarine Rows").configure(DARK_PRISMARINE_CONFIGURER).build();
    public static final RechiseledBlockType DARK_PRISMARINE_SQUARES = create("dark_prismarine_squares", "Dark Prismarine Squares").configure(DARK_PRISMARINE_CONFIGURER).build();
    public static final RechiseledBlockType DARK_PRISMARINE_TILES = create("dark_prismarine_tiles", "Dark Prismarine Tiles").configure(DARK_PRISMARINE_CONFIGURER).build();
    public static final RechiseledBlockType DARK_PRISMARINE_WAVY = create("dark_prismarine_wavy", "Wavy Dark Prismarine").configure(DARK_PRISMARINE_CONFIGURER).build();
    public static final RechiseledBlockType DARK_PRISMARINE_WOVEN = create("dark_prismarine_woven", "Woven Dark Prismarine").configure(DARK_PRISMARINE_CONFIGURER).build();
    // Diamond block
    private static final Consumer<BlockProperties> DIAMOND_BLOCK_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.DIAMOND).requiresCorrectTool().destroyTime(5.0F).explosionResistance(6.0F).sound(BlockSoundSets.METAL);
    private static final Consumer<RechiseledBlockBuilder> DIAMOND_BLOCK_CONFIGURER = b -> b.properties(DIAMOND_BLOCK_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.DIAMOND_BLOCK).recipe(BaseChiselingRecipes.DIAMOND_BLOCK).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).blockTag(BlockTags.BEACON_BASE_BLOCKS.location(), false).itemAndBlockTag(Rechiseled.identifier("diamond_block")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("diamond_block_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("diamond_block_slabs")));
    public static final RechiseledBlockType DIAMOND_BLOCK_CHISELED = create("diamond_block_chiseled", "Chiseled Block of Diamond").configure(DIAMOND_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType DIAMOND_BLOCK_CHISELED_CUBES = create("diamond_block_chiseled_cubes", "Chiseled Diamond Block Cubes").configure(DIAMOND_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType DIAMOND_BLOCK_CONNECTING = create("diamond_block_connecting", "Block of Diamonds").configure(DIAMOND_BLOCK_CONFIGURER).regularVariant(() -> Blocks.DIAMOND_BLOCK).build();
    public static final RechiseledBlockType DIAMOND_BLOCK_DIAGONAL_TILES = create("diamond_block_diagonal_tiles", "Diagonal Diamond Tiles").configure(DIAMOND_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType DIAMOND_BLOCK_GRID = create("diamond_block_grid", "Diamond Grid Block").configure(DIAMOND_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType DIAMOND_BLOCK_JEWEL_BLOCK = create("diamond_block_jewel_block", "Diamond Jewel Block").configure(DIAMOND_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType DIAMOND_BLOCK_POLISHED = create("diamond_block_polished", "Polished Block of Diamond").configure(DIAMOND_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType DIAMOND_BLOCK_RHOMBUSES = create("diamond_block_rhombuses", "Diamond Block Rhombuses").configure(DIAMOND_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType DIAMOND_BLOCK_SHINY = create("diamond_block_shiny", "Shiny Block of Diamond").configure(DIAMOND_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType DIAMOND_BLOCK_SHINY_BORDERED = create("diamond_block_shiny_bordered", "Bordered Shiny Block of Diamond").configure(DIAMOND_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType DIAMOND_BLOCK_SMALL_TILES = create("diamond_block_small_tiles", "Small Diamond Tiles").configure(DIAMOND_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType DIAMOND_BLOCK_SMOOTH = create("diamond_block_smooth", "Smooth Block of Diamond").configure(DIAMOND_BLOCK_CONFIGURER).noConnectingVariant().build();
    // Diorite
    private static final Consumer<BlockProperties> DIORITE_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(1.5F).explosionResistance(6.0F);
    private static final Consumer<RechiseledBlockBuilder> DIORITE_CONFIGURER = b -> b.properties(DIORITE_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.POLISHED_DIORITE).recipe(BaseChiselingRecipes.DIORITE).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("diorite")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("diorite_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("diorite_slabs")));
    public static final RechiseledBlockType DIORITE_BRICK_PATTERN = create("diorite_brick_pattern", "Diorite Brick Pattern").configure(DIORITE_CONFIGURER).build();
    public static final RechiseledBlockType DIORITE_BRICK_PAVING = create("diorite_brick_paving", "Diorite Brick Paving").configure(DIORITE_CONFIGURER).build();
    public static final RechiseledBlockType DIORITE_BRICKS = create("diorite_bricks", "Diorite Bricks").configure(DIORITE_CONFIGURER).build();
    public static final RechiseledBlockType DIORITE_DIAGONAL_BRICKS = create("diorite_diagonal_bricks", "Diagonal Diorite Bricks").configure(DIORITE_CONFIGURER).build();
    public static final RechiseledBlockType DIORITE_DOTTED = create("diorite_dotted", "Dotted Diorite").configure(DIORITE_CONFIGURER).build();
    public static final RechiseledBlockType DIORITE_PAVING = create("diorite_paving", "Diorite Paving").configure(DIORITE_CONFIGURER).build();
    public static final RechiseledBlockType DIORITE_POLISHED = create("diorite_polished", "Polished Diorite").configure(DIORITE_CONFIGURER).regularVariant(() -> Blocks.POLISHED_DIORITE, () -> Blocks.POLISHED_DIORITE_STAIRS, () -> Blocks.POLISHED_DIORITE_SLAB).build();
    public static final RechiseledBlockType DIORITE_ROTATED_BRICKS = create("diorite_rotated_bricks", "Rotated Diorite Bricks").configure(DIORITE_CONFIGURER).build();
    public static final RechiseledBlockType DIORITE_SQUARES = create("diorite_squares", "Diorite Squares").configure(DIORITE_CONFIGURER).build();
    public static final RechiseledBlockType DIORITE_TILES = create("diorite_tiles", "Diorite Tiles").configure(DIORITE_CONFIGURER).build();
    public static final RechiseledBlockType DIORITE_WAVY = create("diorite_wavy", "Wavy Diorite").configure(DIORITE_CONFIGURER).build();
    // Dirt
    private static final Consumer<BlockProperties> DIRT_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.DIRT).strength(0.5F).sound(BlockSoundSets.GRAVEL);
    private static final Consumer<RechiseledBlockBuilder> DIRT_CONFIGURER = b -> b.properties(DIRT_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.DIRT).recipe(BaseChiselingRecipes.DIRT).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("dirt")).blockTag(BlockTags.DIRT.location(), true).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("dirt_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("dirt_slabs")));
    public static final RechiseledBlockType DIRT_BLOBS = create("dirt_blobs", "Dirt Blobs").configure(DIRT_CONFIGURER).build();
    public static final RechiseledBlockType DIRT_BRICKS = create("dirt_bricks", "Dirt Bricks").configure(DIRT_CONFIGURER).build();
    public static final RechiseledBlockType DIRT_CHUNKS = create("dirt_chunks", "Dirt Chunks").configure(DIRT_CONFIGURER).build();
    public static final RechiseledBlockType DIRT_CLUMPS = create("dirt_clumps", "Dirt Clumps").configure(DIRT_CONFIGURER).build();
    public static final RechiseledBlockType DIRT_COBBLED = create("dirt_cobbled", "Cobbled Dirt").configure(DIRT_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType DIRT_GROOVES = create("dirt_grooves", "Dirt Grooves").configure(DIRT_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType DIRT_LARGE_TILES = create("dirt_large_tiles", "Large Dirt Tiles").configure(DIRT_CONFIGURER).build();
    public static final RechiseledBlockType DIRT_MUDDY = create("dirt_muddy", "Muddy Dirt").configure(DIRT_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType DIRT_SMALL_BRICKS = create("dirt_small_bricks", "Small Dirt Bricks").configure(DIRT_CONFIGURER).build();
    public static final RechiseledBlockType DIRT_SMALL_TILES = create("dirt_small_tiles", "Small Dirt Tiles").configure(DIRT_CONFIGURER).build();
    public static final RechiseledBlockType DIRT_SMOOTH_CLUMPS = create("dirt_smooth_clumps", "Smooth Dirt Clumps").configure(DIRT_CONFIGURER).build();
    public static final RechiseledBlockType DIRT_SOIL = create("dirt_soil", "Dirt Soil").configure(DIRT_CONFIGURER).build();
    public static final RechiseledBlockType DIRT_SQUARES = create("dirt_squares", "Dirt Squares").configure(DIRT_CONFIGURER).build();
    public static final RechiseledBlockType DIRT_TILES = create("dirt_tiles", "Dirt Tiles").configure(DIRT_CONFIGURER).build();
    public static final RechiseledBlockType DIRT_TILLED = create("dirt_tilled", "Tilled Dirt").configure(DIRT_CONFIGURER).build();
    // Emerald block
    private static final Consumer<BlockProperties> EMERALD_BLOCK_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.EMERALD).instrument(NoteBlockInstrument.BIT).requiresCorrectTool().destroyTime(5.0F).explosionResistance(6.0F).sound(BlockSoundSets.METAL);
    private static final Consumer<RechiseledBlockBuilder> EMERALD_BLOCK_CONFIGURER = b -> b.properties(EMERALD_BLOCK_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.EMERALD_BLOCK).recipe(BaseChiselingRecipes.EMERALD_BLOCK).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).blockTag(BlockTags.BEACON_BASE_BLOCKS.location(), false).itemAndBlockTag(Rechiseled.identifier("emerald_block")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("emerald_block_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("emerald_block_slabs")));
    public static final RechiseledBlockType EMERALD_BLOCK_BORDERED_CROSSES = create("emerald_block_bordered_crosses", "Bordered Emerald Crosses Block").configure(EMERALD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType EMERALD_BLOCK_BORDERED_PLATING = create("emerald_block_bordered_plating", "Bordered Emerald Plating Block").configure(EMERALD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType EMERALD_BLOCK_CHISELED = create("emerald_block_chiseled", "Chiseled Block of Emerald").configure(EMERALD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType EMERALD_BLOCK_CLOVERS = create("emerald_block_clovers", "Emerald Clovers Block").configure(EMERALD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType EMERALD_BLOCK_CROSSES = create("emerald_block_crosses", "Emerald Crosses Block").configure(EMERALD_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType EMERALD_BLOCK_CRYSTAL = create("emerald_block_crystal", "Emerald Crystal Block").configure(EMERALD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType EMERALD_BLOCK_PATTERNED = create("emerald_block_patterned", "Patterned Block of Emerald").configure(EMERALD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType EMERALD_BLOCK_PATTERNED_SQUARES = create("emerald_block_patterned_squares", "Patterned Emerald Squares Block").configure(EMERALD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType EMERALD_BLOCK_PILLAR = create("emerald_block_pillar", "Emerald Block Pillar").configure(EMERALD_BLOCK_CONFIGURER).specification(BlockSpecification.PILLAR).build();
    public static final RechiseledBlockType EMERALD_BLOCK_PLATING = create("emerald_block_plating", "Emerald Plating Block").configure(EMERALD_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType EMERALD_BLOCK_POLISHED = create("emerald_block_polished", "Polished Block of Emerald").configure(EMERALD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType EMERALD_BLOCK_SMOOTH = create("emerald_block_smooth", "Smooth Block of Emerald").configure(EMERALD_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType EMERALD_BLOCK_STRIPED = create("emerald_block_striped", "Striped Block of Emerald").configure(EMERALD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType EMERALD_BLOCK_WAXED = create("emerald_block_waxed", "Waxed Block of Emerald").configure(EMERALD_BLOCK_CONFIGURER).build();
    // End stone
    private static final Consumer<BlockProperties> END_STONE_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(3.0F).explosionResistance(9.0F);
    private static final Consumer<RechiseledBlockBuilder> END_STONE_CONFIGURER = b -> b.properties(END_STONE_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.END_STONE).recipe(BaseChiselingRecipes.END_STONE).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).blockTag(BlockTags.DRAGON_IMMUNE.location(), false).blockTag(BlockTags.SUPPORTS_CHORUS_PLANT.location(), false).blockTag(BlockTags.SUPPORTS_CHORUS_FLOWER.location(), false).itemAndBlockTag(Rechiseled.identifier("end_stone")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("end_stone_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("end_stone_slabs")));
    public static final RechiseledBlockType END_STONE_BLOBS = create("end_stone_blobs", "End Stone Blobs").configure(END_STONE_CONFIGURER).build();
    public static final RechiseledBlockType END_STONE_BRICK_PATTERN = create("end_stone_brick_pattern", "End Stone Brick Pattern").configure(END_STONE_CONFIGURER).build();
    public static final RechiseledBlockType END_STONE_BRICK_PAVING = create("end_stone_brick_paving", "End Stone Brick Paving").configure(END_STONE_CONFIGURER).build();
    public static final RechiseledBlockType END_STONE_CHISELED = create("end_stone_chiseled", "Chiseled End Stone").configure(END_STONE_CONFIGURER).build();
    public static final RechiseledBlockType END_STONE_CRUSHED = create("end_stone_crushed", "Crushed End Stone").configure(END_STONE_CONFIGURER).build();
    public static final RechiseledBlockType END_STONE_DIAGONAL_BRICKS = create("end_stone_diagonal_bricks", "Diagonal End Stone Bricks").configure(END_STONE_CONFIGURER).build();
    public static final RechiseledBlockType END_STONE_MESH = create("end_stone_mesh", "End Stone Mesh").configure(END_STONE_CONFIGURER).build();
    public static final RechiseledBlockType END_STONE_PAVING = create("end_stone_paving", "End Stone Paving").configure(END_STONE_CONFIGURER).build();
    public static final RechiseledBlockType END_STONE_POLISHED = create("end_stone_polished", "Polished End Stone").configure(END_STONE_CONFIGURER).build();
    public static final RechiseledBlockType END_STONE_ROTATED_BRICKS = create("end_stone_rotated_bricks", "Rotated End Stone Bricks").configure(END_STONE_CONFIGURER).build();
    public static final RechiseledBlockType END_STONE_SCALES = create("end_stone_scales", "End Stone Scales").configure(END_STONE_CONFIGURER).build();
    public static final RechiseledBlockType END_STONE_SMALL_TILES = create("end_stone_small_tiles", "Small End Stone Tiles").configure(END_STONE_CONFIGURER).build();
    public static final RechiseledBlockType END_STONE_SPIRAL_PATTERN = create("end_stone_spiral_pattern", "Spiral End Stone Pattern").configure(END_STONE_CONFIGURER).build();
    public static final RechiseledBlockType END_STONE_SQUARES = create("end_stone_squares", "End Stone Squares").configure(END_STONE_CONFIGURER).build();
    public static final RechiseledBlockType END_STONE_TILES = create("end_stone_tiles", "End Stone Tiles").configure(END_STONE_CONFIGURER).build();
    // Glowstone
    private static final Consumer<BlockProperties> GLOWSTONE_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.SAND).instrument(NoteBlockInstrument.PLING).strength(0.3F).sound(BlockSoundSets.GLASS).lightLevel(p_50872_ -> 15).isRedstoneConductor(Blocks::never);
    private static final Consumer<RechiseledBlockBuilder> GLOWSTONE_CONFIGURER = b -> b.properties(GLOWSTONE_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.GLOWSTONE).recipe(BaseChiselingRecipes.GLOWSTONE).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("glowstone")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("glowstone_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("glowstone_slabs")));
    public static final RechiseledBlockType GLOWSTONE_BRICK_PATTERN = create("glowstone_brick_pattern", "Glowstone Brick Pattern").configure(GLOWSTONE_CONFIGURER).build();
    public static final RechiseledBlockType GLOWSTONE_BRICK_PAVING = create("glowstone_brick_paving", "Glowstone Brick Paving").configure(GLOWSTONE_CONFIGURER).build();
    public static final RechiseledBlockType GLOWSTONE_BRICKS = create("glowstone_bricks", "Glowstone Bricks").configure(GLOWSTONE_CONFIGURER).build();
    public static final RechiseledBlockType GLOWSTONE_CRUSHED = create("glowstone_crushed", "Crushed Glowstone").configure(GLOWSTONE_CONFIGURER).build();
    public static final RechiseledBlockType GLOWSTONE_LARGE_TILES = create("glowstone_large_tiles", "Large Glowstone Tiles").configure(GLOWSTONE_CONFIGURER).build();
    public static final RechiseledBlockType GLOWSTONE_ROTATED_BRICKS = create("glowstone_rotated_bricks", "Rotated Glowstone Bricks").configure(GLOWSTONE_CONFIGURER).build();
    public static final RechiseledBlockType GLOWSTONE_SMALL_TILES = create("glowstone_small_tiles", "Small Glowstone Tiles").configure(GLOWSTONE_CONFIGURER).build();
    public static final RechiseledBlockType GLOWSTONE_SMOOTH = create("glowstone_smooth", "Smooth Glowstone").configure(GLOWSTONE_CONFIGURER).build();
    public static final RechiseledBlockType GLOWSTONE_TILES = create("glowstone_tiles", "Glowstone Tiles").configure(GLOWSTONE_CONFIGURER).build();
    // Gold block
    private static final Consumer<BlockProperties> GOLD_BLOCK_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.GOLD).instrument(NoteBlockInstrument.BELL).requiresCorrectTool().destroyTime(3.0F).explosionResistance(6.0F).sound(BlockSoundSets.METAL);
    private static final Consumer<RechiseledBlockBuilder> GOLD_BLOCK_CONFIGURER = b -> b.properties(GOLD_BLOCK_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.GOLD_BLOCK).recipe(BaseChiselingRecipes.GOLD_BLOCK).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).blockTag(BlockTags.BEACON_BASE_BLOCKS.location(), false).blockTag(BlockTags.GUARDED_BY_PIGLINS.location(), false).itemAndBlockTag(Rechiseled.identifier("gold_block")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("gold_block_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("gold_block_slabs")));
    public static final RechiseledBlockType GOLD_BLOCK_BEAMS = create("gold_block_beams", "Gold Beams Block").configure(GOLD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType GOLD_BLOCK_BORDERED = create("gold_block_bordered", "Bordered Block of Gold").configure(GOLD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType GOLD_BLOCK_LINES = create("gold_block_lines", "Gold Lines Block").configure(GOLD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType GOLD_BLOCK_PATTERN = create("gold_block_pattern", "Gold Block Pattern").configure(GOLD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType GOLD_BLOCK_POLISHED = create("gold_block_polished", "Polished Block of Gold").configure(GOLD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType GOLD_BLOCK_SCALES = create("gold_block_scales", "Gold Scales Block").configure(GOLD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType GOLD_BLOCK_SMALL_BRICKS = create("gold_block_small_bricks", "Small Gold Bricks").configure(GOLD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType GOLD_BLOCK_SMALL_TILES = create("gold_block_small_tiles", "Small Gold Tiles").configure(GOLD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType GOLD_BLOCK_STRIPED = create("gold_block_striped", "Striped Block of Gold").configure(GOLD_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType GOLD_BLOCK_SMOOTH = create("gold_block_smooth", "Smooth Block of Gold").configure(GOLD_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType GOLD_BLOCK_TILES = create("gold_block_tiles", "Gold Tiles Block").configure(GOLD_BLOCK_CONFIGURER).build();
    // Granite
    private static final Consumer<BlockProperties> GRANITE_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(1.5F).explosionResistance(6.0F);
    private static final Consumer<RechiseledBlockBuilder> GRANITE_CONFIGURER = b -> b.properties(GRANITE_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.POLISHED_GRANITE).recipe(BaseChiselingRecipes.GRANITE).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("granite")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("granite_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("granite_slabs")));
    public static final RechiseledBlockType GRANITE_BRICK_PATTERN = create("granite_brick_pattern", "Granite Brick Pattern").configure(GRANITE_CONFIGURER).build();
    public static final RechiseledBlockType GRANITE_BRICK_PAVING = create("granite_brick_paving", "Granite Brick Paving").configure(GRANITE_CONFIGURER).build();
    public static final RechiseledBlockType GRANITE_BRICKS = create("granite_bricks", "Granite Bricks").configure(GRANITE_CONFIGURER).build();
    public static final RechiseledBlockType GRANITE_DIAGONAL_BRICKS = create("granite_diagonal_bricks", "Diagonal Granite Bricks").configure(GRANITE_CONFIGURER).build();
    public static final RechiseledBlockType GRANITE_DOTTED = create("granite_dotted", "Dotted Granite").configure(GRANITE_CONFIGURER).build();
    public static final RechiseledBlockType GRANITE_PAVING = create("granite_paving", "Granite Paving").configure(GRANITE_CONFIGURER).build();
    public static final RechiseledBlockType GRANITE_POLISHED = create("granite_polished", "Polished Granite").configure(GRANITE_CONFIGURER).regularVariant(() -> Blocks.POLISHED_GRANITE, () -> Blocks.POLISHED_GRANITE_STAIRS, () -> Blocks.POLISHED_GRANITE_SLAB).build();
    public static final RechiseledBlockType GRANITE_ROTATED_BRICKS = create("granite_rotated_bricks", "Rotated Granite Bricks").configure(GRANITE_CONFIGURER).build();
    public static final RechiseledBlockType GRANITE_SQUARES = create("granite_squares", "Granite Squares").configure(GRANITE_CONFIGURER).build();
    public static final RechiseledBlockType GRANITE_TILES = create("granite_tiles", "Granite Tiles").configure(GRANITE_CONFIGURER).build();
    public static final RechiseledBlockType GRANITE_WAVY = create("granite_wavy", "Wavy Granite").configure(GRANITE_CONFIGURER).build();
    // Iron block
    private static final Consumer<BlockProperties> IRON_BLOCK_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).requiresCorrectTool().destroyTime(5.0F).explosionResistance(6.0F).sound(BlockSoundSets.METAL);
    private static final Consumer<RechiseledBlockBuilder> IRON_BLOCK_CONFIGURER = b -> b.properties(IRON_BLOCK_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.IRON_BLOCK).recipe(BaseChiselingRecipes.IRON_BLOCK).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).blockTag(BlockTags.BEACON_BASE_BLOCKS.location(), false).itemAndBlockTag(Rechiseled.identifier("iron_block")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("iron_block_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("iron_block_slabs")));
    public static final RechiseledBlockType IRON_BLOCK_BORDERED = create("iron_block_bordered", "Bordered Block of Iron").configure(IRON_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType IRON_BLOCK_CHISELED = create("iron_block_chiseled", "Chiseled Block of Iron").configure(IRON_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType IRON_BLOCK_CONNECTING = create("iron_block_connecting", "Block of Iron").configure(IRON_BLOCK_CONFIGURER).regularVariant(() -> Blocks.IRON_BLOCK).build();
    public static final RechiseledBlockType IRON_BLOCK_FRAMED = create("iron_block_framed", "Framed Block of Iron").configure(IRON_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType IRON_BLOCK_GEARS = create("iron_block_gears", "Iron Gears Block").configure(IRON_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType IRON_BLOCK_LINES = create("iron_block_lines", "Iron Block Lines").configure(IRON_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType IRON_BLOCK_PATTERNED = create("iron_block_patterned", "Patterned Block of Iron").configure(IRON_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType IRON_BLOCK_PIPES = create("iron_block_pipes", "Iron Block Pipes").configure(IRON_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType IRON_BLOCK_PLATED = create("iron_block_plated", "Plated Block of Iron").configure(IRON_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType IRON_BLOCK_POLISHED = create("iron_block_polished", "Polished Block of Iron").configure(IRON_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType IRON_BLOCK_PROCESSED = create("iron_block_processed", "Processed Block of Iron").configure(IRON_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType IRON_BLOCK_PULVERIZED = create("iron_block_pulverized", "Pulverized Block of Iron").configure(IRON_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType IRON_BLOCK_REINFORCED = create("iron_block_reinforced", "Reinforced Block of Iron").configure(IRON_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType IRON_BLOCK_SHEETS = create("iron_block_sheets", "Block of Iron Sheets").configure(IRON_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType IRON_BLOCK_SMALL_BRICKS = create("iron_block_small_bricks", "Small Iron Block Tiles").configure(IRON_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType IRON_BLOCK_SMOOTH = create("iron_block_smooth", "Smooth Block of Iron").configure(IRON_BLOCK_CONFIGURER).noConnectingVariant().build();
    // Jungle planks
    private static final Consumer<BlockProperties> JUNGLE_PLANKS_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).destroyTime(2.0F).explosionResistance(3.0F).sound(BlockSoundSets.WOOD).ignitedByLava();
    private static final Consumer<RechiseledBlockBuilder> JUNGLE_PLANKS_CONFIGURER = b -> b.properties(JUNGLE_PLANKS_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.JUNGLE_PLANKS).recipe(BaseChiselingRecipes.JUNGLE_PLANKS).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("jungle_planks")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("jungle_planks_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("jungle_planks_slabs")));
    public static final RechiseledBlockType JUNGLE_PLANKS_BEAMS = create("jungle_planks_beams", "Jungle Plank Beams").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_BRICK_PATTERN = create("jungle_planks_brick_pattern", "Jungle Plank Brick Pattern").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_BRICK_PAVING = create("jungle_planks_brick_paving", "Jungle Plank Brick Paving").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_BRICKS = create("jungle_planks_bricks", "Jungle Plank Bricks").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_CRATE = create("jungle_planks_crate", "Jungle Planks Crate").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_DIAGONAL_STRIPES = create("jungle_planks_diagonal_stripes", "Diagonal Jungle Plank Stripes").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_DIAGONAL_TILES = create("jungle_planks_diagonal_tiles", "Diagonal Jungle Plank Tiles").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_DOTTED = create("jungle_planks_dotted", "Dotted Jungle Planks").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_FLOORING = create("jungle_planks_flooring", "Jungle Plank Flooring").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_LARGE_TILES = create("jungle_planks_large_tiles", "Large Jungle Plank Tiles").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_MOSAIC = create("jungle_planks_mosaic", "Jungle Plank Mosaic").configure(JUNGLE_PLANKS_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType JUNGLE_PLANKS_PATTERN = create("jungle_planks_pattern", "Jungle Plank Pattern").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_ROTATED_BRICKS = create("jungle_planks_rotated_bricks", "Rotated Jungle Plank Bricks").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_SMALL_BRICKS = create("jungle_planks_small_bricks", "Small Jungle Plank Bricks").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_SMALL_TILES = create("jungle_planks_small_tiles", "Small Jungle Plank Tiles").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_SQUARES = create("jungle_planks_squares", "Jungle Plank Squares").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_TILES = create("jungle_planks_tiles", "Jungle Plank Tiles").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_WAVY = create("jungle_planks_wavy", "Wavy Jungle Planks").configure(JUNGLE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType JUNGLE_PLANKS_WOVEN = create("jungle_planks_woven", "Woven Jungle Planks").configure(JUNGLE_PLANKS_CONFIGURER).build();
    // Lapis block
    private static final Consumer<BlockProperties> LAPIS_BLOCK_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.LAPIS).requiresCorrectTool().destroyTime(3.0F).explosionResistance(3.0F);
    private static final Consumer<RechiseledBlockBuilder> LAPIS_BLOCK_CONFIGURER = b -> b.properties(LAPIS_BLOCK_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.LAPIS_BLOCK).recipe(BaseChiselingRecipes.LAPIS_BLOCK).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("lapis_block")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("lapis_block_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("lapis_block_slabs")));
    public static final RechiseledBlockType LAPIS_BLOCK_BORDERED = create("lapis_block_bordered", "Bordered Block of Lapis Lazuli").configure(LAPIS_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType LAPIS_BLOCK_CHISELED = create("lapis_block_chiseled", "Chiseled Block of Lapis Lazuli").configure(LAPIS_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType LAPIS_BLOCK_COBBLED = create("lapis_block_cobbled", "Cobbled Block of Lapis Lazuli").configure(LAPIS_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType LAPIS_BLOCK_CONNECTING = create("lapis_block_connecting", "Block of Lapis Lazuli").configure(LAPIS_BLOCK_CONFIGURER).regularVariant(() -> Blocks.LAPIS_BLOCK).build();
    public static final RechiseledBlockType LAPIS_BLOCK_CRUSHED = create("lapis_block_crushed", "Crushed Block of Lapis Lazuli").configure(LAPIS_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType LAPIS_BLOCK_DECORATED = create("lapis_block_decorated", "Decorated Block of Lapis Lazuli").configure(LAPIS_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType LAPIS_BLOCK_GLOSSY = create("lapis_block_glossy", "Glossy Block of Lapis Lazuli").configure(LAPIS_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType LAPIS_BLOCK_INVERTED_TILES = create("lapis_block_inverted_tiles", "Inverted Lapis Lazuli Block Tiles").configure(LAPIS_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType LAPIS_BLOCK_MOSAIC = create("lapis_block_mosaic", "Mosaic Block of Lapis Lazuli").configure(LAPIS_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType LAPIS_BLOCK_PATTERN = create("lapis_block_pattern", "Patterned Block of Lapis Lazuli").configure(LAPIS_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType LAPIS_BLOCK_PILLAR = create("lapis_block_pillar", "Lapis Lazuli Block Pillar").configure(LAPIS_BLOCK_CONFIGURER).specification(BlockSpecification.PILLAR).build();
    public static final RechiseledBlockType LAPIS_BLOCK_POLISHED = create("lapis_block_polished", "Polished Block of Lapis Lazuli").configure(LAPIS_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType LAPIS_BLOCK_SCALES = create("lapis_block_scales", "Lapis Lazuli Block Scales").configure(LAPIS_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType LAPIS_BLOCK_SMALL_TILES = create("lapis_block_small_tiles", "Small Lapis Lazuli Block Tiles").configure(LAPIS_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType LAPIS_BLOCK_SMOOTH = create("lapis_block_smooth", "Smooth Block of Lapis Lazuli").configure(LAPIS_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType LAPIS_BLOCK_STRIPES = create("lapis_block_stripes", "Striped Block of Lapis Lazuli").configure(LAPIS_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType LAPIS_BLOCK_SWIRLING = create("lapis_block_swirling", "Swirling Block of Lapis Lazuli").configure(LAPIS_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType LAPIS_BLOCK_TILES = create("lapis_block_tiles", "Lapis Lazuli Block Tiles").configure(LAPIS_BLOCK_CONFIGURER).build();
    // Mangrove planks
    private static final Consumer<BlockProperties> MANGROVE_PLANKS_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASS).destroyTime(2.0F).explosionResistance(3.0F).sound(BlockSoundSets.WOOD).ignitedByLava();
    private static final Consumer<RechiseledBlockBuilder> MANGROVE_PLANKS_CONFIGURER = b -> b.properties(MANGROVE_PLANKS_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.MANGROVE_PLANKS).recipe(BaseChiselingRecipes.MANGROVE_PLANKS).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("mangrove_planks")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("mangrove_planks_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("mangrove_planks_slabs")));
    public static final RechiseledBlockType MANGROVE_PLANKS_BEAMS = create("mangrove_planks_beams", "Mangrove Plank Beams").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_BRICK_PATTERN = create("mangrove_planks_brick_pattern", "Mangrove Plank Brick Pattern").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_BRICK_PAVING = create("mangrove_planks_brick_paving", "Mangrove Plank Brick Paving").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_BRICKS = create("mangrove_planks_bricks", "Mangrove Plank Bricks").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_CRATE = create("mangrove_planks_crate", "Mangrove Planks Crate").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_DIAGONAL_STRIPES = create("mangrove_planks_diagonal_stripes", "Diagonal Mangrove Plank Stripes").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_DIAGONAL_TILES = create("mangrove_planks_diagonal_tiles", "Diagonal Mangrove Plank Tiles").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_DOTTED = create("mangrove_planks_dotted", "Dotted Mangrove Planks").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_FLOORING = create("mangrove_planks_flooring", "Mangrove Plank Flooring").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_LARGE_TILES = create("mangrove_planks_large_tiles", "Large Mangrove Plank Tiles").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_MOSAIC = create("mangrove_planks_mosaic", "Mangrove Plank Mosaic").configure(MANGROVE_PLANKS_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType MANGROVE_PLANKS_PATTERN = create("mangrove_planks_pattern", "Mangrove Plank Pattern").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_ROTATED_BRICKS = create("mangrove_planks_rotated_bricks", "Rotated Mangrove Plank Bricks").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_SMALL_BRICKS = create("mangrove_planks_small_bricks", "Small Mangrove Plank Bricks").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_SMALL_TILES = create("mangrove_planks_small_tiles", "Small Mangrove Plank Tiles").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_SQUARES = create("mangrove_planks_squares", "Mangrove Plank Squares").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_TILES = create("mangrove_planks_tiles", "Mangrove Plank Tiles").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_WAVY = create("mangrove_planks_wavy", "Wavy Mangrove Planks").configure(MANGROVE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType MANGROVE_PLANKS_WOVEN = create("mangrove_planks_woven", "Woven Mangrove Planks").configure(MANGROVE_PLANKS_CONFIGURER).build();
    // Mossy cobblestone
    private static final Consumer<BlockProperties> MOSSY_COBBLESTONE_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(2.0F).explosionResistance(6.0F);
    private static final Consumer<RechiseledBlockBuilder> MOSSY_COBBLESTONE_CONFIGURER = b -> b.properties(MOSSY_COBBLESTONE_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.MOSSY_COBBLESTONE).recipe(BaseChiselingRecipes.COBBLESTONE).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("cobblestone")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("cobblestone_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("cobblestone_slabs")));
    public static final RechiseledBlockType MOSSY_COBBLESTONE_BEAMS = create("mossy_cobblestone_beams", "Mossy Cobblestone Beams").configure(MOSSY_COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType MOSSY_COBBLESTONE_DENTED = create("mossy_cobblestone_dented", "Dented Mossy Cobblestone").configure(MOSSY_COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType MOSSY_COBBLESTONE_INVERTED_DENTED = create("mossy_cobblestone_inverted_dented", "Inverted Dented Mossy Cobblestone").configure(MOSSY_COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType MOSSY_COBBLESTONE_PAVING = create("mossy_cobblestone_paving", "Mossy Cobblestone Paving").configure(MOSSY_COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType MOSSY_COBBLESTONE_SMALL_TILES = create("mossy_cobblestone_small_tiles", "Small Mossy Cobblestone Tiles").configure(MOSSY_COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType MOSSY_COBBLESTONE_SQUARES = create("mossy_cobblestone_squares", "Mossy Cobblestone Squares").configure(MOSSY_COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType MOSSY_COBBLESTONE_STRIPES = create("mossy_cobblestone_stripes", "Mossy Cobblestone Stripes").configure(MOSSY_COBBLESTONE_CONFIGURER).build();
    public static final RechiseledBlockType MOSSY_COBBLESTONE_WORN_STRIPES = create("mossy_cobblestone_worn_stripes", "Weathered Mossy Cobblestone").configure(MOSSY_COBBLESTONE_CONFIGURER).build();
    // Netherrack
    private static final Consumer<BlockProperties> NETHERRACK_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().strength(0.4F).sound(BlockSoundSets.NETHERRACK);
    private static final Consumer<RechiseledBlockBuilder> NETHERRACK_CONFIGURER = b -> b.properties(NETHERRACK_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.NETHERRACK).recipe(BaseChiselingRecipes.NETHERRACK).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).blockTag(BlockTags.INFINIBURN_OVERWORLD.location(), false).itemAndBlockTag(Rechiseled.identifier("netherrack")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("netherrack_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("netherrack_slabs")));
    public static final RechiseledBlockType NETHERRACK_BEAMS = create("netherrack_beams", "Netherrack Beams").configure(NETHERRACK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERRACK_BRICK_PATTERN = create("netherrack_brick_pattern", "Netherrack Brick Pattern").configure(NETHERRACK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERRACK_BRICK_PAVING = create("netherrack_brick_paving", "Netherrack Brick Paving").configure(NETHERRACK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERRACK_BRICKS = create("netherrack_bricks", "Netherrack Bricks").configure(NETHERRACK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERRACK_DENTED = create("netherrack_dented", "Dented Netherrack").configure(NETHERRACK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERRACK_ROTATED_BRICKS = create("netherrack_rotated_bricks", "Rotated Netherrack Bricks").configure(NETHERRACK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERRACK_SMALL_TILES = create("netherrack_small_tiles", "Small Netherrack Tiles").configure(NETHERRACK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERRACK_STRIPES = create("netherrack_stripes", "Netherrack Stripes").configure(NETHERRACK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERRACK_TILES = create("netherrack_tiles", "Netherrack Tiles").configure(NETHERRACK_CONFIGURER).build();
    // Nether bricks
    private static final Consumer<BlockProperties> NETHER_BRICKS_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(2.0F).explosionResistance(6.0F).sound(BlockSoundSets.NETHER_BRICKS);
    private static final Consumer<RechiseledBlockBuilder> NETHER_BRICKS_CONFIGURER = b -> b.properties(NETHER_BRICKS_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.NETHER_BRICKS).recipe(BaseChiselingRecipes.NETHER_BRICKS).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("nether_bricks")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("nether_bricks_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("nether_bricks_slabs")));
    public static final RechiseledBlockType NETHER_BRICKS_BEAMS = create("nether_bricks_beams", "Nether Brick Beams").configure(NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType NETHER_BRICKS_BRICK_PATTERN = create("nether_bricks_brick_pattern", "Nether Brick Pattern").configure(NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType NETHER_BRICKS_BRICK_PAVING = create("nether_bricks_brick_paving", "Nether Brick Paving").configure(NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType NETHER_BRICKS_CHISELED_SQUARES = create("nether_bricks_chiseled_squares", "Chiseled Nether Brick Squares").configure(NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType NETHER_BRICKS_DIAGONAL_BRICKS = create("nether_bricks_diagonal_bricks", "Diagonal Nether Bricks").configure(NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType NETHER_BRICKS_LARGE_BRICKS = create("nether_bricks_large_bricks", "Large Nether Bricks").configure(NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType NETHER_BRICKS_LARGE_TILES = create("nether_bricks_large_tiles", "Large Nether Brick Tiles").configure(NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType NETHER_BRICKS_ROTATED_BRICKS = create("nether_bricks_rotated_bricks", "Rotated Nether Bricks").configure(NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType NETHER_BRICKS_SMALL_TILES = create("nether_bricks_small_tiles", "Small Nether Brick Tiles").configure(NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType NETHER_BRICKS_SMOOTH = create("nether_bricks_smooth", "Nether Bricks Smooth").configure(NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType NETHER_BRICKS_SQUARES = create("nether_bricks_squares", "Nether Brick Squares").configure(NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType NETHER_BRICKS_TILES = create("nether_bricks_tiles", "Nether Brick Tiles").configure(NETHER_BRICKS_CONFIGURER).build();
    // Netherite block
    private static final Consumer<BlockProperties> NETHERITE_BLOCK_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.COLOR_BLACK).requiresCorrectTool().destroyTime(50.0F).explosionResistance(1200.0F).sound(BlockSoundSets.NETHERITE_BLOCK);
    private static final Consumer<RechiseledBlockBuilder> NETHERITE_BLOCK_CONFIGURER = b -> b.properties(NETHERITE_BLOCK_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.NETHERITE_BLOCK).recipe(BaseChiselingRecipes.NETHERITE_BLOCK).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).blockTag(BlockTags.BEACON_BASE_BLOCKS.location(), false).itemAndBlockTag(Rechiseled.identifier("netherite_block")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("netherite_block_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("netherite_block_slabs")));
    public static final RechiseledBlockType NETHERITE_BLOCK_BEAMS = create("netherite_block_beams", "Netherite Block Beams").configure(NETHERITE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERITE_BLOCK_BRICKS = create("netherite_block_bricks", "Netherite Block Bricks").configure(NETHERITE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERITE_BLOCK_CHISELED = create("netherite_block_chiseled", "Chiseled Block of Netherite").configure(NETHERITE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERITE_BLOCK_COMPACTED = create("netherite_block_compacted", "Compacted Block of Netherite").configure(NETHERITE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERITE_BLOCK_DECORATED = create("netherite_block_decorated", "Decorated Block of Netherite").configure(NETHERITE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERITE_BLOCK_DIAGONAL_TILES = create("netherite_block_diagonal_tiles", "Diagonal Netherite Block Tiles").configure(NETHERITE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERITE_BLOCK_INDENTED = create("netherite_block_indented", "Indented Block of Netherite").configure(NETHERITE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERITE_BLOCK_METEORIC = create("netherite_block_meteoric", "Meteoric Netherite Block").configure(NETHERITE_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType NETHERITE_BLOCK_PATTERNED = create("netherite_block_patterned", "Patterned Block of Netherite").configure(NETHERITE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERITE_BLOCK_PILLAR = create("netherite_block_pillar", "Netherite Block Pillar").configure(NETHERITE_BLOCK_CONFIGURER).specification(BlockSpecification.PILLAR).build();
    public static final RechiseledBlockType NETHERITE_BLOCK_SMALL_TILES = create("netherite_block_small_tiles", "Small Netherite Block Tiles").configure(NETHERITE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType NETHERITE_BLOCK_SMOOTH = create("netherite_block_smooth", "Smooth Block of Netherite").configure(NETHERITE_BLOCK_CONFIGURER).noConnectingVariant().build();
    // Oak planks
    private static final Consumer<BlockProperties> OAK_PLANKS_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).destroyTime(2.0F).explosionResistance(3.0F).sound(BlockSoundSets.WOOD).ignitedByLava();
    private static final Consumer<RechiseledBlockBuilder> OAK_PLANKS_CONFIGURER = b -> b.properties(OAK_PLANKS_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.OAK_PLANKS).recipe(BaseChiselingRecipes.OAK_PLANKS).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("oak_planks")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("oak_planks_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("oak_planks_slabs")));
    public static final RechiseledBlockType OAK_PLANKS_BEAMS = create("oak_planks_beams", "Oak Plank Beams").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_BRICK_PATTERN = create("oak_planks_brick_pattern", "Oak Plank Brick Pattern").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_BRICK_PAVING = create("oak_planks_brick_paving", "Oak Plank Brick Paving").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_BRICKS = create("oak_planks_bricks", "Oak Plank Bricks").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_CRATE = create("oak_planks_crate", "Oak Planks Crate").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_DIAGONAL_STRIPES = create("oak_planks_diagonal_stripes", "Diagonal Oak Plank Stripes").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_DIAGONAL_TILES = create("oak_planks_diagonal_tiles", "Diagonal Oak Plank Tiles").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_DOTTED = create("oak_planks_dotted", "Dotted Oak Planks").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_FLOORING = create("oak_planks_flooring", "Oak Plank Flooring").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_LARGE_TILES = create("oak_planks_large_tiles", "Large Oak Plank Tiles").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_MOSAIC = create("oak_planks_mosaic", "Oak Plank Mosaic").configure(OAK_PLANKS_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType OAK_PLANKS_PATTERN = create("oak_planks_pattern", "Oak Plank Pattern").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_ROTATED_BRICKS = create("oak_planks_rotated_bricks", "Rotated Oak Plank Bricks").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_SMALL_BRICKS = create("oak_planks_small_bricks", "Small Oak Plank Bricks").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_SMALL_TILES = create("oak_planks_small_tiles", "Small Oak Plank Tiles").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_SQUARES = create("oak_planks_squares", "Oak Plank Squares").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_TILES = create("oak_planks_tiles", "Oak Plank Tiles").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_WAVY = create("oak_planks_wavy", "Wavy Oak Planks").configure(OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType OAK_PLANKS_WOVEN = create("oak_planks_woven", "Woven Oak Planks").configure(OAK_PLANKS_CONFIGURER).build();
    // Obsidian
    private static final Consumer<BlockProperties> OBSIDIAN_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(50.0F).explosionResistance(1200.0F);
    private static final Consumer<RechiseledBlockBuilder> OBSIDIAN_CONFIGURER = b -> b.properties(OBSIDIAN_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.OBSIDIAN).recipe(BaseChiselingRecipes.OBSIDIAN).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).blockTag(BlockTags.DRAGON_IMMUNE.location(), false).blockTag(BlockTags.NETHER_PORTAL_FRAME.location(), false).itemAndBlockTag(Rechiseled.identifier("obsidian")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("obsidian_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("obsidian_slabs")));
    public static final RechiseledBlockType OBSIDIAN_BORDERED = create("obsidian_bordered", "Bordered Obsidian").configure(OBSIDIAN_CONFIGURER).build();
    public static final RechiseledBlockType OBSIDIAN_BRICK_PATTERN = create("obsidian_brick_pattern", "Obsidian Brick Pattern").configure(OBSIDIAN_CONFIGURER).build();
    public static final RechiseledBlockType OBSIDIAN_BRICK_PAVING = create("obsidian_brick_paving", "Obsidian Brick Paving").configure(OBSIDIAN_CONFIGURER).build();
    public static final RechiseledBlockType OBSIDIAN_BRICKS = create("obsidian_bricks", "Obsidian Bricks").configure(OBSIDIAN_CONFIGURER).build();
    public static final RechiseledBlockType OBSIDIAN_CHISELED = create("obsidian_chiseled", "Chiseled Obsidian").configure(OBSIDIAN_CONFIGURER).build();
    public static final RechiseledBlockType OBSIDIAN_CHISELED_CIRCLES = create("obsidian_chiseled_circles", "Chiseled Obsidian Circles").configure(OBSIDIAN_CONFIGURER).build();
    public static final RechiseledBlockType OBSIDIAN_CHISELED_CREEPER = create("obsidian_chiseled_creeper", "Chiseled Obsidian Creeper Face").configure(OBSIDIAN_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType OBSIDIAN_CHISELED_SKELETON = create("obsidian_chiseled_skeleton", "Chiseled Obsidian Skeleton Face").configure(OBSIDIAN_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType OBSIDIAN_DARK = create("obsidian_dark", "Dark Obsidian").configure(OBSIDIAN_CONFIGURER).build();
    public static final RechiseledBlockType OBSIDIAN_LARGE_TILES = create("obsidian_large_tiles", "Large Obsidian Tiles").configure(OBSIDIAN_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType OBSIDIAN_PILLARS = create("obsidian_pillars", "Obsidian Pillars").configure(OBSIDIAN_CONFIGURER).build();
    public static final RechiseledBlockType OBSIDIAN_ROTATED_BRICKS = create("obsidian_rotated_bricks", "Rotated Obsidian Bricks").configure(OBSIDIAN_CONFIGURER).build();
    public static final RechiseledBlockType OBSIDIAN_SPOTS = create("obsidian_spots", "Spotted Obsidian").configure(OBSIDIAN_CONFIGURER).build();
    public static final RechiseledBlockType OBSIDIAN_SQUARES = create("obsidian_squares", "Obsidian Squares").configure(OBSIDIAN_CONFIGURER).build();
    public static final RechiseledBlockType OBSIDIAN_STRIPES = create("obsidian_stripes", "Obsidian Stripes").configure(OBSIDIAN_CONFIGURER).build();
    public static final RechiseledBlockType OBSIDIAN_TILES = create("obsidian_tiles", "Obsidian Tiles").configure(OBSIDIAN_CONFIGURER).build();
    // Pale oak planks
    private static final Consumer<BlockProperties> PALE_OAK_PLANKS_PROPERTIES = p -> p.mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASS).destroyTime(2.0F).explosionResistance(3.0F).sound(BlockSoundSets.WOOD).ignitedByLava();
    private static final Consumer<RechiseledBlockBuilder> PALE_OAK_PLANKS_CONFIGURER = b -> b.properties(PALE_OAK_PLANKS_PROPERTIES).miningTagsFrom(() -> Blocks.PALE_OAK_PLANKS).recipe(BaseChiselingRecipes.PALE_OAK_PLANKS).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("pale_oak_planks")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("pale_oak_planks_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("pale_oak_planks_slabs")));
    public static final RechiseledBlockType PALE_OAK_PLANKS_BEAMS = create("pale_oak_planks_beams", "Pale Oak Plank Beams").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_BRICK_PATTERN = create("pale_oak_planks_brick_pattern", "Pale Oak Plank Brick Pattern").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_BRICK_PAVING = create("pale_oak_planks_brick_paving", "Pale Oak Plank Brick Paving").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_BRICKS = create("pale_oak_planks_bricks", "Pale Oak Plank Bricks").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_CRATE = create("pale_oak_planks_crate", "Pale Oak Planks Crate").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_DIAGONAL_STRIPES = create("pale_oak_planks_diagonal_stripes", "Diagonal Pale Oak Plank Stripes").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_DIAGONAL_TILES = create("pale_oak_planks_diagonal_tiles", "Diagonal Pale Oak Plank Tiles").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_DOTTED = create("pale_oak_planks_dotted", "Dotted Pale Oak Planks").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_FLOORING = create("pale_oak_planks_flooring", "Pale Oak Plank Flooring").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_LARGE_TILES = create("pale_oak_planks_large_tiles", "Large Pale Oak Plank Tiles").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_MOSAIC = create("pale_oak_planks_mosaic", "Pale Oak Plank Mosaic").configure(PALE_OAK_PLANKS_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_PATTERN = create("pale_oak_planks_pattern", "Pale Oak Plank Pattern").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_ROTATED_BRICKS = create("pale_oak_planks_rotated_bricks", "Rotated Pale Oak Plank Bricks").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_SMALL_BRICKS = create("pale_oak_planks_small_bricks", "Small Pale Oak Plank Bricks").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_SMALL_TILES = create("pale_oak_planks_small_tiles", "Small Pale Oak Plank Tiles").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_SQUARES = create("pale_oak_planks_squares", "Pale Oak Plank Squares").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_TILES = create("pale_oak_planks_tiles", "Pale Oak Plank Tiles").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_WAVY = create("pale_oak_planks_wavy", "Wavy Pale Oak Planks").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType PALE_OAK_PLANKS_WOVEN = create("pale_oak_planks_woven", "Woven Pale Oak Planks").configure(PALE_OAK_PLANKS_CONFIGURER).build();
    // Poplar planks
    private static final Consumer<BlockProperties> POPLAR_PLANKS_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASS).destroyTime(2.0F).explosionResistance(3.0F).sound(BlockSoundSets.WOOD).ignitedByLava();
    private static final Consumer<RechiseledBlockBuilder> POPLAR_PLANKS_CONFIGURER = b -> b.properties(POPLAR_PLANKS_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.POPLAR_PLANKS).recipe(BaseChiselingRecipes.POPLAR_PLANKS).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("poplar_planks")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("poplar_planks_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("poplar_planks_slabs")));
    public static final RechiseledBlockType POPLAR_PLANKS_BEAMS = create("poplar_planks_beams", "Poplar Plank Beams").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_BRICK_PATTERN = create("poplar_planks_brick_pattern", "Poplar Plank Brick Pattern").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_BRICK_PAVING = create("poplar_planks_brick_paving", "Poplar Plank Brick Paving").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_BRICKS = create("poplar_planks_bricks", "Poplar Plank Bricks").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_CRATE = create("poplar_planks_crate", "Poplar Planks Crate").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_DIAGONAL_STRIPES = create("poplar_planks_diagonal_stripes", "Diagonal Poplar Plank Stripes").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_DIAGONAL_TILES = create("poplar_planks_diagonal_tiles", "Diagonal Poplar Plank Tiles").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_DOTTED = create("poplar_planks_dotted", "Dotted Poplar Planks").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_FLOORING = create("poplar_planks_flooring", "Poplar Plank Flooring").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_LARGE_TILES = create("poplar_planks_large_tiles", "Large Poplar Plank Tiles").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_MOSAIC = create("poplar_planks_mosaic", "Poplar Plank Mosaic").configure(POPLAR_PLANKS_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType POPLAR_PLANKS_PATTERN = create("poplar_planks_pattern", "Poplar Plank Pattern").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_ROTATED_BRICKS = create("poplar_planks_rotated_bricks", "Rotated Poplar Plank Bricks").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_SMALL_BRICKS = create("poplar_planks_small_bricks", "Small Poplar Plank Bricks").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_SMALL_TILES = create("poplar_planks_small_tiles", "Small Poplar Plank Tiles").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_SQUARES = create("poplar_planks_squares", "Poplar Plank Squares").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_TILES = create("poplar_planks_tiles", "Poplar Plank Tiles").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_WAVY = create("poplar_planks_wavy", "Wavy Poplar Planks").configure(POPLAR_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType POPLAR_PLANKS_WOVEN = create("poplar_planks_woven", "Woven Poplar Planks").configure(POPLAR_PLANKS_CONFIGURER).build();
    // Prismarine
    private static final Consumer<BlockProperties> PRISMARINE_BRICKS_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.DIAMOND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(1.5F).explosionResistance(6.0F);
    private static final Consumer<RechiseledBlockBuilder> PRISMARINE_BRICKS_CONFIGURER = b -> b.properties(PRISMARINE_BRICKS_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.PRISMARINE_BRICKS).recipe(BaseChiselingRecipes.PRISMARINE_BRICKS).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).blockTag(BlockTags.CONDUIT_EFFECT_BLOCK.location(), false).itemAndBlockTag(Rechiseled.identifier("prismarine_bricks")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("prismarine_bricks_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("prismarine_bricks_slabs")));
    public static final RechiseledBlockType PRISMARINE_BRICKS_BEAMS = create("prismarine_bricks_beams", "Prismarine Brick Beams").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_BRICK_PATTERN = create("prismarine_bricks_brick_pattern", "Prismarine Brick Pattern").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_BRICK_PAVING = create("prismarine_bricks_brick_paving", "Prismarine Brick Paving").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_BRICKS = create("prismarine_bricks_bricks", "Prismarine Bricks").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_CHISELED_CIRCLES = create("prismarine_bricks_chiseled_circles", "Chiseled Prismarine Brick Circles").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_CHISELED_SQUARES = create("prismarine_bricks_chiseled_squares", "Chiseled Prismarine Brick Squares").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_DIAGONAL_BRICKS = create("prismarine_bricks_diagonal_bricks", "Diagonal Prismarine Bricks").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_DIAGONAL_TILES = create("prismarine_bricks_diagonal_tiles", "Diagonal Prismarine Brick Tiles").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_DOTTED = create("prismarine_bricks_dotted", "Dotted Prismarine Bricks").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_PILLARS = create("prismarine_bricks_pillars", "Prismarine Brick Pillars").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_POLISHED = create("prismarine_bricks_polished", "Polished Prismarine Bricks").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_ROTATED_BRICKS = create("prismarine_bricks_rotated_bricks", "Rotated Prismarine Bricks").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_ROWS = create("prismarine_bricks_rows", "Prismarine Brick Rows").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_SMALL_TILES = create("prismarine_bricks_small_tiles", "Small Prismarine Brick Tiles").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_SQUARES = create("prismarine_bricks_squares", "Prismarine Brick Squares").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_TILES = create("prismarine_bricks_tiles", "Prismarine Brick Tiles").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_WAVY = create("prismarine_bricks_wavy", "Wavy Prismarine Bricks").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType PRISMARINE_BRICKS_WOVEN = create("prismarine_bricks_woven", "Woven Prismarine Bricks").configure(PRISMARINE_BRICKS_CONFIGURER).build();
    // Purpur
    private static final Consumer<BlockProperties> PURPUR_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.COLOR_MAGENTA).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(1.5F).explosionResistance(6.0F);
    private static final Consumer<RechiseledBlockBuilder> PURPUR_CONFIGURER = b -> b.properties(PURPUR_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.PURPUR_BLOCK).recipe(BaseChiselingRecipes.PURPUR_BLOCK).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("purpur_block")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("purpur_block_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("purpur_block_slabs")));
    public static final RechiseledBlockType PURPUR_BRICK_PATTERN = create("purpur_brick_pattern", "Purpur Brick Pattern").configure(PURPUR_CONFIGURER).build();
    public static final RechiseledBlockType PURPUR_BRICK_PAVING = create("purpur_brick_paving", "Purpur Brick Paving").configure(PURPUR_CONFIGURER).build();
    public static final RechiseledBlockType PURPUR_BRICKS = create("purpur_bricks", "Purpur Bricks").configure(PURPUR_CONFIGURER).build();
    public static final RechiseledBlockType PURPUR_DIAGONAL_BRICKS = create("purpur_diagonal_bricks", "Diagonal Purpur Bricks").configure(PURPUR_CONFIGURER).build();
    public static final RechiseledBlockType PURPUR_DIAGONAL_TILES = create("purpur_diagonal_tiles", "Diagonal Purpur Tiles").configure(PURPUR_CONFIGURER).build();
    public static final RechiseledBlockType PURPUR_DOTTED = create("purpur_dotted", "Dotted Purpur Block").configure(PURPUR_CONFIGURER).build();
    public static final RechiseledBlockType PURPUR_FABRIC = create("purpur_fabric", "Purpur Fabric").configure(PURPUR_CONFIGURER).build();
    public static final RechiseledBlockType PURPUR_JAGGED_PATTERN = create("purpur_jagged_pattern", "Jagged Purpur Pattern").configure(PURPUR_CONFIGURER).build();
    public static final RechiseledBlockType PURPUR_LARGE_TILES = create("purpur_large_tiles", "Large Purpur Tiles").configure(PURPUR_CONFIGURER).build();
    public static final RechiseledBlockType PURPUR_ORGANIC_PATTERN = create("purpur_organic_pattern", "Organic Purpur Pattern").configure(PURPUR_CONFIGURER).build();
    public static final RechiseledBlockType PURPUR_PILLAR = create("purpur_pillar", "Sided Purpur Pillar").configure(PURPUR_CONFIGURER).build();
    public static final RechiseledBlockType PURPUR_ROTATED_BRICKS = create("purpur_rotated_bricks", "Rotated Purpur Bricks").configure(PURPUR_CONFIGURER).build();
    public static final RechiseledBlockType PURPUR_SLANTED_TILES = create("purpur_slanted_tiles", "Slanted Purpur Tiles").configure(PURPUR_CONFIGURER).build();
    public static final RechiseledBlockType PURPUR_SMALL_TILES = create("purpur_small_tiles", "Small Purpur Tiles").configure(PURPUR_CONFIGURER).build();
    public static final RechiseledBlockType PURPUR_SPIRAL_PATTERN = create("purpur_spiral_pattern", "Spiral Purpur Pattern").configure(PURPUR_CONFIGURER).build();
    public static final RechiseledBlockType PURPUR_SQUARES = create("purpur_squares", "Purpur Squares").configure(PURPUR_CONFIGURER).build();
    public static final RechiseledBlockType PURPUR_TILES = create("purpur_tiles", "Purpur Block").configure(PURPUR_CONFIGURER).regularVariant(() -> Blocks.PURPUR_BLOCK, () -> Blocks.PURPUR_STAIRS, () -> Blocks.PURPUR_SLAB).build();
    public static final RechiseledBlockType PURPUR_WOVEN = create("purpur_woven", "Woven Purpur Block").configure(PURPUR_CONFIGURER).build();
    // Quartz block
    private static final Consumer<BlockProperties> QUARTZ_BLOCK_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().strength(0.8F);
    private static final Consumer<RechiseledBlockBuilder> QUARTZ_BLOCK_CONFIGURER = b -> b.properties(QUARTZ_BLOCK_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.QUARTZ_BLOCK).recipe(BaseChiselingRecipes.QUARTZ_BLOCK).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("quartz_block")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("quartz_block_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("quartz_block_slabs")));
    public static final RechiseledBlockType QUARTZ_BLOCK_BORDERED = create("quartz_block_bordered", "Bordered Quartz Block").configure(QUARTZ_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType QUARTZ_BLOCK_BRICK_PAVING = create("quartz_block_brick_paving", "Quartz Brick Paving").configure(QUARTZ_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType QUARTZ_BLOCK_CHISELED_PILLAR = create("quartz_block_chiseled_pillar", "Chiseled Quartz Pillar").configure(QUARTZ_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType QUARTZ_BLOCK_CHISELED_SQUARES = create("quartz_block_chiseled_squares", "Chiseled Quartz Block Squares").configure(QUARTZ_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType QUARTZ_BLOCK_CONNECTING = create("quartz_block_connecting", "Quartz Block").configure(QUARTZ_BLOCK_CONFIGURER).regularVariant(() -> Blocks.QUARTZ_BLOCK, () -> Blocks.QUARTZ_STAIRS, () -> Blocks.QUARTZ_SLAB).build();
    public static final RechiseledBlockType QUARTZ_BLOCK_CROSSES = create("quartz_block_crosses", "Quartz Block Crosses").configure(QUARTZ_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType QUARTZ_BLOCK_DIAGONAL_TILES = create("quartz_block_diagonal_tiles", "Diagonal Quartz Block Tiles").configure(QUARTZ_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType QUARTZ_BLOCK_PATTERN = create("quartz_block_pattern", "Quartz Block Pattern").configure(QUARTZ_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType QUARTZ_BLOCK_ROTATED_BRICKS = create("quartz_block_rotated_bricks", "Rotated Quartz Bricks").configure(QUARTZ_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType QUARTZ_BLOCK_ROWS = create("quartz_block_rows", "Quartz Block Rows").configure(QUARTZ_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType QUARTZ_BLOCK_SCALES = create("quartz_block_scales", "Quartz Block Scales").configure(QUARTZ_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType QUARTZ_BLOCK_SMALL_TILES = create("quartz_block_small_tiles", "Small Quartz Block Tiles").configure(QUARTZ_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType QUARTZ_BLOCK_SQUARES = create("quartz_block_squares", "Quartz Block Squares").configure(QUARTZ_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType QUARTZ_BLOCK_STRIPES = create("quartz_block_stripes", "Quartz Block Stripes").configure(QUARTZ_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType QUARTZ_BLOCK_TILES = create("quartz_block_tiles", "Quartz Block Tiles").configure(QUARTZ_BLOCK_CONFIGURER).build();
    // Red nether bricks
    private static final Consumer<BlockProperties> RED_NETHER_BRICKS_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(2.0F).explosionResistance(6.0F).sound(BlockSoundSets.NETHER_BRICKS);
    private static final Consumer<RechiseledBlockBuilder> RED_NETHER_BRICKS_CONFIGURER = b -> b.properties(RED_NETHER_BRICKS_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.RED_NETHER_BRICKS).recipe(BaseChiselingRecipes.RED_NETHER_BRICKS).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("red_nether_bricks")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("red_nether_bricks_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("red_nether_bricks_slabs")));
    public static final RechiseledBlockType RED_NETHER_BRICKS_BEAMS = create("red_nether_bricks_beams", "Red Nether Brick Beams").configure(RED_NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType RED_NETHER_BRICKS_BRICK_PATTERN = create("red_nether_bricks_brick_pattern", "Red Nether Brick Pattern").configure(RED_NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType RED_NETHER_BRICKS_BRICK_PAVING = create("red_nether_bricks_brick_paving", "Red Nether Brick Paving").configure(RED_NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType RED_NETHER_BRICKS_CHISELED_SQUARES = create("red_nether_bricks_chiseled_squares", "Chiseled Red Nether Brick Squares").configure(RED_NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType RED_NETHER_BRICKS_DIAGONAL_BRICKS = create("red_nether_bricks_diagonal_bricks", "Diagonal Red Nether Bricks").configure(RED_NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType RED_NETHER_BRICKS_LARGE_BRICKS = create("red_nether_bricks_large_bricks", "Large Red Nether Bricks").configure(RED_NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType RED_NETHER_BRICKS_LARGE_TILES = create("red_nether_bricks_large_tiles", "Large Red Nether Brick Tiles").configure(RED_NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType RED_NETHER_BRICKS_ROTATED_BRICKS = create("red_nether_bricks_rotated_bricks", "Rotated Red Nether Bricks").configure(RED_NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType RED_NETHER_BRICKS_SMALL_TILES = create("red_nether_bricks_small_tiles", "Small Red Nether Brick Tiles").configure(RED_NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType RED_NETHER_BRICKS_SMOOTH = create("red_nether_bricks_smooth", "Red Nether Bricks Smooth").configure(RED_NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType RED_NETHER_BRICKS_SQUARES = create("red_nether_bricks_squares", "Red Nether Brick Squares").configure(RED_NETHER_BRICKS_CONFIGURER).build();
    public static final RechiseledBlockType RED_NETHER_BRICKS_TILES = create("red_nether_bricks_tiles", "Red Nether Brick Tiles").configure(RED_NETHER_BRICKS_CONFIGURER).build();
    // Red sandstone
    private static final Consumer<BlockProperties> RED_SANDSTONE_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().strength(0.8F);
    private static final Consumer<RechiseledBlockBuilder> RED_SANDSTONE_CONFIGURER = b -> b.properties(RED_SANDSTONE_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.RED_SANDSTONE).recipe(BaseChiselingRecipes.RED_SANDSTONE).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("red_sandstone")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("red_sandstone_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("red_sandstone_slabs")));
    public static final RechiseledBlockType RED_SANDSTONE_BRICK_PATTERN = create("red_sandstone_brick_pattern", "Red Sandstone Brick Pattern").configure(RED_SANDSTONE_CONFIGURER).build();
    public static final RechiseledBlockType RED_SANDSTONE_BRICK_PAVING = create("red_sandstone_brick_paving", "Red Sandstone Brick Paving").configure(RED_SANDSTONE_CONFIGURER).build();
    public static final RechiseledBlockType RED_SANDSTONE_BRICKS = create("red_sandstone_bricks", "Red Sandstone Bricks").configure(RED_SANDSTONE_CONFIGURER).build();
    public static final RechiseledBlockType RED_SANDSTONE_DIAGONAL_BRICKS = create("red_sandstone_diagonal_bricks", "Diagonal Red Sandstone Bricks").configure(RED_SANDSTONE_CONFIGURER).build();
    public static final RechiseledBlockType RED_SANDSTONE_LARGE_TILES = create("red_sandstone_large_tiles", "Large Red Sandstone Tiles").configure(RED_SANDSTONE_CONFIGURER).build();
    public static final RechiseledBlockType RED_SANDSTONE_POLISHED = create("red_sandstone_polished", "Polished Red Sandstone").configure(RED_SANDSTONE_CONFIGURER).build();
    public static final RechiseledBlockType RED_SANDSTONE_ROTATED_BRICKS = create("red_sandstone_rotated_bricks", "Rotated Red Sandstone Bricks").configure(RED_SANDSTONE_CONFIGURER).build();
    public static final RechiseledBlockType RED_SANDSTONE_TILES = create("red_sandstone_tiles", "Red Sandstone Tiles").configure(RED_SANDSTONE_CONFIGURER).build();
    // Redstone block
    private static final Consumer<BlockProperties> REDSTONE_BLOCK_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.FIRE).requiresCorrectTool().destroyTime(5.0F).explosionResistance(6.0F).sound(BlockSoundSets.METAL).isRedstoneConductor(Blocks::never);
    private static final Consumer<RechiseledBlockBuilder> REDSTONE_BLOCK_CONFIGURER = b -> b.properties(REDSTONE_BLOCK_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.REDSTONE_BLOCK).recipe(BaseChiselingRecipes.REDSTONE_BLOCK).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("redstone_block")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("redstone_block_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("redstone_block_slabs")));
    public static final RechiseledBlockType REDSTONE_BLOCK_BORDERED = create("redstone_block_bordered", "Bordered Block of Redstone").configure(REDSTONE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType REDSTONE_BLOCK_BRICKS = create("redstone_block_bricks", "Redstone Block Bricks").configure(REDSTONE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType REDSTONE_BLOCK_BRICK_BORDERED = create("redstone_block_brick_bordered", "Brick Bordered Block of Redstone").configure(REDSTONE_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType REDSTONE_BLOCK_CHISELED_CLOVERS = create("redstone_block_chiseled_clovers", "Chiseled Redstone Block Clovers").configure(REDSTONE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType REDSTONE_BLOCK_CIRCLES = create("redstone_block_circles", "Redstone Block Circles").configure(REDSTONE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType REDSTONE_BLOCK_COMPRESSED = create("redstone_block_compressed", "Compressed Block of Redstone").configure(REDSTONE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType REDSTONE_BLOCK_CRUSHED = create("redstone_block_crushed", "Crushed Block of Redstone").configure(REDSTONE_BLOCK_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType REDSTONE_BLOCK_DIAGONAL_TILES = create("redstone_block_diagonal_tiles", "Diagonal Redstone Block Tiles").configure(REDSTONE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType REDSTONE_BLOCK_PATTERNED = create("redstone_block_patterned", "Patterned Block of Redstone").configure(REDSTONE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType REDSTONE_BLOCK_PAVING = create("redstone_block_paving", "Redstone Block Paving").configure(REDSTONE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType REDSTONE_BLOCK_PILLAR = create("redstone_block_pillar", "Redstone Block Pillar").configure(REDSTONE_BLOCK_CONFIGURER).specification(BlockSpecification.PILLAR).build();
    public static final RechiseledBlockType REDSTONE_BLOCK_POLISHED = create("redstone_block_polished", "Polished Block of Redstone").configure(REDSTONE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType REDSTONE_BLOCK_SCALES = create("redstone_block_scales", "Redstone Block Scales").configure(REDSTONE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType REDSTONE_BLOCK_SMALL_TILES = create("redstone_block_small_tiles", "Small Redstone Block Tiles").configure(REDSTONE_BLOCK_CONFIGURER).build();
    public static final RechiseledBlockType REDSTONE_BLOCK_SMOOTH = create("redstone_block_smooth", "Smooth Block of Redstone").configure(REDSTONE_BLOCK_CONFIGURER).noConnectingVariant().build();
    // Sandstone
    private static final Consumer<BlockProperties> SANDSTONE_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().strength(0.8F);
    private static final Consumer<RechiseledBlockBuilder> SANDSTONE_CONFIGURER = b -> b.properties(SANDSTONE_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.SANDSTONE).recipe(BaseChiselingRecipes.SANDSTONE).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("sandstone")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("sandstone_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("sandstone_slabs")));
    public static final RechiseledBlockType SANDSTONE_BRICK_PATTERN = create("sandstone_brick_pattern", "Sandstone Brick Pattern").configure(SANDSTONE_CONFIGURER).build();
    public static final RechiseledBlockType SANDSTONE_BRICK_PAVING = create("sandstone_brick_paving", "Sandstone Brick Paving").configure(SANDSTONE_CONFIGURER).build();
    public static final RechiseledBlockType SANDSTONE_BRICKS = create("sandstone_bricks", "Sandstone Bricks").configure(SANDSTONE_CONFIGURER).build();
    public static final RechiseledBlockType SANDSTONE_DIAGONAL_BRICKS = create("sandstone_diagonal_bricks", "Diagonal Sandstone Bricks").configure(SANDSTONE_CONFIGURER).build();
    public static final RechiseledBlockType SANDSTONE_LARGE_TILES = create("sandstone_large_tiles", "Large Sandstone Tiles").configure(SANDSTONE_CONFIGURER).build();
    public static final RechiseledBlockType SANDSTONE_POLISHED = create("sandstone_polished", "Polished Sandstone").configure(SANDSTONE_CONFIGURER).build();
    public static final RechiseledBlockType SANDSTONE_ROTATED_BRICKS = create("sandstone_rotated_bricks", "Rotated Sandstone Bricks").configure(SANDSTONE_CONFIGURER).build();
    public static final RechiseledBlockType SANDSTONE_TILES = create("sandstone_tiles", "Sandstone Tiles").configure(SANDSTONE_CONFIGURER).build();
    // Spruce planks
    private static final Consumer<BlockProperties> SPRUCE_PLANKS_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).destroyTime(2.0F).explosionResistance(3.0F).sound(BlockSoundSets.WOOD).ignitedByLava();
    private static final Consumer<RechiseledBlockBuilder> SPRUCE_PLANKS_CONFIGURER = b -> b.properties(SPRUCE_PLANKS_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.SPRUCE_PLANKS).recipe(BaseChiselingRecipes.SPRUCE_PLANKS).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("spruce_planks")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("spruce_planks_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("spruce_planks_slabs")));
    public static final RechiseledBlockType SPRUCE_PLANKS_BEAMS = create("spruce_planks_beams", "Spruce Plank Beams").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_BRICK_PATTERN = create("spruce_planks_brick_pattern", "Spruce Plank Brick Pattern").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_BRICK_PAVING = create("spruce_planks_brick_paving", "Spruce Plank Brick Paving").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_BRICKS = create("spruce_planks_bricks", "Spruce Plank Bricks").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_CRATE = create("spruce_planks_crate", "Spruce Planks Crate").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_DIAGONAL_STRIPES = create("spruce_planks_diagonal_stripes", "Diagonal Spruce Plank Stripes").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_DIAGONAL_TILES = create("spruce_planks_diagonal_tiles", "Diagonal Spruce Plank Tiles").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_DOTTED = create("spruce_planks_dotted", "Dotted Spruce Planks").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_FLOORING = create("spruce_planks_flooring", "Spruce Plank Flooring").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_LARGE_TILES = create("spruce_planks_large_tiles", "Large Spruce Plank Tiles").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_MOSAIC = create("spruce_planks_mosaic", "Spruce Plank Mosaic").configure(SPRUCE_PLANKS_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType SPRUCE_PLANKS_PATTERN = create("spruce_planks_pattern", "Spruce Plank Pattern").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_ROTATED_BRICKS = create("spruce_planks_rotated_bricks", "Rotated Spruce Plank Bricks").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_SMALL_BRICKS = create("spruce_planks_small_bricks", "Small Spruce Plank Bricks").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_SMALL_TILES = create("spruce_planks_small_tiles", "Small Spruce Plank Tiles").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_SQUARES = create("spruce_planks_squares", "Spruce Plank Squares").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_TILES = create("spruce_planks_tiles", "Spruce Plank Tiles").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_WAVY = create("spruce_planks_wavy", "Wavy Spruce Planks").configure(SPRUCE_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType SPRUCE_PLANKS_WOVEN = create("spruce_planks_woven", "Woven Spruce Planks").configure(SPRUCE_PLANKS_CONFIGURER).build();
    // Stone
    private static final Consumer<BlockProperties> STONE_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectTool().destroyTime(1.5F).explosionResistance(6.0F);
    private static final Consumer<RechiseledBlockBuilder> STONE_CONFIGURER = b -> b.properties(STONE_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.STONE).recipe(BaseChiselingRecipes.STONE).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("stone")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("stone_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("stone_slabs")));
    public static final RechiseledBlockType STONE_BIG_TILES = create("stone_big_tiles", "Large Stone Tiles").configure(STONE_CONFIGURER).build();
    public static final RechiseledBlockType STONE_BORDERED = create("stone_bordered", "Bordered Stone").configure(STONE_CONFIGURER).build();
    public static final RechiseledBlockType STONE_BRICK_PATTERN = create("stone_brick_pattern", "Stone Brick Pattern").configure(STONE_CONFIGURER).build();
    public static final RechiseledBlockType STONE_BRICK_PAVING = create("stone_brick_paving", "Stone Brick Paving").configure(STONE_CONFIGURER).build();
    public static final RechiseledBlockType STONE_CHISELED_BRICKS = create("stone_chiseled_bricks", "Chiseled Stone Bricks").configure(STONE_CONFIGURER).regularVariant(() -> Blocks.CHISELED_STONE_BRICKS).build();
    public static final RechiseledBlockType STONE_COBBLED = create("stone_cobbled", "Cobbled Stone").configure(STONE_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType STONE_CRUSHED = create("stone_crushed", "Crushed Stone").configure(STONE_CONFIGURER).build();
    public static final RechiseledBlockType STONE_DIAGONAL_BRICKS = create("stone_diagonal_bricks", "Diagonal Stone Bricks").configure(STONE_CONFIGURER).build();
    public static final RechiseledBlockType STONE_PATH = create("stone_path", "Stone Path").configure(STONE_CONFIGURER).build();
    public static final RechiseledBlockType STONE_ROTATED_BRICKS = create("stone_rotated_bricks", "Rotated Stone Bricks").configure(STONE_CONFIGURER).build();
    public static final RechiseledBlockType STONE_SLATED = create("stone_slated", "Slated Stone").configure(STONE_CONFIGURER).specification(BlockSpecification.PILLAR).noConnectingVariant().build();
    public static final RechiseledBlockType STONE_SMALL_BRICKS = create("stone_small_bricks", "Small Stone Bricks").configure(STONE_CONFIGURER).build();
    public static final RechiseledBlockType STONE_SMALL_TILES = create("stone_small_tiles", "Small Stone Tiles").configure(STONE_CONFIGURER).build();
    public static final RechiseledBlockType STONE_SMOOTH = create("stone_smooth", "Smooth Stone").configure(STONE_CONFIGURER).regularVariant(() -> Blocks.SMOOTH_STONE, null, () -> Blocks.SMOOTH_STONE_SLAB).build();
    public static final RechiseledBlockType STONE_SMOOTH_BRICK_PAVING = create("stone_smooth_brick_paving", "Smooth Stone Brick Paving").configure(STONE_CONFIGURER).build();
    public static final RechiseledBlockType STONE_SMOOTH_LARGE_TILES = create("stone_smooth_large_tiles", "Large Smooth Stone Tiles").configure(STONE_CONFIGURER).build();
    public static final RechiseledBlockType STONE_SMOOTH_ROTATED_BRICKS = create("stone_smooth_rotated_bricks", "Rotated Smooth Stone Bricks").configure(STONE_CONFIGURER).build();
    public static final RechiseledBlockType STONE_SMOOTH_TILES = create("stone_smooth_tiles", "Smooth Stone Tiles").configure(STONE_CONFIGURER).build();
    public static final RechiseledBlockType STONE_SQUARES = create("stone_squares", "Stone Squares").configure(STONE_CONFIGURER).build();
    public static final RechiseledBlockType STONE_TILES = create("stone_tiles", "Stone Tiles").configure(STONE_CONFIGURER).build();
    public static final RechiseledBlockType STONE_WAVES = create("stone_waves", "Stone Waves").configure(STONE_CONFIGURER).build();
    // Warped planks
    private static final Consumer<BlockProperties> WARPED_PLANKS_BLOCK_PROPERTIES = p -> p.mapColor(MapColor.WARPED_STEM).instrument(NoteBlockInstrument.BASS).destroyTime(2.0F).explosionResistance(3.0F).sound(BlockSoundSets.NETHER_WOOD);
    private static final Consumer<RechiseledBlockBuilder> WARPED_PLANKS_CONFIGURER = b -> b.properties(WARPED_PLANKS_BLOCK_PROPERTIES).miningTagsFrom(() -> Blocks.WARPED_PLANKS).recipe(BaseChiselingRecipes.WARPED_PLANKS).blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location()).itemAndBlockTag(Rechiseled.identifier("warped_planks")).withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier("warped_planks_stairs"))).withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier("warped_planks_slabs")));
    public static final RechiseledBlockType WARPED_PLANKS_BEAMS = create("warped_planks_beams", "Warped Plank Beams").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_BRICK_PATTERN = create("warped_planks_brick_pattern", "Warped Plank Brick Pattern").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_BRICK_PAVING = create("warped_planks_brick_paving", "Warped Plank Brick Paving").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_BRICKS = create("warped_planks_bricks", "Warped Plank Bricks").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_CRATE = create("warped_planks_crate", "Warped Planks Crate").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_DIAGONAL_STRIPES = create("warped_planks_diagonal_stripes", "Diagonal Warped Plank Stripes").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_DIAGONAL_TILES = create("warped_planks_diagonal_tiles", "Diagonal Warped Plank Tiles").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_DOTTED = create("warped_planks_dotted", "Dotted Warped Planks").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_FLOORING = create("warped_planks_flooring", "Warped Plank Flooring").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_LARGE_TILES = create("warped_planks_large_tiles", "Large Warped Plank Tiles").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_MOSAIC = create("warped_planks_mosaic", "Warped Plank Mosaic").configure(WARPED_PLANKS_CONFIGURER).noConnectingVariant().build();
    public static final RechiseledBlockType WARPED_PLANKS_PATTERN = create("warped_planks_pattern", "Warped Plank Pattern").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_ROTATED_BRICKS = create("warped_planks_rotated_bricks", "Rotated Warped Plank Bricks").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_SMALL_BRICKS = create("warped_planks_small_bricks", "Small Warped Plank Bricks").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_SMALL_TILES = create("warped_planks_small_tiles", "Small Warped Plank Tiles").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_SQUARES = create("warped_planks_squares", "Warped Plank Squares").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_TILES = create("warped_planks_tiles", "Warped Plank Tiles").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_WAVY = create("warped_planks_wavy", "Wavy Warped Planks").configure(WARPED_PLANKS_CONFIGURER).build();
    public static final RechiseledBlockType WARPED_PLANKS_WOVEN = create("warped_planks_woven", "Woven Warped Planks").configure(WARPED_PLANKS_CONFIGURER).build();

    private static RechiseledBlockBuilder create(String identifier, String translation){
        return Rechiseled.REGISTRATION.block(identifier).translation(translation);
    }

    private static RechiseledBlockType copper(String identifier, String translation, Consumer<RechiseledBlockBuilder> configurer){
        List<RechiseledBlockBuilderImpl> connectionGroup = new ArrayList<>();
        RechiseledBlockType unaffected = copperStage(COPPER_BLOCK_STAGES.weathering().unaffected(), identifier, translation, configurer, connectionGroup);
        COPPER_BLOCK_SHAPES.add(new CopperShape(identifier, translation, configurer, connectionGroup, unaffected));
        return unaffected;
    }

    private static RechiseledBlockType copperStage(CopperStage stage, String identifier, String translation, Consumer<RechiseledBlockBuilder> configurer, List<RechiseledBlockBuilderImpl> connectionGroup){
        String prefix = stage.prefix();
        RechiseledBlockBuilderImpl builder = (RechiseledBlockBuilderImpl)create(prefix + identifier, stage.translation() + translation);
        builder.properties(COPPER_BLOCK_BLOCK_PROPERTIES.andThen(p -> p.mapColor(COPPER_BLOCK_MAP_COLORS.pick(stage.weatherState()))))
            .miningTagsFrom(() -> Blocks.COPPER_BLOCK.weathering().unaffected())
            .recipe(stage.recipe())
            .blockTag(BlockTags.BLOCKS_MOTION_NO_LEAVES.location())
            .blockTag(BlockTags.COPPER.location(), false)
            .itemAndBlockTag(Rechiseled.identifier(prefix + "copper_block"))
            .withStairs(s -> s.itemAndBlockTag(Rechiseled.identifier(prefix + "copper_block_stairs")))
            .withSlabs(s -> s.itemAndBlockTag(Rechiseled.identifier(prefix + "copper_block_slabs")))
            .configure(configurer);
        // Waxed blocks don't weather and look the same as their unwaxed stage
        if(stage.waxed())
            builder.setTexture(WeatheringCopperCollection.PREFIXES.weathering().pick(stage.weatherState()) + identifier);
        else
            builder.setWeatherState(stage.weatherState());
        builder.setConnectionGroup(connectionGroup);
        connectionGroup.add(builder);
        return builder.build();
    }

    private static List<WeatheringCopperCollection<RechiseledBlockType>> createCopperStages(){
        // Create the other stages after all unaffected blocks, one stage at a time, such that the creative tab lists them per stage
        WeatheringCopperCollection<List<RechiseledBlockType>> stages = COPPER_BLOCK_STAGES.map(stage -> {
            List<RechiseledBlockType> types = new ArrayList<>();
            for(CopperShape shape : COPPER_BLOCK_SHAPES)
                types.add(!stage.waxed() && stage.weatherState() == WeatheringCopper.WeatherState.UNAFFECTED ? shape.unaffected() : copperStage(stage, shape.identifier(), shape.translation(), shape.configurer(), shape.connectionGroup()));
            return types;
        });

        // Group the stages per shape
        List<WeatheringCopperCollection<RechiseledBlockType>> blocks = new ArrayList<>();
        for(int i = 0; i < COPPER_BLOCK_SHAPES.size(); i++){
            int shape = i;
            blocks.add(stages.map(types -> types.get(shape)));
        }
        return blocks;
    }

    public static void forEachCopperOxidationPair(BiConsumer<Block,Block> consumer){
        for(WeatheringCopperCollection<RechiseledBlockType> blocks : COPPER_BLOCKS)
            blocks.weathering().progressMapping((block, next) -> forEachVariantPair(block, next, consumer));
    }

    public static void forEachCopperWaxingPair(BiConsumer<Block,Block> consumer){
        for(WeatheringCopperCollection<RechiseledBlockType> blocks : COPPER_BLOCKS)
            blocks.zipUnwaxedWaxed((block, waxed) -> forEachVariantPair(block, waxed, consumer));
    }

    private static void forEachVariantPair(RechiseledBlockType first, RechiseledBlockType second, BiConsumer<Block,Block> consumer){
        if(first.hasRegularVariant())
            consumer.accept(first.getRegularBlock(), second.getRegularBlock());
        if(first.hasConnectingVariant())
            consumer.accept(first.getConnectingBlock(), second.getConnectingBlock());
        if(first.hasRegularStairs())
            consumer.accept(first.getRegularStairs(), second.getRegularStairs());
        if(first.hasConnectingStairs())
            consumer.accept(first.getConnectingStairs(), second.getConnectingStairs());
        if(first.hasRegularSlab())
            consumer.accept(first.getRegularSlab(), second.getRegularSlab());
        if(first.hasConnectingSlab())
            consumer.accept(first.getConnectingSlab(), second.getConnectingSlab());
    }

    private static void createCopperMaps(){
        if(copperOxidations != null)
            return;
        Map<Block,Block> oxidations = new HashMap<>(), oxidationReversals = new HashMap<>(), waxings = new HashMap<>(), waxingReversals = new HashMap<>();
        forEachCopperOxidationPair((block, next) -> {
            oxidations.put(block, next);
            oxidationReversals.put(next, block);
        });
        forEachCopperWaxingPair((block, waxed) -> {
            waxings.put(block, waxed);
            waxingReversals.put(waxed, block);
        });
        copperOxidationReversals = oxidationReversals;
        copperWaxings = waxings;
        copperWaxingReversals = waxingReversals;
        copperOxidations = oxidations;
    }

    public static Optional<Block> getNextOxidation(Block block){
        createCopperMaps();
        return Optional.ofNullable(copperOxidations.get(block));
    }

    public static Optional<Block> getPreviousOxidation(Block block){
        createCopperMaps();
        return Optional.ofNullable(copperOxidationReversals.get(block));
    }

    public static Optional<Block> getWaxed(Block block){
        createCopperMaps();
        return Optional.ofNullable(copperWaxings.get(block));
    }

    public static Optional<Block> getUnwaxed(Block block){
        createCopperMaps();
        return Optional.ofNullable(copperWaxingReversals.get(block));
    }

    public static void init(){
        // Cause this class to be initialized
    }

    private record CopperStage(WeatheringCopper.WeatherState weatherState, boolean waxed, Identifier recipe, String translation) {

        String prefix(){
            return (this.waxed ? WeatheringCopperCollection.PREFIXES.waxed() : WeatheringCopperCollection.PREFIXES.weathering()).pick(this.weatherState);
        }
    }

    private record CopperShape(String identifier, String translation, Consumer<RechiseledBlockBuilder> configurer, List<RechiseledBlockBuilderImpl> connectionGroup, RechiseledBlockType unaffected) {
    }
}
