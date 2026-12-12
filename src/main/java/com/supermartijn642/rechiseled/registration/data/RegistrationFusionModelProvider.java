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
                    // Get all blocks, stairs, and slabs which connect to each other
                    List<Block> blocks = new ArrayList<>(), allStairs = new ArrayList<>(), allSlabs = new ArrayList<>();
                    for(RechiseledBlockBuilderImpl groupBuilder : builder.getConnectionGroup()){
                        if(!groupBuilder.hasConnectingVariant())
                            continue;
                        blocks.add(groupBuilder.getConnectingBlock());
                        if(groupBuilder.hasStairs() && groupBuilder.getStairs().hasConnectingVariant())
                            allStairs.add(groupBuilder.getStairs().getConnectingBlock());
                        if(groupBuilder.hasSlabs() && groupBuilder.getSlabs().hasConnectingVariant())
                            allSlabs.add(groupBuilder.getSlabs().getConnectingBlock());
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

    private void addBlockModel(BlockModelType modelType, Block block, List<Block> blocks, List<Block> stairs, List<Block> slabs, String texturePath){
        ResourceLocation identifier = Registries.BLOCKS.getIdentifier(block);
        ResourceLocation texture = new ResourceLocation(identifier.getNamespace(), "block/" + texturePath);

        // Get textures
        ResourceLocation up = texture;
        ResourceLocation down = texture;
        ResourceLocation north = texture;
        ResourceLocation east = texture;
        ResourceLocation south = texture;
        ResourceLocation west = texture;
        ResourceLocation particle = texture;
        if(modelType == BlockModelType.CUBE){
            up = new ResourceLocation(texture.getNamespace(), texture.getPath() + "_up");
            down = new ResourceLocation(texture.getNamespace(), texture.getPath() + "_down");
            north = new ResourceLocation(texture.getNamespace(), texture.getPath() + "_north");
            east = new ResourceLocation(texture.getNamespace(), texture.getPath() + "_east");
            south = new ResourceLocation(texture.getNamespace(), texture.getPath() + "_south");
            west = new ResourceLocation(texture.getNamespace(), texture.getPath() + "_west");
            particle = up;
        }else if(modelType == BlockModelType.PILLAR){
            up = down = new ResourceLocation(texture.getNamespace(), texture.getPath() + "_end");
            north = east = south = west = new ResourceLocation(texture.getNamespace(), texture.getPath() + "_side");
            particle = north;
        }

        // Create models
        ResourceLocation modelIdentifier = new ResourceLocation(identifier.getNamespace(), "block/" + identifier.getPath());
        this.addModel(modelIdentifier, ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(new ResourceLocation("block/cube"))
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
                .connections("side", blockConnectionsSide(blocks, stairs, slabs))
                .connections("up", blockConnectionsTop(blocks, stairs, slabs))
                .connections("down", blockConnectionsBottom(blocks, stairs, slabs))
                .build()
        ));

        // Horizontal pillar models
        if(modelType == BlockModelType.PILLAR){
            this.addModel(new ResourceLocation(modelIdentifier.getNamespace(), modelIdentifier.getPath() + "_horizontal"), ModelInstance.of(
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

    private void addStairsModels(BlockModelType modelType, Block stairsBlock, List<Block> blocks, List<Block> stairs, List<Block> slabs, String texturePath, BlockSpecification specification){
        ResourceLocation identifier = Registries.BLOCKS.getIdentifier(stairsBlock);
        ResourceLocation texture = new ResourceLocation(identifier.getNamespace(), "block/" + texturePath);

        // Get textures
        ResourceLocation bottom = texture;
        ResourceLocation side = texture;
        ResourceLocation top = texture;
        if(modelType == BlockModelType.CUBE)
            throw new UnsupportedOperationException();
        if(modelType == BlockModelType.PILLAR){
            bottom = new ResourceLocation(texture.getNamespace(), texture.getPath() + "_end");
            side = new ResourceLocation(texture.getNamespace(), texture.getPath() + "_side");
            top = new ResourceLocation(texture.getNamespace(), texture.getPath() + "_end");
        }

        // Create models
        ResourceLocation modelIdentifier = new ResourceLocation(identifier.getNamespace(), "block/" + identifier.getPath());
        ResourceLocation parent = specification == BlockSpecification.GLASS || specification == BlockSpecification.GLASS_PILLAR ?
            Rechiseled.identifier("block/glass_stairs") : new ResourceLocation("block/stairs");
        this.addModel(new ResourceLocation(modelIdentifier.getNamespace(), modelIdentifier.getPath() + "_bottom"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(parent)
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", bottomStairConnectionsBottom(blocks, stairs, slabs))
                .connections("side", bottomStairConnectionsSide(blocks, stairs, slabs))
                .connections("top", bottomStairConnectionsTop(blocks, stairs, slabs))
                .build()
        ));
        parent = specification == BlockSpecification.GLASS || specification == BlockSpecification.GLASS_PILLAR ?
            Rechiseled.identifier("block/glass_inner_stairs") : new ResourceLocation("block/inner_stairs");
        this.addModel(new ResourceLocation(modelIdentifier.getNamespace(), modelIdentifier.getPath() + "_inner_bottom"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(parent)
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", bottomStairConnectionsBottom(blocks, stairs, slabs))
                .connections("side", bottomStairConnectionsSide(blocks, stairs, slabs))
                .connections("top", bottomStairConnectionsTop(blocks, stairs, slabs))
                .build()
        ));
        parent = specification == BlockSpecification.GLASS || specification == BlockSpecification.GLASS_PILLAR ?
            Rechiseled.identifier("block/glass_outer_stairs") : new ResourceLocation("block/outer_stairs");
        this.addModel(new ResourceLocation(modelIdentifier.getNamespace(), modelIdentifier.getPath() + "_outer_bottom"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(parent)
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", bottomStairConnectionsBottom(blocks, stairs, slabs))
                .connections("side", bottomStairConnectionsSide(blocks, stairs, slabs))
                .connections("top", bottomStairConnectionsTop(blocks, stairs, slabs))
                .build()
        ));
        parent = specification == BlockSpecification.GLASS || specification == BlockSpecification.GLASS_PILLAR ?
            Rechiseled.identifier("block/glass_stairs_top") : Rechiseled.identifier("block/stairs_top");
        this.addModel(new ResourceLocation(modelIdentifier.getNamespace(), modelIdentifier.getPath() + "_top"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(parent)
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", topStairConnectionsBottom(blocks, stairs, slabs))
                .connections("side", topStairConnectionsSide(blocks, stairs, slabs))
                .connections("top", topStairConnectionsTop(blocks, stairs, slabs))
                .build()
        ));
        parent = specification == BlockSpecification.GLASS || specification == BlockSpecification.GLASS_PILLAR ?
            Rechiseled.identifier("block/glass_inner_stairs_top") : Rechiseled.identifier("block/inner_stairs_top");
        this.addModel(new ResourceLocation(modelIdentifier.getNamespace(), modelIdentifier.getPath() + "_inner_top"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(parent)
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", topStairConnectionsBottom(blocks, stairs, slabs))
                .connections("side", topStairConnectionsSide(blocks, stairs, slabs))
                .connections("top", topStairConnectionsTop(blocks, stairs, slabs))
                .build()
        ));
        parent = specification == BlockSpecification.GLASS || specification == BlockSpecification.GLASS_PILLAR ?
            Rechiseled.identifier("block/glass_outer_stairs_top") : Rechiseled.identifier("block/outer_stairs_top");
        this.addModel(new ResourceLocation(modelIdentifier.getNamespace(), modelIdentifier.getPath() + "_outer_top"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(parent)
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", topStairConnectionsBottom(blocks, stairs, slabs))
                .connections("side", topStairConnectionsSide(blocks, stairs, slabs))
                .connections("top", topStairConnectionsTop(blocks, stairs, slabs))
                .build()
        ));
    }

    private void addSlabModels(BlockModelType modelType, Block slabBlock, List<Block> blocks, List<Block> stairs, List<Block> slabs, String texturePath){
        ResourceLocation identifier = Registries.BLOCKS.getIdentifier(slabBlock);
        ResourceLocation texture = new ResourceLocation(identifier.getNamespace(), "block/" + texturePath);

        // Get textures
        ResourceLocation bottom = texture;
        ResourceLocation side = texture;
        ResourceLocation top = texture;
        if(modelType == BlockModelType.CUBE)
            throw new UnsupportedOperationException();
        if(modelType == BlockModelType.PILLAR){
            bottom = new ResourceLocation(texture.getNamespace(), texture.getPath() + "_end");
            side = new ResourceLocation(texture.getNamespace(), texture.getPath() + "_side");
            top = new ResourceLocation(texture.getNamespace(), texture.getPath() + "_end");
        }

        // Create models
        ResourceLocation modelIdentifier = new ResourceLocation(identifier.getNamespace(), "block/" + identifier.getPath());
        this.addModel(new ResourceLocation(modelIdentifier.getNamespace(), modelIdentifier.getPath() + "_double"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(new ResourceLocation("block/cube"))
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
                .connections("side", blockConnectionsSide(blocks, stairs, slabs))
                .connections("up", blockConnectionsTop(blocks, stairs, slabs))
                .connections("down", blockConnectionsBottom(blocks, stairs, slabs))
                .build()
        ));
        this.addModel(new ResourceLocation(modelIdentifier.getNamespace(), modelIdentifier.getPath() + "_bottom"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(new ResourceLocation("block/slab"))
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", bottomSlabConnectionsBottom(blocks, stairs, slabs))
                .connections("side", bottomSlabConnectionsSide(blocks, stairs, slabs))
                .connections("top", bottomSlabConnectionsTop(blocks, stairs, slabs))
                .build()
        ));
        this.addModel(new ResourceLocation(modelIdentifier.getNamespace(), modelIdentifier.getPath() + "_top"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(new ResourceLocation("block/slab_top"))
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", topSlabConnectionsBottom(blocks, stairs, slabs))
                .connections("side", topSlabConnectionsSide(blocks, stairs, slabs))
                .connections("top", topSlabConnectionsTop(blocks, stairs, slabs))
                .build()
        ));
    }

    private static ConnectionPredicate matchBlocks(List<Block> blocks){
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
        return stairs.isEmpty() ? DefaultConnectionPredicates.or() : matchBlocks(stairs);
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
        return slabs.isEmpty() ? DefaultConnectionPredicates.or() : matchBlocks(slabs);
    }

    private static ConnectionPredicate isTopSlab(List<Block> slabs){
        //noinspection unchecked,SuspiciousNameCombination
        return slabs.isEmpty() ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(slabs, Pair.of(RechiseledSlabBlock.TYPE, SlabType.TOP));
    }

    private static ConnectionPredicate isBottomSlab(List<Block> slabs){
        //noinspection unchecked,SuspiciousNameCombination
        return slabs.isEmpty() ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(slabs, Pair.of(RechiseledSlabBlock.TYPE, SlabType.BOTTOM));
    }

    private static ConnectionPredicate blockConnectionsSide(List<Block> blocks, List<Block> stairs, List<Block> slabs){
        return DefaultConnectionPredicates.or(
            isFullBlock(blocks, slabs),
            isStairs(stairs),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isBottomSlab(slabs)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isTopSlab(slabs))
        );
    }

    private static ConnectionPredicate blockConnectionsTop(List<Block> blocks, List<Block> stairs, List<Block> slabs){
        return DefaultConnectionPredicates.or(
            isFullBlock(blocks, slabs),
            isStairs(stairs),
            isTopSlab(slabs)
        );
    }

    private static ConnectionPredicate blockConnectionsBottom(List<Block> blocks, List<Block> stairs, List<Block> slabs){
        return DefaultConnectionPredicates.or(
            isFullBlock(blocks, slabs),
            isStairs(stairs),
            isBottomSlab(slabs)
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsSide(List<Block> blocks, List<Block> stairs, List<Block> slabs){
        return DefaultConnectionPredicates.or(
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.RIGHT)
                .and(isBottomSlab(slabs).or(isBottomStairs(stairs))),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isFullBlock(blocks, slabs).or(isTopSlab(slabs), isStairs(stairs)))
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsTop(List<Block> blocks, List<Block> stairs, List<Block> slabs){
        return DefaultConnectionPredicates.or(
            isBottomSlab(slabs),
            isBottomStairs(stairs)
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsBottom(List<Block> blocks, List<Block> stairs, List<Block> slabs){
        return blockConnectionsBottom(blocks, stairs, slabs);
    }

    private static ConnectionPredicate topSlabConnectionsSide(List<Block> blocks, List<Block> stairs, List<Block> slabs){
        return DefaultConnectionPredicates.or(
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.RIGHT)
                .and(isTopSlab(slabs).or(isTopStairs(stairs))),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isFullBlock(blocks, slabs).or(isBottomSlab(slabs), isStairs(stairs)))
        );
    }

    private static ConnectionPredicate topSlabConnectionsTop(List<Block> blocks, List<Block> stairs, List<Block> slabs){
        return blockConnectionsTop(blocks, stairs, slabs);
    }

    private static ConnectionPredicate topSlabConnectionsBottom(List<Block> blocks, List<Block> stairs, List<Block> slabs){
        return DefaultConnectionPredicates.or(
            isTopSlab(slabs),
            isTopStairs(stairs)
        );
    }

    private static ConnectionPredicate bottomStairConnectionsSide(List<Block> blocks, List<Block> stairs, List<Block> slabs){
        return DefaultConnectionPredicates.or(
            isFullBlock(blocks, slabs),
            isStairs(stairs),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP, ConnectionDirection.TOP_RIGHT, ConnectionDirection.RIGHT)
                .and(isBottomSlab(slabs)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isTopSlab(slabs))
        );
    }

    private static ConnectionPredicate bottomStairConnectionsTop(List<Block> blocks, List<Block> stairs, List<Block> slabs){
        return DefaultConnectionPredicates.or(
            isBlock(blocks),
            isStairs(stairs),
            isSlab(slabs)
        );
    }

    private static ConnectionPredicate bottomStairConnectionsBottom(List<Block> blocks, List<Block> stairs, List<Block> slabs){
        return blockConnectionsBottom(blocks, stairs, slabs);
    }

    private static ConnectionPredicate topStairConnectionsSide(List<Block> blocks, List<Block> stairs, List<Block> slabs){
        return DefaultConnectionPredicates.or(
            isFullBlock(blocks, slabs),
            isStairs(stairs),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isBottomSlab(slabs)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_RIGHT, ConnectionDirection.RIGHT)
                .and(isTopSlab(slabs))
        );
    }

    private static ConnectionPredicate topStairConnectionsTop(List<Block> blocks, List<Block> stairs, List<Block> slabs){
        return blockConnectionsTop(blocks, stairs, slabs);
    }

    private static ConnectionPredicate topStairConnectionsBottom(List<Block> blocks, List<Block> stairs, List<Block> slabs){
        return bottomStairConnectionsTop(blocks, stairs, slabs);
    }

    @Override
    public String getName(){
        return "Registration Fusion Model Generator: " + this.registration.getModid();
    }
}
