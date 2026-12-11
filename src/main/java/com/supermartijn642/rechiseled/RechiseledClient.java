package com.supermartijn642.rechiseled;

import com.supermartijn642.core.ClientUtils;
import com.supermartijn642.core.TextComponents;
import com.supermartijn642.core.gui.WidgetContainerScreen;
import com.supermartijn642.core.registry.ClientRegistrationHandler;
import com.supermartijn642.core.render.CustomRendererBakedModelWrapper;
import com.supermartijn642.rechiseled.packet.PacketOpenChisel;
import com.supermartijn642.rechiseled.screen.BaseChiselingContainer;
import com.supermartijn642.rechiseled.screen.BaseChiselingContainerScreen;
import com.supermartijn642.rechiseled.screen.ChiselContainer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;

/**
 * Created 21/12/2021 by SuperMartijn642
 */
public class RechiseledClient {

    public static KeyBinding OPEN_CHISEL_KEY;

    public static void register(){
        ChiselItemHighlighter.registerListeners();

        ClientRegistrationHandler handler = ClientRegistrationHandler.get(Rechiseled.MODID);
        handler.registerContainerScreen(() -> Rechiseled.chisel_container, container -> {
            BaseChiselingContainerScreen<BaseChiselingContainer> widget = new BaseChiselingContainerScreen<>(TextComponents.item(Rechiseled.chisel).get());
            WidgetContainerScreen<?,ChiselContainer> screen = WidgetContainerScreen.of(widget, container, false);
            widget.setScreen(screen);
            return screen;
        });
        handler.registerItemModelOverwrite(() -> Rechiseled.chisel, CustomRendererBakedModelWrapper::wrap);
        handler.registerCustomItemRenderer(() -> Rechiseled.chisel, ChiselItemRenderer::new);

        // Key to open the chisel
        FMLJavaModLoadingContext.get().getModEventBus().addListener((Consumer<FMLClientSetupEvent>)e -> {
            OPEN_CHISEL_KEY = new KeyBinding("rechiseled.keys.open_chisel", GLFW.GLFW_KEY_N, "rechiseled.keys.category");
            ClientRegistry.registerKeyBinding(OPEN_CHISEL_KEY);
        });
        MinecraftForge.EVENT_BUS.addListener((Consumer<TickEvent.ClientTickEvent>)e -> {
            if(e.phase != TickEvent.Phase.END || OPEN_CHISEL_KEY == null)
                return;
            while(OPEN_CHISEL_KEY.consumeClick()){
                if(ClientUtils.getPlayer() != null && ClientUtils.getMinecraft().screen == null)
                    Rechiseled.CHANNEL.sendToServer(new PacketOpenChisel());
            }
        });
    }
}
