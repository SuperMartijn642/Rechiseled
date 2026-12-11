package com.supermartijn642.rechiseled;

import com.mojang.blaze3d.platform.InputConstants;
import com.supermartijn642.core.ClientUtils;
import com.supermartijn642.core.TextComponents;
import com.supermartijn642.core.gui.WidgetContainerScreen;
import com.supermartijn642.core.registry.ClientRegistrationHandler;
import com.supermartijn642.rechiseled.packet.PacketOpenChisel;
import com.supermartijn642.rechiseled.screen.BaseChiselingContainerScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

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
        handler.registerItemModelType("chisel_stack_renderer", ChiselItemRenderer.CODEC);

        // Key to open the chisel
        KeyMapping.Category category = KeyMapping.Category.register(Rechiseled.identifier("keys"));
        OPEN_CHISEL_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping("rechiseled.keys.open_chisel", InputConstants.KEY_N, category));
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            while(OPEN_CHISEL_KEY.consumeClick()){
                if(ClientUtils.getPlayer() != null && minecraft.gui.screen() == null)
                    Rechiseled.CHANNEL.sendToServer(new PacketOpenChisel());
            }
        });
    }
}
