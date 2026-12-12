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
                    Block slab = builder.hasSlabs() && builder.getSlabs().hasConnectingVariant() ? builder.getSlabs().getConnectingBlock() : null;
                    // Get all blocks, stairs, and slabs this block connects to
                    List<Block> blocks = new ArrayList<>(), allStairs = new ArrayList<>(), allSlabs = new ArrayList<>();
                    for(RechiseledBlockBuilderImpl member : builder.getConnectionGroup()){
                        if(member.hasConnectingVariant())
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

    private void addBlockModel(BlockModelType modelType, Block modelBlock, List<Block> block, List<Block> stairs, List<Block> slab, String texturePath){
        ResourceLocation identifier = Registries.BLOCKS.getIdentifier(modelBlock);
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
                .connections("side", blockConnectionsSide(block, stairs, slab))
                .connections("up", blockConnectionsTop(block, stairs, slab))
                .connections("down", blockConnectionsBottom(block, stairs, slab))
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

    private void addStairsModels(BlockModelType modelType, Block modelStairs, List<Block> block, List<Block> stairs, List<Block> slab, String texturePath, BlockSpecification specification){
        ResourceLocation identifier = Registries.BLOCKS.getIdentifier(modelStairs);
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
                .connections("bottom", bottomStairConnectionsBottom(block, stairs, slab))
                .connections("side", bottomStairConnectionsSide(block, stairs, slab))
                .connections("top", bottomStairConnectionsTop(block, stairs, slab))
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
                .connections("bottom", bottomStairConnectionsBottom(block, stairs, slab))
                .connections("side", bottomStairConnectionsSide(block, stairs, slab))
                .connections("top", bottomStairConnectionsTop(block, stairs, slab))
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
                .connections("bottom", bottomStairConnectionsBottom(block, stairs, slab))
                .connections("side", bottomStairConnectionsSide(block, stairs, slab))
                .connections("top", bottomStairConnectionsTop(block, stairs, slab))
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
                .connections("bottom", topStairConnectionsBottom(block, stairs, slab))
                .connections("side", topStairConnectionsSide(block, stairs, slab))
                .connections("top", topStairConnectionsTop(block, stairs, slab))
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
                .connections("bottom", topStairConnectionsBottom(block, stairs, slab))
                .connections("side", topStairConnectionsSide(block, stairs, slab))
                .connections("top", topStairConnectionsTop(block, stairs, slab))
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
                .connections("bottom", topStairConnectionsBottom(block, stairs, slab))
                .connections("side", topStairConnectionsSide(block, stairs, slab))
                .connections("top", topStairConnectionsTop(block, stairs, slab))
                .build()
        ));
    }

    private void addSlabModels(BlockModelType modelType, Block modelSlab, List<Block> block, List<Block> stairs, List<Block> slab, String texturePath){
        ResourceLocation identifier = Registries.BLOCKS.getIdentifier(modelSlab);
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
                .connections("side", blockConnectionsSide(block, stairs, slab))
                .connections("up", blockConnectionsTop(block, stairs, slab))
                .connections("down", blockConnectionsBottom(block, stairs, slab))
                .build()
        ));
        this.addModel(new ResourceLocation(modelIdentifier.getNamespace(), modelIdentifier.getPath() + "_bottom"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(new ResourceLocation("block/slab"))
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", bottomSlabConnectionsBottom(block, stairs, slab))
                .connections("side", bottomSlabConnectionsSide(block, stairs, slab))
                .connections("top", bottomSlabConnectionsTop(block, stairs, slab))
                .build()
        ));
        this.addModel(new ResourceLocation(modelIdentifier.getNamespace(), modelIdentifier.getPath() + "_top"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(new ResourceLocation("block/slab_top"))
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
        ConnectionPredicate[] predicates = new ConnectionPredicate[blocks.size()];
        for(int i = 0; i < predicates.length; i++)
            predicates[i] = DefaultConnectionPredicates.matchBlock(blocks.get(i));
        return DefaultConnectionPredicates.or(predicates);
    }

    private static ConnectionPredicate isBlock(List<Block> block){
        if(block.get(0).getStateDefinition().getProperties().contains(RechiseledPillarBlock.AXIS_PROPERTY))
            //noinspection unchecked,SuspiciousNameCombination
            return DefaultConnectionPredicates.matchState(block, Pair.of(RechiseledPillarBlock.AXIS_PROPERTY, Direction.Axis.Y));
        return matchBlocks(block);
    }

    private static ConnectionPredicate isFullBlock(List<Block> block, List<Block> slab){
        if(slab.isEmpty())
            return isBlock(block);
        //noinspection unchecked
        return isBlock(block).or(DefaultConnectionPredicates.matchState(slab, Pair.of(RechiseledSlabBlock.TYPE, SlabType.DOUBLE)));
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

    private static ConnectionPredicate isSlab(List<Block> slab){
        return slab.isEmpty() ? DefaultConnectionPredicates.or() : matchBlocks(slab);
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
}
