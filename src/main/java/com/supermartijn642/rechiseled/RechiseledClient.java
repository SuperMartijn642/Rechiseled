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
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;

/**
 * Created 21/12/2021 by SuperMartijn642
 */
@Mod.EventBusSubscriber(Side.CLIENT)
public class RechiseledClient {

    public static KeyBinding OPEN_CHISEL_KEY;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e){
        if(e.phase != TickEvent.Phase.END || OPEN_CHISEL_KEY == null)
            return;
        while(OPEN_CHISEL_KEY.isPressed()){
            if(ClientUtils.getPlayer() != null && ClientUtils.getMinecraft().currentScreen == null)
                Rechiseled.CHANNEL.sendToServer(new PacketOpenChisel());
        }
    }

    public static void register(){
        ClientRegistrationHandler handler = ClientRegistrationHandler.get(Rechiseled.MODID);
        handler.registerContainerScreen(() -> Rechiseled.chisel_container, container -> {
            BaseChiselingContainerScreen<BaseChiselingContainer> widget = new BaseChiselingContainerScreen<>(TextComponents.item(Rechiseled.chisel).get());
            WidgetContainerScreen<?,ChiselContainer> screen = WidgetContainerScreen.of(widget, container, false);
            widget.setScreen(screen);
            return screen;
        });
        handler.registerItemModelOverwrite(() -> Rechiseled.chisel, CustomRendererBakedModelWrapper::wrap);
        handler.registerCustomItemRenderer(() -> Rechiseled.chisel, ChiselItemRenderer.INSTANCE);

        // Key to open the chisel
        ClientRegistry.registerKeyBinding(OPEN_CHISEL_KEY = new KeyBinding("rechiseled.keys.open_chisel", Keyboard.KEY_N, "rechiseled.keys.category"));
    }
}
