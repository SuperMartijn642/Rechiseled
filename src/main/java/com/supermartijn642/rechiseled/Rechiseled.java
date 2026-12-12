package com.supermartijn642.rechiseled;

import com.supermartijn642.core.gui.BaseContainerType;
import com.supermartijn642.core.item.CreativeItemGroup;
import com.supermartijn642.core.network.PacketChannel;
import com.supermartijn642.core.network.PacketDirection;
import com.supermartijn642.core.registry.GeneratorRegistrationHandler;
import com.supermartijn642.core.registry.RegistrationHandler;
import com.supermartijn642.core.registry.RegistryEntryAcceptor;
import com.supermartijn642.rechiseled.api.blocks.RechiseledBlockType;
import com.supermartijn642.rechiseled.api.registration.RechiseledRegistration;
import com.supermartijn642.rechiseled.chiseling.ChiselingRecipeDatapackPlugin;
import com.supermartijn642.rechiseled.chiseling.PacketUpdateChiselingRecipes;
import com.supermartijn642.rechiseled.data.*;
import com.supermartijn642.rechiseled.packet.PacketChiselAll;
import com.supermartijn642.rechiseled.packet.PacketChiselBlocks;
import com.supermartijn642.rechiseled.packet.PacketOpenChisel;
import com.supermartijn642.rechiseled.packet.PacketSelectEntry;
import com.supermartijn642.rechiseled.screen.ChiselContainer;
import com.supermartijn642.rechiseled.screen.ChiselLocation;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Created 7/7/2020 by SuperMartijn642
 */
public class Rechiseled implements ModInitializer {

    public static final String MODID = "rechiseled";

    public static ResourceLocation identifier(String path){
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public static final RechiseledRegistration REGISTRATION = RechiseledRegistration.get(MODID);
    public static final PacketChannel CHANNEL = PacketChannel.create(MODID);
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    @RegistryEntryAcceptor(namespace = MODID, identifier = "chisel", registry = RegistryEntryAcceptor.Registry.ITEMS)
    public static ChiselItem chisel;

    @RegistryEntryAcceptor(namespace = MODID, identifier = "chisel_container", registry = RegistryEntryAcceptor.Registry.MENU_TYPES)
    public static BaseContainerType<ChiselContainer> chisel_container;

    public static final CreativeItemGroup GROUP = CreativeItemGroup.create(MODID, () -> chisel)
        .filler(stackConsumer -> {
            List<Item> items = new LinkedList<>();
            items.add(chisel);
            for(RechiseledBlockType type : REGISTRATION.getAllBlockTypes()){
                if(type.hasRegularVariant()) items.add(type.getRegularItem());
                if(type.hasConnectingVariant()) items.add(type.getConnectingItem());
                if(type.hasRegularStairs()) items.add(type.getRegularStairsItem());
                if(type.hasConnectingStairs()) items.add(type.getConnectingStairsItem());
                if(type.hasRegularSlab()) items.add(type.getRegularSlabItem());
                if(type.hasConnectingSlab()) items.add(type.getConnectingSlabItem());
            }
            items.stream().map(ItemStack::new).forEach(stackConsumer);
        });

    @Override
    public void onInitialize(){
        CHANNEL.registerMessage(PacketSelectEntry.class, PacketSelectEntry::new, PacketDirection.CLIENT_TO_SERVER, true);
        CHANNEL.registerMessage(PacketChiselAll.class, PacketChiselAll::new, PacketDirection.CLIENT_TO_SERVER, true);
        CHANNEL.registerMessage(PacketUpdateChiselingRecipes.class, PacketUpdateChiselingRecipes::new, PacketDirection.SERVER_TO_CLIENT, false);
        CHANNEL.registerMessage(PacketChiselBlocks.class, PacketChiselBlocks::new, PacketDirection.CLIENT_TO_SERVER, true);
        CHANNEL.registerMessage(PacketOpenChisel.class, PacketOpenChisel::new, PacketDirection.CLIENT_TO_SERVER, true);

        ResourceLoader.get(PackType.SERVER_DATA).registerReloader(Rechiseled.identifier("chiseling_recipe_loader"), ChiselingRecipeDatapackPlugin.INSTANCE);

        register();
        registerGenerators();
        RechiseledBlocks.init();
        RechiseledChiselingRecipes.init();
    }

    public static void register(){
        RegistrationHandler handler = RegistrationHandler.get(MODID);
        // Chisel item
        handler.registerItem("chisel", ChiselItem::new);
        // Container type
        handler.registerMenuType("chisel_container", BaseContainerType.create((container, buffer) -> container.location.write(buffer), ((player, buffer) -> new ChiselContainer(player, ChiselLocation.read(buffer)))));
        // Chisel item held stack data component
        handler.registerDataComponentType("chisel_held_stack", ChiselItem.HELD_STACK);
        // Copper blocks weathering and waxing
        handler.registerBlockCallback(helper -> {
            for(RechiseledBlockType[] types : RechiseledBlocks.COPPER_BLOCK_TYPES){
                for(int stage = 0; stage < 4; stage++){
                    if(stage < 3)
                        registerCopperBlockPairs(types[stage], types[stage + 1], OxidizableBlocksRegistry::registerOxidizableBlockPair);
                    registerCopperBlockPairs(types[stage], types[stage + 4], OxidizableBlocksRegistry::registerWaxableBlockPair);
                }
            }
        });
    }

    private static void registerCopperBlockPairs(RechiseledBlockType from, RechiseledBlockType to, BiConsumer<Block,Block> registerer){
        if(from.hasRegularVariant())
            registerer.accept(from.getRegularBlock(), to.getRegularBlock());
        if(from.hasConnectingVariant())
            registerer.accept(from.getConnectingBlock(), to.getConnectingBlock());
        if(from.hasRegularStairs())
            registerer.accept(from.getRegularStairs(), to.getRegularStairs());
        if(from.hasConnectingStairs())
            registerer.accept(from.getConnectingStairs(), to.getConnectingStairs());
        if(from.hasRegularSlab())
            registerer.accept(from.getRegularSlab(), to.getRegularSlab());
        if(from.hasConnectingSlab())
            registerer.accept(from.getConnectingSlab(), to.getConnectingSlab());
    }

    private static void registerGenerators(){
        GeneratorRegistrationHandler handler = GeneratorRegistrationHandler.get(MODID);
        handler.addProvider(RechiseledTextureProvider::new);
        handler.addProvider(RechiseledCopperTextureProvider::new);
        handler.addGenerator(RechiseledAtlasSourceGenerator::new);
        //noinspection Convert2MethodRef
        handler.addGenerator(cache -> new RechiseledItemInfoGenerator(cache));
        handler.addGenerator(RechiseledItemModelGenerator::new);
        handler.addGenerator(RechiseledLanguageGenerator::new);
        handler.addGenerator(RechiseledRecipeGenerator::new);
        handler.addGenerator(RechiseledBlockModelGenerator::new);
        REGISTRATION.registerDataProviders();
    }
}
