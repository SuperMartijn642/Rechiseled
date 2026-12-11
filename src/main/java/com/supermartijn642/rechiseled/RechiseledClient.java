package com.supermartijn642.rechiseled;

import com.mojang.blaze3d.platform.InputConstants;
import com.supermartijn642.core.ClientUtils;
import com.supermartijn642.core.TextComponents;
import com.supermartijn642.core.gui.WidgetContainerScreen;
import com.supermartijn642.core.registry.ClientRegistrationHandler;
import com.supermartijn642.core.render.CustomRendererBakedModelWrapper;
import com.supermartijn642.rechiseled.packet.PacketOpenChisel;
import com.supermartijn642.rechiseled.screen.BaseChiselingContainerScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/**
 * Created 21/12/2021 by SuperMartijn642
 */
public class RechiseledClient implements ClientModInitializer {

    public static KeyMapping OPEN_CHISEL_KEY;

    @Override
    public void onInitializeClient(){
        ChiselItemHighlighter.registerListeners();

        ClientRegistrationHandler handler = ClientRegistrationHandler.get(Rechiseled.MODID);
        handler.registerContainerScreen(() -> Rechiseled.chisel_container, container -> WidgetContainerScreen.of(new BaseChiselingContainerScreen<>(TextComponents.item(Rechiseled.chisel).get()), container, false));
        handler.registerItemModelOverwrite(() -> Rechiseled.chisel, CustomRendererBakedModelWrapper::wrap);
        handler.registerCustomItemRenderer(() -> Rechiseled.chisel, ChiselItemRenderer::new);

        // Key to open the chisel
        OPEN_CHISEL_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping("rechiseled.keys.open_chisel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, "rechiseled.keys.category"));
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            while(OPEN_CHISEL_KEY.consumeClick()){
                if(ClientUtils.getPlayer() != null && minecraft.screen == null)
                    Rechiseled.CHANNEL.sendToServer(new PacketOpenChisel());
            }
        });
    }
}
