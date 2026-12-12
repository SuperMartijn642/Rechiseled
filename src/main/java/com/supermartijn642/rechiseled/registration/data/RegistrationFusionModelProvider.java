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
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created 05/05/2023 by SuperMartijn642
 */
public class RegistrationFusionModelProvider extends FusionModelProvider {

    // Maps each connecting block, stairs, and slab to all blocks of its connection group
    private static final Map<Block,List<Block>> CONNECTION_GROUPS = new HashMap<>();

    private final RechiseledRegistrationImpl registration;

    public RegistrationFusionModelProvider(RechiseledRegistrationImpl registration, PackOutput output){
        super(registration.getModid(), output);
        this.registration = registration;
    }

    @Override
    protected void generate(){
        if(!this.registration.providersRegistered)
            return;
        CONNECTION_GROUPS.clear();
        this.registration.getBlockBuilders().forEach(
            builder -> {
                if(builder.hasConnectingVariant()){
                    List<Block> blocks = new ArrayList<>(), stairs = new ArrayList<>(), slabs = new ArrayList<>();
                    for(RechiseledBlockBuilderImpl member : builder.getConnectionGroup()){
                        if(!member.hasConnectingVariant())
                            continue;
                        blocks.add(member.getConnectingBlock());
                        if(member.hasStairs() && member.getStairs().hasConnectingVariant())
                            stairs.add(member.getStairs().getConnectingBlock());
                        if(member.hasSlabs() && member.getSlabs().hasConnectingVariant())
                            slabs.add(member.getSlabs().getConnectingBlock());
                    }
                    for(Block block : blocks)
                        CONNECTION_GROUPS.put(block, blocks);
                    for(Block block : stairs)
                        CONNECTION_GROUPS.put(block, stairs);
                    for(Block block : slabs)
                        CONNECTION_GROUPS.put(block, slabs);
                }
            }
        );
        this.registration.getBlockBuilders().forEach(
            builder -> {
                if(builder.hasConnectingVariant()){
                    // Get block, stairs, and slab
                    Block block = builder.getConnectingBlock();
                    boolean hasStairs = builder.hasStairs() && builder.getStairs().hasConnectingVariant();
                    Block stairs = hasStairs ? builder.getStairs().getConnectingBlock() : null;
                    boolean hasSlab = builder.hasSlabs() && builder.getSlabs().hasConnectingVariant();
                    Block slab = builder.hasSlabs() && builder.getSlabs().hasConnectingVariant() ? builder.getSlabs().getConnectingBlock() : null;
                    // Add models
                    BlockModelType modelType = builder.getModelType() == null ? builder.getSpecification().getDefaultModelType() : builder.getModelType();
                    String texture = builder.getTexture();
                    this.addBlockModel(modelType, block, stairs, slab, texture);
                    if(hasStairs)
                        this.addStairsModels(modelType, block, stairs, slab, texture, builder.getSpecification());
                    if(hasSlab)
                        this.addSlabModels(modelType, block, stairs, slab, texture);
                }
            }
        );
    }

    private void addBlockModel(BlockModelType modelType, Block block, Block stairs, Block slab, String texturePath){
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

    private void addStairsModels(BlockModelType modelType, Block block, Block stairs, Block slab, String texturePath, BlockSpecification specification){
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
                .connections("bottom", bottomStairConnectionsBottom(block, stairs, slab))
                .connections("side", bottomStairConnectionsSide(block, stairs, slab))
                .connections("top", bottomStairConnectionsTop(block, stairs, slab))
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
                .connections("bottom", bottomStairConnectionsBottom(block, stairs, slab))
                .connections("side", bottomStairConnectionsSide(block, stairs, slab))
                .connections("top", bottomStairConnectionsTop(block, stairs, slab))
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

    private void addSlabModels(BlockModelType modelType, Block block, Block stairs, Block slab, String texturePath){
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
                .connections("side", blockConnectionsSide(block, stairs, slab))
                .connections("up", blockConnectionsTop(block, stairs, slab))
                .connections("down", blockConnectionsBottom(block, stairs, slab))
                .build()
        ));
        this.addModel(modelIdentifier.withSuffix("_bottom"), ModelInstance.of(
            DefaultModelTypes.CONNECTING,
            ConnectingModelData.builder()
                .parent(Identifier.withDefaultNamespace("block/slab"))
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
                .parent(Identifier.withDefaultNamespace("block/slab_top"))
                .material("bottom", bottom)
                .material("side", side)
                .material("top", top)
                .connections("bottom", topSlabConnectionsBottom(block, stairs, slab))
                .connections("side", topSlabConnectionsSide(block, stairs, slab))
                .connections("top", topSlabConnectionsTop(block, stairs, slab))
                .build()
        ));
    }

