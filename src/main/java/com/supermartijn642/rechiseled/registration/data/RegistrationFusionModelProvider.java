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
import net.minecraft.data.DataGenerator;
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

    public RegistrationFusionModelProvider(RechiseledRegistrationImpl registration, DataGenerator generator){
        super(registration.getModid(), generator);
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
                    Block slab = hasSlab ? builder.getSlabs().getConnectingBlock() : null;
                    // Get the blocks of all builders this block connects to
                    List<Block> blocks = new ArrayList<>(), stairBlocks = new ArrayList<>(), slabBlocks = new ArrayList<>();
                    for(RechiseledBlockBuilderImpl member : builder.getConnectionGroup()){
                        if(member.hasConnectingVariant()){
                            blocks.add(member.getConnectingBlock());
                            if(member.hasStairs() && member.getStairs().hasConnectingVariant())
                                stairBlocks.add(member.getStairs().getConnectingBlock());
                            if(member.hasSlabs() && member.getSlabs().hasConnectingVariant())
                                slabBlocks.add(member.getSlabs().getConnectingBlock());
                        }
                    }
                    // Add models
                    BlockModelType modelType = builder.getModelType() == null ? builder.getSpecification().getDefaultModelType() : builder.getModelType();
                    String texture = builder.getTexture();
                    this.addBlockModel(modelType, block, blocks, stairBlocks, slabBlocks, texture);
                    if(hasStairs)
                        this.addStairsModels(modelType, stairs, blocks, stairBlocks, slabBlocks, texture, builder.getSpecification());
                    if(hasSlab)
                        this.addSlabModels(modelType, slab, blocks, stairBlocks, slabBlocks, texture);
                }
            }
        );
    }

    private void addBlockModel(BlockModelType modelType, Block block, List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks, String texturePath){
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
                .connections("side", blockConnectionsSide(blocks, stairBlocks, slabBlocks))
                .connections("up", blockConnectionsTop(blocks, stairBlocks, slabBlocks))
                .connections("down", blockConnectionsBottom(blocks, stairBlocks, slabBlocks))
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

    private void addStairsModels(BlockModelType modelType, Block stairs, List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks, String texturePath, BlockSpecification specification){
        ResourceLocation identifier = Registries.BLOCKS.getIdentifier(stairs);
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
                .connections("bottom", bottomStairConnectionsBottom(blocks, stairBlocks, slabBlocks))
                .connections("side", bottomStairConnectionsSide(blocks, stairBlocks, slabBlocks))
                .connections("top", bottomStairConnectionsTop(blocks, stairBlocks, slabBlocks))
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
                .connections("bottom", bottomStairConnectionsBottom(blocks, stairBlocks, slabBlocks))
                .connections("side", bottomStairConnectionsSide(blocks, stairBlocks, slabBlocks))
                .connections("top", bottomStairConnectionsTop(blocks, stairBlocks, slabBlocks))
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
                .connections("bottom", bottomStairConnectionsBottom(blocks, stairBlocks, slabBlocks))
                .connections("side", bottomStairConnectionsSide(blocks, stairBlocks, slabBlocks))
                .connections("top", bottomStairConnectionsTop(blocks, stairBlocks, slabBlocks))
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
                .connections("bottom", topStairConnectionsBottom(blocks, stairBlocks, slabBlocks))
                .connections("side", topStairConnectionsSide(blocks, stairBlocks, slabBlocks))
                .connections("top", topStairConnectionsTop(blocks, stairBlocks, slabBlocks))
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
                .connections("bottom", topStairConnectionsBottom(blocks, stairBlocks, slabBlocks))
                .connections("side", topStairConnectionsSide(blocks, stairBlocks, slabBlocks))
                .connections("top", topStairConnectionsTop(blocks, stairBlocks, slabBlocks))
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
                .connections("bottom", topStairConnectionsBottom(blocks, stairBlocks, slabBlocks))
                .connections("side", topStairConnectionsSide(blocks, stairBlocks, slabBlocks))
                .connections("top", topStairConnectionsTop(blocks, stairBlocks, slabBlocks))
                .build()
        ));
    }

    private void addSlabModels(BlockModelType modelType, Block slab, List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks, String texturePath){
        ResourceLocation identifier = Registries.BLOCKS.getIdentifier(slab);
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
                .connections("side", blockConnectionsSide(blocks, stairBlocks, slabBlocks))
                .connections("up", blockConnectionsTop(blocks, stairBlocks, slabBlocks))
                .connections("down", blockConnectionsBottom(blocks, stairBlocks, slabBlocks))
                .build()
        ));
        this.addModel(new ResourceLocation(modelIdentifier.getNamespace(), modelIdentifier.getPath() + "_bottom"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(new ResourceLocation("block/slab"))
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", bottomSlabConnectionsBottom(blocks, stairBlocks, slabBlocks))
                .connections("side", bottomSlabConnectionsSide(blocks, stairBlocks, slabBlocks))
                .connections("top", bottomSlabConnectionsTop(blocks, stairBlocks, slabBlocks))
                .build()
        ));
        this.addModel(new ResourceLocation(modelIdentifier.getNamespace(), modelIdentifier.getPath() + "_top"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(new ResourceLocation("block/slab_top"))
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", topSlabConnectionsBottom(blocks, stairBlocks, slabBlocks))
                .connections("side", topSlabConnectionsSide(blocks, stairBlocks, slabBlocks))
                .connections("top", topSlabConnectionsTop(blocks, stairBlocks, slabBlocks))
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

    private static ConnectionPredicate isFullBlock(List<Block> blocks, List<Block> slabBlocks){
        if(slabBlocks.isEmpty())
            return isBlock(blocks);
        //noinspection unchecked
        return isBlock(blocks).or(DefaultConnectionPredicates.matchState(slabBlocks, Pair.of(RechiseledSlabBlock.TYPE, SlabType.DOUBLE)));
    }

    private static ConnectionPredicate isStairs(List<Block> stairBlocks){
        return stairBlocks.isEmpty() ? DefaultConnectionPredicates.or() : matchBlocks(stairBlocks);
    }

    private static ConnectionPredicate isTopStairs(List<Block> stairBlocks){
        //noinspection unchecked,SuspiciousNameCombination
        return stairBlocks.isEmpty() ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(stairBlocks, Pair.of(RechiseledStairBlock.HALF, Half.TOP));
    }

    private static ConnectionPredicate isBottomStairs(List<Block> stairBlocks){
        //noinspection unchecked,SuspiciousNameCombination
        return stairBlocks.isEmpty() ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(stairBlocks, Pair.of(RechiseledStairBlock.HALF, Half.BOTTOM));
    }

    private static ConnectionPredicate isSlab(List<Block> slabBlocks){
        return slabBlocks.isEmpty() ? DefaultConnectionPredicates.or() : matchBlocks(slabBlocks);
    }

    private static ConnectionPredicate isTopSlab(List<Block> slabBlocks){
        //noinspection unchecked,SuspiciousNameCombination
        return slabBlocks.isEmpty() ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(slabBlocks, Pair.of(RechiseledSlabBlock.TYPE, SlabType.TOP));
    }

    private static ConnectionPredicate isBottomSlab(List<Block> slabBlocks){
        //noinspection unchecked,SuspiciousNameCombination
        return slabBlocks.isEmpty() ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(slabBlocks, Pair.of(RechiseledSlabBlock.TYPE, SlabType.BOTTOM));
    }

    private static ConnectionPredicate blockConnectionsSide(List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks){
        return DefaultConnectionPredicates.or(
            isFullBlock(blocks, slabBlocks),
            isStairs(stairBlocks),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isBottomSlab(slabBlocks)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isTopSlab(slabBlocks))
        );
    }

    private static ConnectionPredicate blockConnectionsTop(List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks){
        return DefaultConnectionPredicates.or(
            isFullBlock(blocks, slabBlocks),
            isStairs(stairBlocks),
            isTopSlab(slabBlocks)
        );
    }

    private static ConnectionPredicate blockConnectionsBottom(List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks){
        return DefaultConnectionPredicates.or(
            isFullBlock(blocks, slabBlocks),
            isStairs(stairBlocks),
            isBottomSlab(slabBlocks)
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsSide(List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks){
        return DefaultConnectionPredicates.or(
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.RIGHT)
                .and(isBottomSlab(slabBlocks).or(isBottomStairs(stairBlocks))),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isFullBlock(blocks, slabBlocks).or(isTopSlab(slabBlocks), isStairs(stairBlocks)))
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsTop(List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks){
        return DefaultConnectionPredicates.or(
            isBottomSlab(slabBlocks),
            isBottomStairs(stairBlocks)
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsBottom(List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks){
        return blockConnectionsBottom(blocks, stairBlocks, slabBlocks);
    }

    private static ConnectionPredicate topSlabConnectionsSide(List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks){
        return DefaultConnectionPredicates.or(
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.RIGHT)
                .and(isTopSlab(slabBlocks).or(isTopStairs(stairBlocks))),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isFullBlock(blocks, slabBlocks).or(isBottomSlab(slabBlocks), isStairs(stairBlocks)))
        );
    }

    private static ConnectionPredicate topSlabConnectionsTop(List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks){
        return blockConnectionsTop(blocks, stairBlocks, slabBlocks);
    }

    private static ConnectionPredicate topSlabConnectionsBottom(List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks){
        return DefaultConnectionPredicates.or(
            isTopSlab(slabBlocks),
            isTopStairs(stairBlocks)
        );
    }

    private static ConnectionPredicate bottomStairConnectionsSide(List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks){
        return DefaultConnectionPredicates.or(
            isFullBlock(blocks, slabBlocks),
            isStairs(stairBlocks),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP, ConnectionDirection.TOP_RIGHT, ConnectionDirection.RIGHT)
                .and(isBottomSlab(slabBlocks)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isTopSlab(slabBlocks))
        );
    }

    private static ConnectionPredicate bottomStairConnectionsTop(List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks){
        return DefaultConnectionPredicates.or(
            isBlock(blocks),
            isStairs(stairBlocks),
            isSlab(slabBlocks)
        );
    }

    private static ConnectionPredicate bottomStairConnectionsBottom(List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks){
        return blockConnectionsBottom(blocks, stairBlocks, slabBlocks);
    }

    private static ConnectionPredicate topStairConnectionsSide(List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks){
        return DefaultConnectionPredicates.or(
            isFullBlock(blocks, slabBlocks),
            isStairs(stairBlocks),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isBottomSlab(slabBlocks)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_RIGHT, ConnectionDirection.RIGHT)
                .and(isTopSlab(slabBlocks))
        );
    }

    private static ConnectionPredicate topStairConnectionsTop(List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks){
        return blockConnectionsTop(blocks, stairBlocks, slabBlocks);
    }

    private static ConnectionPredicate topStairConnectionsBottom(List<Block> blocks, List<Block> stairBlocks, List<Block> slabBlocks){
        return bottomStairConnectionsTop(blocks, stairBlocks, slabBlocks);
    }
}
