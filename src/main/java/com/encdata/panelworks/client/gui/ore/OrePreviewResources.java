package com.encdata.panelworks.client.gui.ore;

import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import com.encdata.panelworks.Panelworks;

@EventBusSubscriber(modid = Panelworks.MOD_ID, value = Dist.CLIENT)
public final class OrePreviewResources {
    private static final AtomicLong GENERATION = new AtomicLong();

    private OrePreviewResources() {}

    static long generation() { return GENERATION.get(); }

    @SubscribeEvent
    public static void registerReloadListener(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resources -> GENERATION.incrementAndGet());
    }
}