    private static List<Block> getConnectionGroup(Block block){
        List<Block> group = CONNECTION_GROUPS.get(block);
        return group == null ? List.of(block) : group;
    }

    private static ConnectionPredicate matchBlocks(Block block){
        List<Block> group = getConnectionGroup(block);
        ConnectionPredicate[] predicates = new ConnectionPredicate[group.size()];
        for(int i = 0; i < predicates.length; i++)
            predicates[i] = DefaultConnectionPredicates.matchBlock(group.get(i));
        return DefaultConnectionPredicates.or(predicates);
    }

    private static ConnectionPredicate isBlock(Block block){
        if(block.getStateDefinition().getProperties().contains(RechiseledPillarBlock.AXIS_PROPERTY))
            //noinspection unchecked,SuspiciousNameCombination
            return DefaultConnectionPredicates.matchState(getConnectionGroup(block), Pair.of(RechiseledPillarBlock.AXIS_PROPERTY, Direction.Axis.Y));
        return matchBlocks(block);
    }

    private static ConnectionPredicate isFullBlock(Block block, Block slab){
        if(slab == null)
            return isBlock(block);
        //noinspection unchecked
        return isBlock(block).or(DefaultConnectionPredicates.matchState(getConnectionGroup(slab), Pair.of(RechiseledSlabBlock.TYPE, SlabType.DOUBLE)));
    }

    private static ConnectionPredicate isStairs(Block stairs){
        return stairs == null ? DefaultConnectionPredicates.or() : matchBlocks(stairs);
    }

    private static ConnectionPredicate isTopStairs(Block stairs){
        //noinspection unchecked,SuspiciousNameCombination
        return stairs == null ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(getConnectionGroup(stairs), Pair.of(RechiseledStairBlock.HALF, Half.TOP));
    }

    private static ConnectionPredicate isBottomStairs(Block stairs){
        //noinspection unchecked,SuspiciousNameCombination
        return stairs == null ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(getConnectionGroup(stairs), Pair.of(RechiseledStairBlock.HALF, Half.BOTTOM));
    }

    private static ConnectionPredicate isSlab(Block slab){
        return slab == null ? DefaultConnectionPredicates.or() : matchBlocks(slab);
    }

    private static ConnectionPredicate isTopSlab(Block slab){
        //noinspection unchecked,SuspiciousNameCombination
        return slab == null ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(getConnectionGroup(slab), Pair.of(RechiseledSlabBlock.TYPE, SlabType.TOP));
    }

    private static ConnectionPredicate isBottomSlab(Block slab){
        //noinspection unchecked,SuspiciousNameCombination
        return slab == null ? DefaultConnectionPredicates.or() : DefaultConnectionPredicates.matchState(getConnectionGroup(slab), Pair.of(RechiseledSlabBlock.TYPE, SlabType.BOTTOM));
    }

