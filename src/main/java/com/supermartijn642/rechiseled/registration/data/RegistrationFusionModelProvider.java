package com.supermartijn642.rechiseled.registration.data;

import com.supermartijn642.core.registry.Registries;
import com.supermartijn642.fusion.api.model.DefaultModelTypes;
import com.supermartijn642.fusion.api.model.ModelInstance;
import com.supermartijn642.fusion.api.model.types.connecting.ConnectingModelData;
import com.supermartijn642.fusion.api.provider.FusionModelProvider;
import com.supermartijn642.fusion.api.texture.types.connecting.predicates.ConnectionDirection;
import com.supermartijn642.fusion.api.texture.types.connecting.predicates.ConnectionPredicate;
import com.supermartijn642.fusion.api.texture.types.connecting.predicates.DefaultConnectionPredicates;
import com.supermartijn642.fusion.api.util.Pair;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.api.blocks.BlockModelType;
import com.supermartijn642.rechiseled.api.blocks.BlockSpecification;
import com.supermartijn642.rechiseled.blocks.RechiseledPillarBlock;
import com.supermartijn642.rechiseled.blocks.RechiseledSlabBlock;
import com.supermartijn642.rechiseled.blocks.RechiseledStairBlock;
import com.supermartijn642.rechiseled.registration.RechiseledBlockBuilderImpl;
import com.supermartijn642.rechiseled.registration.RechiseledRegistrationImpl;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.ArrayList;
import java.util.List;

/**
 * Created 05/05/2023 by SuperMartijn642
 */
public class RegistrationFusionModelProvider extends FusionModelProvider {

    private final RechiseledRegistrationImpl registration;

    public RegistrationFusionModelProvider(RechiseledRegistrationImpl registration, PackOutput output){
        super(registration.getModid(), output);
        this.registration = registration;
    }

    @Override
    protected void generate(){
        if(!this.registration.providersRegistered)
            return;
        this.registration.getBlockBuilders().forEach(
            builder -> {
                if(builder.hasConnectingVariant()){
                    // Get block, stairs, and slab
                    Block block = builder.getConnectingBlock();
                    boolean hasStairs = builder.hasStairs() && builder.getStairs().hasConnectingVariant();
                    Block stairs = hasStairs ? builder.getStairs().getConnectingBlock() : null;
                    boolean hasSlab = builder.hasSlabs() && builder.getSlabs().hasConnectingVariant();
                    Block slab = builder.hasSlabs() && builder.getSlabs().hasConnectingVariant() ? builder.getSlabs().getConnectingBlock() : null;
                    // Get all blocks, stairs, and slabs this block connects to
                    List<Block> blocks = new ArrayList<>(), stairsList = new ArrayList<>(), slabs = new ArrayList<>();
                    for(RechiseledBlockBuilderImpl groupBuilder : builder.getConnectionGroup()){
                        if(groupBuilder.hasConnectingVariant())
                            blocks.add(groupBuilder.getConnectingBlock());
                        if(groupBuilder.hasStairs() && groupBuilder.getStairs().hasConnectingVariant())
                            stairsList.add(groupBuilder.getStairs().getConnectingBlock());
                        if(groupBuilder.hasSlabs() && groupBuilder.getSlabs().hasConnectingVariant())
                            slabs.add(groupBuilder.getSlabs().getConnectingBlock());
                    }
                    // Add models
                    BlockModelType modelType = builder.getModelType() == null ? builder.getSpecification().getDefaultModelType() : builder.getModelType();
                    String texture = builder.getTexture();
                    this.addBlockModel(modelType, block, blocks, stairsList, slabs, texture);
                    if(hasStairs)
                        this.addStairsModels(modelType, stairs, blocks, stairsList, slabs, texture, builder.getSpecification());
                    if(hasSlab)
                        this.addSlabModels(modelType, slab, blocks, stairsList, slabs, texture);
                }
            }
        );
    }

    private void addBlockModel(BlockModelType modelType, Block self, List<Block> block, List<Block> stairs, List<Block> slab, String texturePath){
        ResourceLocation identifier = Registries.BLOCKS.getIdentifier(self);
        ResourceLocation texture = identifier.withPath("block/" + texturePath);

        // Get textures
        ResourceLocation up = texture;
        ResourceLocation down = texture;
        ResourceLocation north = texture;
        ResourceLocation east = texture;
        ResourceLocation south = texture;
        ResourceLocation west = texture;
        ResourceLocation particle = texture;
        if(modelType == BlockModelType.CUBE){
            up = texture.withSuffix("_up");
            down = texture.withSuffix("_down");
            north = texture.withSuffix("_north");
            east = texture.withSuffix("_east");
            south = texture.withSuffix("_south");
            west = texture.withSuffix("_west");
            particle = up;
        }else if(modelType == BlockModelType.PILLAR){
            up = down = texture.withSuffix("_end");
            north = east = south = west = texture.withSuffix("_side");
            particle = north;
        }

        // Create models
        ResourceLocation modelIdentifier = identifier.withPrefix("block/");
        this.addModel(modelIdentifier, ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(ResourceLocation.withDefaultNamespace("block/cube"))
                .material("up", up)
                .material("down", down)
                .material("north", north)
                .material("east", east)
                .material("south", south)
                .material("west", west)
                .material("particle", particle)
                .connections("north", "side")
                .connections("east", "side")
                .connections("south", "side")
                .connections("west", "side")
                .connections("side", blockConnectionsSide(block, stairs, slab))
                .connections("up", blockConnectionsTop(block, stairs, slab))
                .connections("down", blockConnectionsBottom(block, stairs, slab))
                .build()
        ));

