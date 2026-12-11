package com.supermartijn642.rechiseled;

import com.mojang.blaze3d.platform.InputConstants;
import com.supermartijn642.core.ClientUtils;
import com.supermartijn642.core.TextComponents;
import com.supermartijn642.core.gui.WidgetContainerScreen;
import com.supermartijn642.core.registry.ClientRegistrationHandler;
import com.supermartijn642.rechiseled.packet.PacketOpenChisel;
import com.supermartijn642.rechiseled.screen.BaseChiselingContainerScreen;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Created 21/12/2021 by SuperMartijn642
 */
public class RechiseledClient {

    public static KeyMapping OPEN_CHISEL_KEY;

    public static void register(FMLJavaModLoadingContext context){
        ChiselItemHighlighter.registerListeners();

        ClientRegistrationHandler handler = ClientRegistrationHandler.get(Rechiseled.MODID);
        handler.registerContainerScreen(() -> Rechiseled.chisel_container, container -> WidgetContainerScreen.of(new BaseChiselingContainerScreen<>(TextComponents.item(Rechiseled.chisel).get()), container, false));
        handler.registerItemModelType("chisel_stack_renderer", ChiselItemRenderer.CODEC);

        // Key to open the chisel
        RegisterKeyMappingsEvent.getBus(context.getModBusGroup()).addListener(e -> e.register(OPEN_CHISEL_KEY = new KeyMapping("rechiseled.keys.open_chisel", InputConstants.KEY_N, "key.category.rechiseled.keys")));
        TickEvent.ClientTickEvent.Post.BUS.addListener(e -> {
            while(OPEN_CHISEL_KEY.consumeClick()){
                if(ClientUtils.getPlayer() != null && ClientUtils.getMinecraft().screen == null)
                    Rechiseled.CHANNEL.sendToServer(new PacketOpenChisel());
            }
        });
    }
}