    private static ConnectionPredicate blockConnectionsSide(Block block, Block stairs, Block slab){
        return DefaultConnectionPredicates.or(
            isFullBlock(block, slab),
            isStairs(stairs),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isBottomSlab(slab)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isTopSlab(slab))
        );
    }

    private static ConnectionPredicate blockConnectionsTop(Block block, Block stairs, Block slab){
        return DefaultConnectionPredicates.or(
            isFullBlock(block, slab),
            isStairs(stairs),
            isTopSlab(slab)
        );
    }

    private static ConnectionPredicate blockConnectionsBottom(Block block, Block stairs, Block slab){
        return DefaultConnectionPredicates.or(
            isFullBlock(block, slab),
            isStairs(stairs),
            isBottomSlab(slab)
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsSide(Block block, Block stairs, Block slab){
        return DefaultConnectionPredicates.or(
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.RIGHT)
                .and(isBottomSlab(slab).or(isBottomStairs(stairs))),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isFullBlock(block, slab).or(isTopSlab(slab), isStairs(stairs)))
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsTop(Block block, Block stairs, Block slab){
        return DefaultConnectionPredicates.or(
            isBottomSlab(slab),
            isBottomStairs(stairs)
        );
    }

    private static ConnectionPredicate bottomSlabConnectionsBottom(Block block, Block stairs, Block slab){
        return blockConnectionsBottom(block, stairs, slab);
    }

    private static ConnectionPredicate topSlabConnectionsSide(Block block, Block stairs, Block slab){
        return DefaultConnectionPredicates.or(
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.RIGHT)
                .and(isTopSlab(slab).or(isTopStairs(stairs))),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isFullBlock(block, slab).or(isBottomSlab(slab), isStairs(stairs)))
        );
    }

    private static ConnectionPredicate topSlabConnectionsTop(Block block, Block stairs, Block slab){
        return blockConnectionsTop(block, stairs, slab);
    }

    private static ConnectionPredicate topSlabConnectionsBottom(Block block, Block stairs, Block slab){
        return DefaultConnectionPredicates.or(
            isTopSlab(slab),
            isTopStairs(stairs)
        );
    }

    private static ConnectionPredicate bottomStairConnectionsSide(Block block, Block stairs, Block slab){
        return DefaultConnectionPredicates.or(
            isFullBlock(block, slab),
            isStairs(stairs),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP, ConnectionDirection.TOP_RIGHT, ConnectionDirection.RIGHT)
                .and(isBottomSlab(slab)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM_RIGHT)
                .and(isTopSlab(slab))
        );
    }

    private static ConnectionPredicate bottomStairConnectionsTop(Block block, Block stairs, Block slab){
        return DefaultConnectionPredicates.or(
            isBlock(block),
            isStairs(stairs),
            isSlab(slab)
        );
    }

    private static ConnectionPredicate bottomStairConnectionsBottom(Block block, Block stairs, Block slab){
        return blockConnectionsBottom(block, stairs, slab);
    }

    private static ConnectionPredicate topStairConnectionsSide(Block block, Block stairs, Block slab){
        return DefaultConnectionPredicates.or(
            isFullBlock(block, slab),
            isStairs(stairs),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.TOP, ConnectionDirection.TOP_LEFT, ConnectionDirection.TOP_RIGHT)
                .and(isBottomSlab(slab)),
            DefaultConnectionPredicates.isDirection(ConnectionDirection.LEFT, ConnectionDirection.BOTTOM_LEFT, ConnectionDirection.BOTTOM, ConnectionDirection.BOTTOM_RIGHT, ConnectionDirection.RIGHT)
                .and(isTopSlab(slab))
        );
    }

    private static ConnectionPredicate topStairConnectionsTop(Block block, Block stairs, Block slab){
        return blockConnectionsTop(block, stairs, slab);
    }

    private static ConnectionPredicate topStairConnectionsBottom(Block block, Block stairs, Block slab){
        return bottomStairConnectionsTop(block, stairs, slab);
    }

    @Override
    public String getName(){
        return "Registration Fusion Model Generator: " + this.registration.getModid();
    }
}