        // Horizontal pillar models
        if(modelType == BlockModelType.PILLAR){
            this.addModel(modelIdentifier.withSuffix("_horizontal"), ModelInstance.of(
                DefaultModelTypes.CONNECTING,
                ConnectingModelData.builder()
                    .parent(modelIdentifier)
                    .connections("up", "all")
                    .connections("down", "all")
                    .connections("north", "all")
                    .connections("east", "all")
                    .connections("south", "all")
                    .connections("west", "all")
                    .connections("all", DefaultConnectionPredicates.isSameState())
                    .build()
            ));
        }
    }

    private void addStairsModels(BlockModelType modelType, Block self, List<Block> block, List<Block> stairs, List<Block> slab, String texturePath, BlockSpecification specification){
        ResourceLocation identifier = Registries.BLOCKS.getIdentifier(self);
        ResourceLocation texture = identifier.withPath("block/" + texturePath);

        // Get textures
        ResourceLocation bottom = texture;
        ResourceLocation side = texture;
        ResourceLocation top = texture;
        if(modelType == BlockModelType.CUBE)
            throw new UnsupportedOperationException();
        if(modelType == BlockModelType.PILLAR){
            bottom = texture.withSuffix("_end");
            side = texture.withSuffix("_side");
            top = texture.withSuffix("_end");
        }

        // Create models
        ResourceLocation modelIdentifier = identifier.withPrefix("block/");
        ResourceLocation parent = specification == BlockSpecification.GLASS || specification == BlockSpecification.GLASS_PILLAR ?
            Rechiseled.identifier("block/glass_stairs") : ResourceLocation.withDefaultNamespace("block/stairs");
        this.addModel(modelIdentifier.withSuffix("_bottom"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(parent)
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", bottomStairConnectionsBottom(block, stairs, slab))
                .connections("side", bottomStairConnectionsSide(block, stairs, slab))
                .connections("top", bottomStairConnectionsTop(block, stairs, slab))
                .build()
        ));
        parent = specification == BlockSpecification.GLASS || specification == BlockSpecification.GLASS_PILLAR ?
            Rechiseled.identifier("block/glass_inner_stairs") : ResourceLocation.withDefaultNamespace("block/inner_stairs");
        this.addModel(modelIdentifier.withSuffix("_inner_bottom"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(parent)
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", bottomStairConnectionsBottom(block, stairs, slab))
                .connections("side", bottomStairConnectionsSide(block, stairs, slab))
                .connections("top", bottomStairConnectionsTop(block, stairs, slab))
                .build()
        ));
        parent = specification == BlockSpecification.GLASS || specification == BlockSpecification.GLASS_PILLAR ?
            Rechiseled.identifier("block/glass_outer_stairs") : ResourceLocation.withDefaultNamespace("block/outer_stairs");
        this.addModel(modelIdentifier.withSuffix("_outer_bottom"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(parent)
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", bottomStairConnectionsBottom(block, stairs, slab))
                .connections("side", bottomStairConnectionsSide(block, stairs, slab))
                .connections("top", bottomStairConnectionsTop(block, stairs, slab))
                .build()
        ));
        parent = specification == BlockSpecification.GLASS || specification == BlockSpecification.GLASS_PILLAR ?
            Rechiseled.identifier("block/glass_stairs_top") : Rechiseled.identifier("block/stairs_top");
        this.addModel(modelIdentifier.withSuffix("_top"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(parent)
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", topStairConnectionsBottom(block, stairs, slab))
                .connections("side", topStairConnectionsSide(block, stairs, slab))
                .connections("top", topStairConnectionsTop(block, stairs, slab))
                .build()
        ));
        parent = specification == BlockSpecification.GLASS || specification == BlockSpecification.GLASS_PILLAR ?
            Rechiseled.identifier("block/glass_inner_stairs_top") : Rechiseled.identifier("block/inner_stairs_top");
        this.addModel(modelIdentifier.withSuffix("_inner_top"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(parent)
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", topStairConnectionsBottom(block, stairs, slab))
                .connections("side", topStairConnectionsSide(block, stairs, slab))
                .connections("top", topStairConnectionsTop(block, stairs, slab))
                .build()
        ));
        parent = specification == BlockSpecification.GLASS || specification == BlockSpecification.GLASS_PILLAR ?
            Rechiseled.identifier("block/glass_outer_stairs_top") : Rechiseled.identifier("block/outer_stairs_top");
        this.addModel(modelIdentifier.withSuffix("_outer_top"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(parent)
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", topStairConnectionsBottom(block, stairs, slab))
                .connections("side", topStairConnectionsSide(block, stairs, slab))
                .connections("top", topStairConnectionsTop(block, stairs, slab))
                .build()
        ));
    }

    private void addSlabModels(BlockModelType modelType, Block self, List<Block> block, List<Block> stairs, List<Block> slab, String texturePath){
        ResourceLocation identifier = Registries.BLOCKS.getIdentifier(self);
        ResourceLocation texture = identifier.withPath("block/" + texturePath);

        // Get textures
        ResourceLocation bottom = texture;
        ResourceLocation side = texture;
        ResourceLocation top = texture;
        if(modelType == BlockModelType.CUBE)
            throw new UnsupportedOperationException();
        if(modelType == BlockModelType.PILLAR){
            bottom = texture.withSuffix("_end");
            side = texture.withSuffix("_side");
            top = texture.withSuffix("_end");
        }

        // Create models
        ResourceLocation modelIdentifier = identifier.withPrefix("block/");
        this.addModel(modelIdentifier.withSuffix("_double"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(ResourceLocation.withDefaultNamespace("block/cube"))
                .material("up", top)
                .material("down", bottom)
                .material("north", "#side")
                .material("east", "#side")
                .material("south", "#side")
                .material("west", "#side")
                .material("particle", "#side")
                .material("side", side)
                .connections("north", "side")
                .connections("east", "side")
                .connections("south", "side")
                .connections("west", "side")
                .connections("side", blockConnectionsSide(block, stairs, slab))
                .connections("up", blockConnectionsTop(block, stairs, slab))
                .connections("down", blockConnectionsBottom(block, stairs, slab))
                .build()
        ));
        this.addModel(modelIdentifier.withSuffix("_bottom"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(ResourceLocation.withDefaultNamespace("block/slab"))
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", bottomSlabConnectionsBottom(block, stairs, slab))
                .connections("side", bottomSlabConnectionsSide(block, stairs, slab))
                .connections("top", bottomSlabConnectionsTop(block, stairs, slab))
                .build()
        ));
        this.addModel(modelIdentifier.withSuffix("_top"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(ResourceLocation.withDefaultNamespace("block/slab_top"))
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", topSlabConnectionsBottom(block, stairs, slab))
                .connections("side", topSlabConnectionsSide(block, stairs, slab))
                .connections("top", topSlabConnectionsTop(block, stairs, slab))
                .build()
        ));
    }

    private static ConnectionPredicate matchBlocks(List<Block> blocks){
        List<ConnectionPredicate> predicates = new ArrayList<>();
        for(Block block : blocks)
            predicates.add(DefaultConnectionPredicates.matchBlock(block));
        return DefaultConnectionPredicates.or(predicates.toArray(new ConnectionPredicate[0]));
    }

    private static ConnectionPredicate isBlock(List<Block> blocks){
        List<ConnectionPredicate> predicates = new ArrayList<>();
        for(Block block : blocks){
            if(block.getStateDefinition().getProperties().contains(RechiseledPillarBlock.AXIS_PROPERTY))
                //noinspection unchecked,SuspiciousNameCombination
                predicates.add(DefaultConnectionPredicates.matchState(List.of(block), Pair.of(RechiseledPillarBlock.AXIS_PROPERTY, Direction.Axis.Y)));
            else
                predicates.add(DefaultConnectionPredicates.matchBlock(block));
        }
        return DefaultConnectionPredicates.or(predicates.toArray(new ConnectionPredicate[0]));
    }

    private static ConnectionPredicate isFullBlock(List<Block> block, List<Block> slab){
        if(slab.isEmpty())
            return isBlock(block);
        //noinspection unchecked
        return isBlock(block).or(DefaultConnectionPredicates.matchState(slab, Pair.of(RechiseledSlabBlock.TYPE, SlabType.DOUBLE)));
    }

    private static ConnectionPredicate isStairs(List<Block> stairs){
        return matchBlocks(stairs);
    }

    private static ConnectionPredicate isTopStairs(List<Block> stairs){
        //noinspection unchecked,SuspiciousNameCombination
        return stairs.isEmpty() ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(stairs, Pair.of(RechiseledStairBlock.HALF, Half.TOP));
    }

    private static ConnectionPredicate isBottomStairs(List<Block> stairs){
        //noinspection unchecked,SuspiciousNameCombination
        return stairs.isEmpty() ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(stairs, Pair.of(RechiseledStairBlock.HALF, Half.BOTTOM));
    }

    private static ConnectionPredicate isSlab(List<Block> slab){
        return matchBlocks(slab);
    }

    private static ConnectionPredicate isTopSlab(List<Block> slab){
        //noinspection unchecked,SuspiciousNameCombination
        return slab.isEmpty() ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(slab, Pair.of(RechiseledSlabBlock.TYPE, SlabType.TOP));
    }

    private static ConnectionPredicate isBottomSlab(List<Block> slab){
        //noinspection unchecked,SuspiciousNameCombination
        return slab.isEmpty() ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(slab, Pair.of(RechiseledSlabBlock.TYPE, SlabType.BOTTOM));
    }

    private static ConnectionPredicate blockConnectionsSide(List<Block> block, List<Block> stairs, List<Block> slab){
        return DefaultConnectionPredicates.or(
            isFullBlock(block, slab),
            isStairs(stairs),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isBottomSlab(slab)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isTopSlab(slab))
        );
    }

    private static ConnectionPredicate blockConnectionsTop(List<Block> block, List<Block> stairs, List<Block> slab){
        return DefaultConnectionPredicates.or(
            isFullBlock(block, slab),
            isStairs(stairs),
            isTopSlab(slab)
        );
    }

    private static ConnectionPredicate blockConnectionsBottom(List<Block> block, List<Block> stairs, List<Block> slab){
        return DefaultConnectionPredicates.or(
            isFullBlock(block, slab),
            isStairs(stairs),
            isBottomSlab(slab)
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsSide(List<Block> block, List<Block> stairs, List<Block> slab){
        return DefaultConnectionPredicates.or(
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.RIGHT)
                .and(isBottomSlab(slab).or(isBottomStairs(stairs))),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isFullBlock(block, slab).or(isTopSlab(slab), isStairs(stairs)))
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsTop(List<Block> block, List<Block> stairs, List<Block> slab){
        return DefaultConnectionPredicates.or(
            isBottomSlab(slab),
            isBottomStairs(stairs)
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsBottom(List<Block> block, List<Block> stairs, List<Block> slab){
        return blockConnectionsBottom(block, stairs, slab);
    }

    private static ConnectionPredicate topSlabConnectionsSide(List<Block> block, List<Block> stairs, List<Block> slab){
        return DefaultConnectionPredicates.or(
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.RIGHT)
                .and(isTopSlab(slab).or(isTopStairs(stairs))),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isFullBlock(block, slab).or(isBottomSlab(slab), isStairs(stairs)))
        );
    }

    private static ConnectionPredicate topSlabConnectionsTop(List<Block> block, List<Block> stairs, List<Block> slab){
        return blockConnectionsTop(block, stairs, slab);
    }

    private static ConnectionPredicate topSlabConnectionsBottom(List<Block> block, List<Block> stairs, List<Block> slab){
        return DefaultConnectionPredicates.or(
            isTopSlab(slab),
            isTopStairs(stairs)
        );
    }

    private static ConnectionPredicate bottomStairConnectionsSide(List<Block> block, List<Block> stairs, List<Block> slab){
        return DefaultConnectionPredicates.or(
            isFullBlock(block, slab),
            isStairs(stairs),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP, ConnectionDirection.TOP_RIGHT, ConnectionDirection.RIGHT)
                .and(isBottomSlab(slab)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isTopSlab(slab))
        );
    }

    private static ConnectionPredicate bottomStairConnectionsTop(List<Block> block, List<Block> stairs, List<Block> slab){
        return DefaultConnectionPredicates.or(
            isBlock(block),
            isStairs(stairs),
            isSlab(slab)
        );
    }

    private static ConnectionPredicate bottomStairConnectionsBottom(List<Block> block, List<Block> stairs, List<Block> slab){
        return blockConnectionsBottom(block, stairs, slab);
    }

    private static ConnectionPredicate topStairConnectionsSide(List<Block> block, List<Block> stairs, List<Block> slab){
        return DefaultConnectionPredicates.or(
            isFullBlock(block, slab),
            isStairs(stairs),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isBottomSlab(slab)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_RIGHT, ConnectionDirection.RIGHT)
                .and(isTopSlab(slab))
        );
    }

    private static ConnectionPredicate topStairConnectionsTop(List<Block> block, List<Block> stairs, List<Block> slab){
        return blockConnectionsTop(block, stairs, slab);
    }

    private static ConnectionPredicate topStairConnectionsBottom(List<Block> block, List<Block> stairs, List<Block> slab){
        return bottomStairConnectionsTop(block, stairs, slab);
    }

    @Override
    public String getName(){
        return "Registration Fusion Model Generator: " + this.registration.getModid();
    }
}
