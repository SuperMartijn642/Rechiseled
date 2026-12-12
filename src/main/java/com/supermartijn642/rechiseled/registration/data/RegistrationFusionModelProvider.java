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
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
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

    public RegistrationFusionModelProvider(RechiseledRegistrationImpl registration, FabricPackOutput output){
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
                    // Get all blocks, stairs, and slabs the models connect to
                    List<Block> blocks = new ArrayList<>();
                    List<Block> allStairs = new ArrayList<>();
                    List<Block> allSlabs = new ArrayList<>();
                    for(RechiseledBlockBuilderImpl member : builder.getConnectionGroup()){
                        if(!member.hasConnectingVariant())
                            continue;
                        blocks.add(member.getConnectingBlock());
                        if(member.hasStairs() && member.getStairs().hasConnectingVariant())
                            allStairs.add(member.getStairs().getConnectingBlock());
                        if(member.hasSlabs() && member.getSlabs().hasConnectingVariant())
                            allSlabs.add(member.getSlabs().getConnectingBlock());
                    }
                    // Add models
                    BlockModelType modelType = builder.getModelType() == null ? builder.getSpecification().getDefaultModelType() : builder.getModelType();
                    String texture = builder.getTexture();
                    this.addBlockModel(modelType, block, blocks, allStairs, allSlabs, texture);
                    if(hasStairs)
                        this.addStairsModels(modelType, stairs, blocks, allStairs, allSlabs, texture, builder.getSpecification());
                    if(hasSlab)
                        this.addSlabModels(modelType, slab, blocks, allStairs, allSlabs, texture);
                }
            }
        );
    }

    private void addBlockModel(BlockModelType modelType, Block block, List<Block> blocks, List<Block> allStairs, List<Block> allSlabs, String texturePath){
        Identifier identifier = Registries.BLOCKS.getIdentifier(block);
        Identifier texture = identifier.withPath("block/" + texturePath);

        // Get textures
        Identifier up = texture;
        Identifier down = texture;
        Identifier north = texture;
        Identifier east = texture;
        Identifier south = texture;
        Identifier west = texture;
        Identifier particle = texture;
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
        Identifier modelIdentifier = identifier.withPrefix("block/");
        this.addModel(modelIdentifier, ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(Identifier.withDefaultNamespace("block/cube"))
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
                .connections("side", blockConnectionsSide(blocks, allStairs, allSlabs))
                .connections("up", blockConnectionsTop(blocks, allStairs, allSlabs))
                .connections("down", blockConnectionsBottom(blocks, allStairs, allSlabs))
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

    private void addStairsModels(BlockModelType modelType, Block stairs, List<Block> blocks, List<Block> allStairs, List<Block> allSlabs, String texturePath, BlockSpecification specification){
        Identifier identifier = Registries.BLOCKS.getIdentifier(stairs);
        Identifier texture = identifier.withPath("block/" + texturePath);

        // Get textures
        Identifier bottom = texture;
        Identifier side = texture;
        Identifier top = texture;
        if(modelType == BlockModelType.CUBE)
            throw new UnsupportedOperationException();
        if(modelType == BlockModelType.PILLAR){
            bottom = texture.withSuffix("_end");
            side = texture.withSuffix("_side");
            top = texture.withSuffix("_end");
        }

        // Create models
        Identifier modelIdentifier = identifier.withPrefix("block/");
        Identifier parent = specification == BlockSpecification.GLASS || specification == BlockSpecification.GLASS_PILLAR ?
            Rechiseled.identifier("block/glass_stairs") : Identifier.withDefaultNamespace("block/stairs");
        this.addModel(modelIdentifier.withSuffix("_bottom"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(parent)
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", bottomStairConnectionsBottom(blocks, allStairs, allSlabs))
                .connections("side", bottomStairConnectionsSide(blocks, allStairs, allSlabs))
                .connections("top", bottomStairConnectionsTop(blocks, allStairs, allSlabs))
                .build()
        ));
        parent = specification == BlockSpecification.GLASS || specification == BlockSpecification.GLASS_PILLAR ?
            Rechiseled.identifier("block/glass_inner_stairs") : Identifier.withDefaultNamespace("block/inner_stairs");
        this.addModel(modelIdentifier.withSuffix("_inner_bottom"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(parent)
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", bottomStairConnectionsBottom(blocks, allStairs, allSlabs))
                .connections("side", bottomStairConnectionsSide(blocks, allStairs, allSlabs))
                .connections("top", bottomStairConnectionsTop(blocks, allStairs, allSlabs))
                .build()
        ));
        parent = specification == BlockSpecification.GLASS || specification == BlockSpecification.GLASS_PILLAR ?
            Rechiseled.identifier("block/glass_outer_stairs") : Identifier.withDefaultNamespace("block/outer_stairs");
        this.addModel(modelIdentifier.withSuffix("_outer_bottom"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(parent)
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", bottomStairConnectionsBottom(blocks, allStairs, allSlabs))
                .connections("side", bottomStairConnectionsSide(blocks, allStairs, allSlabs))
                .connections("top", bottomStairConnectionsTop(blocks, allStairs, allSlabs))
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
                .connections("bottom", topStairConnectionsBottom(blocks, allStairs, allSlabs))
                .connections("side", topStairConnectionsSide(blocks, allStairs, allSlabs))
                .connections("top", topStairConnectionsTop(blocks, allStairs, allSlabs))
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
                .connections("bottom", topStairConnectionsBottom(blocks, allStairs, allSlabs))
                .connections("side", topStairConnectionsSide(blocks, allStairs, allSlabs))
                .connections("top", topStairConnectionsTop(blocks, allStairs, allSlabs))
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
                .connections("bottom", topStairConnectionsBottom(blocks, allStairs, allSlabs))
                .connections("side", topStairConnectionsSide(blocks, allStairs, allSlabs))
                .connections("top", topStairConnectionsTop(blocks, allStairs, allSlabs))
                .build()
        ));
    }

    private void addSlabModels(BlockModelType modelType, Block slab, List<Block> blocks, List<Block> allStairs, List<Block> allSlabs, String texturePath){
        Identifier identifier = Registries.BLOCKS.getIdentifier(slab);
        Identifier texture = identifier.withPath("block/" + texturePath);

        // Get textures
        Identifier bottom = texture;
        Identifier side = texture;
        Identifier top = texture;
        if(modelType == BlockModelType.CUBE)
            throw new UnsupportedOperationException();
        if(modelType == BlockModelType.PILLAR){
            bottom = texture.withSuffix("_end");
            side = texture.withSuffix("_side");
            top = texture.withSuffix("_end");
        }

        // Create models
        Identifier modelIdentifier = identifier.withPrefix("block/");
        this.addModel(modelIdentifier.withSuffix("_double"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(Identifier.withDefaultNamespace("block/cube"))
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
                .connections("side", blockConnectionsSide(blocks, allStairs, allSlabs))
                .connections("up", blockConnectionsTop(blocks, allStairs, allSlabs))
                .connections("down", blockConnectionsBottom(blocks, allStairs, allSlabs))
                .build()
        ));
        this.addModel(modelIdentifier.withSuffix("_bottom"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(Identifier.withDefaultNamespace("block/slab"))
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", bottomSlabConnectionsBottom(blocks, allStairs, allSlabs))
                .connections("side", bottomSlabConnectionsSide(blocks, allStairs, allSlabs))
                .connections("top", bottomSlabConnectionsTop(blocks, allStairs, allSlabs))
                .build()
        ));
        this.addModel(modelIdentifier.withSuffix("_top"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(Identifier.withDefaultNamespace("block/slab_top"))
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", topSlabConnectionsBottom(blocks, allStairs, allSlabs))
                .connections("side", topSlabConnectionsSide(blocks, allStairs, allSlabs))
                .connections("top", topSlabConnectionsTop(blocks, allStairs, allSlabs))
                .build()
        ));
    }

    private static ConnectionPredicate matchBlocks(List<Block> blocks){
        if(blocks.isEmpty())
            return DefaultConnectionPredicates.or();
        if(blocks.size() == 1)
            return DefaultConnectionPredicates.matchBlock(blocks.get(0));
        ConnectionPredicate[] predicates = new ConnectionPredicate[blocks.size()];
        for(int i = 0; i < predicates.length; i++)
            predicates[i] = DefaultConnectionPredicates.matchBlock(blocks.get(i));
        return DefaultConnectionPredicates.or(predicates);
    }

    private static ConnectionPredicate isBlock(List<Block> blocks){
        if(blocks.get(0).getStateDefinition().getProperties().contains(RechiseledPillarBlock.AXIS_PROPERTY))
            //noinspection unchecked,SuspiciousNameCombination
            return DefaultConnectionPredicates.matchState(blocks, Pair.of(RechiseledPillarBlock.AXIS_PROPERTY, Direction.Axis.Y));
        return matchBlocks(blocks);
    }

    private static ConnectionPredicate isFullBlock(List<Block> blocks, List<Block> slabs){
        if(slabs.isEmpty())
            return isBlock(blocks);
        //noinspection unchecked
        return isBlock(blocks).or(DefaultConnectionPredicates.matchState(slabs, Pair.of(RechiseledSlabBlock.TYPE, SlabType.DOUBLE)));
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

    private static ConnectionPredicate isSlab(List<Block> slabs){
        return matchBlocks(slabs);
    }

    private static ConnectionPredicate isTopSlab(List<Block> slabs){
        //noinspection unchecked,SuspiciousNameCombination
        return slabs.isEmpty() ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(slabs, Pair.of(RechiseledSlabBlock.TYPE, SlabType.TOP));
    }

    private static ConnectionPredicate isBottomSlab(List<Block> slabs){
        //noinspection unchecked,SuspiciousNameCombination
        return slabs.isEmpty() ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(slabs, Pair.of(RechiseledSlabBlock.TYPE, SlabType.BOTTOM));
    }

    private static ConnectionPredicate blockConnectionsSide(List<Block> blocks, List<Block> allStairs, List<Block> allSlabs){
        return DefaultConnectionPredicates.or(
            isFullBlock(blocks, allSlabs),
            isStairs(allStairs),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isBottomSlab(allSlabs)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isTopSlab(allSlabs))
        );
    }

    private static ConnectionPredicate blockConnectionsTop(List<Block> blocks, List<Block> allStairs, List<Block> allSlabs){
        return DefaultConnectionPredicates.or(
            isFullBlock(blocks, allSlabs),
            isStairs(allStairs),
            isTopSlab(allSlabs)
        );
    }

    private static ConnectionPredicate blockConnectionsBottom(List<Block> blocks, List<Block> allStairs, List<Block> allSlabs){
        return DefaultConnectionPredicates.or(
            isFullBlock(blocks, allSlabs),
            isStairs(allStairs),
            isBottomSlab(allSlabs)
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsSide(List<Block> blocks, List<Block> allStairs, List<Block> allSlabs){
        return DefaultConnectionPredicates.or(
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.RIGHT)
                .and(isBottomSlab(allSlabs).or(isBottomStairs(allStairs))),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isFullBlock(blocks, allSlabs).or(isTopSlab(allSlabs), isStairs(allStairs)))
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsTop(List<Block> blocks, List<Block> allStairs, List<Block> allSlabs){
        return DefaultConnectionPredicates.or(
            isBottomSlab(allSlabs),
            isBottomStairs(allStairs)
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsBottom(List<Block> blocks, List<Block> allStairs, List<Block> allSlabs){
        return blockConnectionsBottom(blocks, allStairs, allSlabs);
    }

    private static ConnectionPredicate topSlabConnectionsSide(List<Block> blocks, List<Block> allStairs, List<Block> allSlabs){
        return DefaultConnectionPredicates.or(
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.RIGHT)
                .and(isTopSlab(allSlabs).or(isTopStairs(allStairs))),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isFullBlock(blocks, allSlabs).or(isBottomSlab(allSlabs), isStairs(allStairs)))
        );
    }

    private static ConnectionPredicate topSlabConnectionsTop(List<Block> blocks, List<Block> allStairs, List<Block> allSlabs){
        return blockConnectionsTop(blocks, allStairs, allSlabs);
    }

    private static ConnectionPredicate topSlabConnectionsBottom(List<Block> blocks, List<Block> allStairs, List<Block> allSlabs){
        return DefaultConnectionPredicates.or(
            isTopSlab(allSlabs),
            isTopStairs(allStairs)
        );
    }

    private static ConnectionPredicate bottomStairConnectionsSide(List<Block> blocks, List<Block> allStairs, List<Block> allSlabs){
        return DefaultConnectionPredicates.or(
            isFullBlock(blocks, allSlabs),
            isStairs(allStairs),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP, ConnectionDirection.TOP_RIGHT, ConnectionDirection.RIGHT)
                .and(isBottomSlab(allSlabs)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isTopSlab(allSlabs))
        );
    }

    private static ConnectionPredicate bottomStairConnectionsTop(List<Block> blocks, List<Block> allStairs, List<Block> allSlabs){
        return DefaultConnectionPredicates.or(
            isBlock(blocks),
            isStairs(allStairs),
            isSlab(allSlabs)
        );
    }

    private static ConnectionPredicate bottomStairConnectionsBottom(List<Block> blocks, List<Block> allStairs, List<Block> allSlabs){
        return blockConnectionsBottom(blocks, allStairs, allSlabs);
    }

    private static ConnectionPredicate topStairConnectionsSide(List<Block> blocks, List<Block> allStairs, List<Block> allSlabs){
        return DefaultConnectionPredicates.or(
            isFullBlock(blocks, allSlabs),
            isStairs(allStairs),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isBottomSlab(allSlabs)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_RIGHT, ConnectionDirection.RIGHT)
                .and(isTopSlab(allSlabs))
        );
    }

    private static ConnectionPredicate topStairConnectionsTop(List<Block> blocks, List<Block> allStairs, List<Block> allSlabs){
        return blockConnectionsTop(blocks, allStairs, allSlabs);
    }

    private static ConnectionPredicate topStairConnectionsBottom(List<Block> blocks, List<Block> allStairs, List<Block> allSlabs){
        return bottomStairConnectionsTop(blocks, allStairs, allSlabs);
    }

    @Override
    public String getName(){
        return "Registration Fusion Model Generator: " + this.registration.getModid();
    }
}
