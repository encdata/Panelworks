package com.encdata.panelworks.client.gui.ore;

import com.encdata.panelworks.Panelworks;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = Panelworks.MOD_ID, value = net.neoforged.api.distmarker.Dist.CLIENT)
public final class OreHudEvents {
    private OreHudEvents() {}

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        OreHudManager.tick();
        OreShopExample.tick();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void opening(ScreenEvent.Opening event) {
        if (event.getNewScreen() != null) OreHudManager.screenOpening();
    }
}
