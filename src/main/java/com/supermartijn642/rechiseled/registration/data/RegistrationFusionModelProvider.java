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
                    // Get all blocks the models should connect to
                    ConnectionGroup group = createConnectionGroup(builder);
                    // Add models
                    BlockModelType modelType = builder.getModelType() == null ? builder.getSpecification().getDefaultModelType() : builder.getModelType();
                    String texture = builder.getTexture();
                    this.addBlockModel(modelType, block, group, texture);
                    if(hasStairs)
                        this.addStairsModels(modelType, stairs, group, texture, builder.getSpecification());
                    if(hasSlab)
                        this.addSlabModels(modelType, slab, group, texture);
                }
            }
        );
    }

    private static ConnectionGroup createConnectionGroup(RechiseledBlockBuilderImpl builder){
        List<Block> blocks = new ArrayList<>();
        List<Block> stairs = new ArrayList<>();
        List<Block> slabs = new ArrayList<>();
        for(RechiseledBlockBuilderImpl member : builder.getConnectionGroup()){
            if(!member.hasConnectingVariant())
                continue;
            blocks.add(member.getConnectingBlock());
            if(member.hasStairs() && member.getStairs().hasConnectingVariant())
                stairs.add(member.getStairs().getConnectingBlock());
            if(member.hasSlabs() && member.getSlabs().hasConnectingVariant())
                slabs.add(member.getSlabs().getConnectingBlock());
        }
        return new ConnectionGroup(blocks, stairs, slabs);
    }

    private void addBlockModel(BlockModelType modelType, Block block, ConnectionGroup group, String texturePath){
        ResourceLocation identifier = Registries.BLOCKS.getIdentifier(block);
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
                .connections("side", blockConnectionsSide(group))
                .connections("up", blockConnectionsTop(group))
                .connections("down", blockConnectionsBottom(group))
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

    private void addStairsModels(BlockModelType modelType, Block stairs, ConnectionGroup group, String texturePath, BlockSpecification specification){
        ResourceLocation identifier = Registries.BLOCKS.getIdentifier(stairs);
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
                .connections("bottom", bottomStairConnectionsBottom(group))
                .connections("side", bottomStairConnectionsSide(group))
                .connections("top", bottomStairConnectionsTop(group))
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
                .connections("bottom", bottomStairConnectionsBottom(group))
                .connections("side", bottomStairConnectionsSide(group))
                .connections("top", bottomStairConnectionsTop(group))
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
                .connections("bottom", bottomStairConnectionsBottom(group))
                .connections("side", bottomStairConnectionsSide(group))
                .connections("top", bottomStairConnectionsTop(group))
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
                .connections("bottom", topStairConnectionsBottom(group))
                .connections("side", topStairConnectionsSide(group))
                .connections("top", topStairConnectionsTop(group))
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
                .connections("bottom", topStairConnectionsBottom(group))
                .connections("side", topStairConnectionsSide(group))
                .connections("top", topStairConnectionsTop(group))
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
                .connections("bottom", topStairConnectionsBottom(group))
                .connections("side", topStairConnectionsSide(group))
                .connections("top", topStairConnectionsTop(group))
                .build()
        ));
    }

    private void addSlabModels(BlockModelType modelType, Block slab, ConnectionGroup group, String texturePath){
        ResourceLocation identifier = Registries.BLOCKS.getIdentifier(slab);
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
                .connections("side", blockConnectionsSide(group))
                .connections("up", blockConnectionsTop(group))
                .connections("down", blockConnectionsBottom(group))
                .build()
        ));
        this.addModel(modelIdentifier.withSuffix("_bottom"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(ResourceLocation.withDefaultNamespace("block/slab"))
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", bottomSlabConnectionsBottom(group))
                .connections("side", bottomSlabConnectionsSide(group))
                .connections("top", bottomSlabConnectionsTop(group))
                .build()
        ));
        this.addModel(modelIdentifier.withSuffix("_top"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(ResourceLocation.withDefaultNamespace("block/slab_top"))
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", topSlabConnectionsBottom(group))
                .connections("side", topSlabConnectionsSide(group))
                .connections("top", topSlabConnectionsTop(group))
                .build()
        ));
    }

    private static ConnectionPredicate matchAnyBlock(List<Block> blocks){
        if(blocks.isEmpty())
            return DefaultConnectionPredicates.or();
        if(blocks.size() == 1)
            return DefaultConnectionPredicates.matchBlock(blocks.get(0));
        ConnectionPredicate[] predicates = new ConnectionPredicate[blocks.size()];
        for(int i = 0; i < predicates.length; i++)
            predicates[i] = DefaultConnectionPredicates.matchBlock(blocks.get(i));
        return DefaultConnectionPredicates.or(predicates);
    }

    private static ConnectionPredicate isBlock(ConnectionGroup group){
        if(group.blocks().get(0).getStateDefinition().getProperties().contains(RechiseledPillarBlock.AXIS_PROPERTY))
            //noinspection unchecked,SuspiciousNameCombination
            return DefaultConnectionPredicates.matchState(group.blocks(), Pair.of(RechiseledPillarBlock.AXIS_PROPERTY, Direction.Axis.Y));
        return matchAnyBlock(group.blocks());
    }

    private static ConnectionPredicate isFullBlock(ConnectionGroup group){
        if(group.slabs().isEmpty())
            return isBlock(group);
        //noinspection unchecked
        return isBlock(group).or(DefaultConnectionPredicates.matchState(group.slabs(), Pair.of(RechiseledSlabBlock.TYPE, SlabType.DOUBLE)));
    }

    private static ConnectionPredicate isStairs(ConnectionGroup group){
        return group.stairs().isEmpty() ? DefaultConnectionPredicates.or() : matchAnyBlock(group.stairs());
    }

    private static ConnectionPredicate isTopStairs(ConnectionGroup group){
        //noinspection unchecked,SuspiciousNameCombination
        return group.stairs().isEmpty() ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(group.stairs(), Pair.of(RechiseledStairBlock.HALF, Half.TOP));
    }

    private static ConnectionPredicate isBottomStairs(ConnectionGroup group){
        //noinspection unchecked,SuspiciousNameCombination
        return group.stairs().isEmpty() ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(group.stairs(), Pair.of(RechiseledStairBlock.HALF, Half.BOTTOM));
    }

    private static ConnectionPredicate isSlab(ConnectionGroup group){
        return group.slabs().isEmpty() ? DefaultConnectionPredicates.or() : matchAnyBlock(group.slabs());
    }

    private static ConnectionPredicate isTopSlab(ConnectionGroup group){
        //noinspection unchecked,SuspiciousNameCombination
        return group.slabs().isEmpty() ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(group.slabs(), Pair.of(RechiseledSlabBlock.TYPE, SlabType.TOP));
    }

    private static ConnectionPredicate isBottomSlab(ConnectionGroup group){
        //noinspection unchecked,SuspiciousNameCombination
        return group.slabs().isEmpty() ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(group.slabs(), Pair.of(RechiseledSlabBlock.TYPE, SlabType.BOTTOM));
    }

    private static ConnectionPredicate blockConnectionsSide(ConnectionGroup group){
        return DefaultConnectionPredicates.or(
            isFullBlock(group),
            isStairs(group),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isBottomSlab(group)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isTopSlab(group))
        );
    }

    private static ConnectionPredicate blockConnectionsTop(ConnectionGroup group){
        return DefaultConnectionPredicates.or(
            isFullBlock(group),
            isStairs(group),
            isTopSlab(group)
        );
    }

    private static ConnectionPredicate blockConnectionsBottom(ConnectionGroup group){
        return DefaultConnectionPredicates.or(
            isFullBlock(group),
            isStairs(group),
            isBottomSlab(group)
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsSide(ConnectionGroup group){
        return DefaultConnectionPredicates.or(
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.RIGHT)
                .and(isBottomSlab(group).or(isBottomStairs(group))),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isFullBlock(group).or(isTopSlab(group), isStairs(group)))
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsTop(ConnectionGroup group){
        return DefaultConnectionPredicates.or(
            isBottomSlab(group),
            isBottomStairs(group)
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsBottom(ConnectionGroup group){
        return blockConnectionsBottom(group);
    }

    private static ConnectionPredicate topSlabConnectionsSide(ConnectionGroup group){
        return DefaultConnectionPredicates.or(
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.RIGHT)
                .and(isTopSlab(group).or(isTopStairs(group))),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isFullBlock(group).or(isBottomSlab(group), isStairs(group)))
        );
    }

    private static ConnectionPredicate topSlabConnectionsTop(ConnectionGroup group){
        return blockConnectionsTop(group);
    }

    private static ConnectionPredicate topSlabConnectionsBottom(ConnectionGroup group){
        return DefaultConnectionPredicates.or(
            isTopSlab(group),
            isTopStairs(group)
        );
    }

    private static ConnectionPredicate bottomStairConnectionsSide(ConnectionGroup group){
        return DefaultConnectionPredicates.or(
            isFullBlock(group),
            isStairs(group),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP, ConnectionDirection.TOP_RIGHT, ConnectionDirection.RIGHT)
                .and(isBottomSlab(group)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isTopSlab(group))
        );
    }

    private static ConnectionPredicate bottomStairConnectionsTop(ConnectionGroup group){
        return DefaultConnectionPredicates.or(
            isBlock(group),
            isStairs(group),
            isSlab(group)
        );
    }

    private static ConnectionPredicate bottomStairConnectionsBottom(ConnectionGroup group){
        return blockConnectionsBottom(group);
    }

    private static ConnectionPredicate topStairConnectionsSide(ConnectionGroup group){
        return DefaultConnectionPredicates.or(
            isFullBlock(group),
            isStairs(group),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isBottomSlab(group)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_RIGHT, ConnectionDirection.RIGHT)
                .and(isTopSlab(group))
        );
    }

    private static ConnectionPredicate topStairConnectionsTop(ConnectionGroup group){
        return blockConnectionsTop(group);
    }

    private static ConnectionPredicate topStairConnectionsBottom(ConnectionGroup group){
        return bottomStairConnectionsTop(group);
    }

    @Override
    public String getName(){
        return "Registration Fusion Model Generator: " + this.registration.getModid();
    }

    private record ConnectionGroup(List<Block> blocks, List<Block> stairs, List<Block> slabs) {
    }
}
