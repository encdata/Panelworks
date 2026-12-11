package com.encdata.panelworks.client.gui.ore;

import com.encdata.panelworks.Panelworks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@EventBusSubscriber(modid = Panelworks.MOD_ID, value = Dist.CLIENT)
public final class OreHudRegistration {
    private OreHudRegistration() {}

    @SubscribeEvent
    public static void registerLayers(RegisterGuiLayersEvent event) {
        OreHudManager.registerPending(event);
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        OreHudManager.registerInteractionKey(event);
        OreShopExample.registerKey(event);
    }
}
