package com.encdata.panelworks.client.gui.ore;

import com.encdata.panelworks.client.gui.ore.input.OreEntityRenderDispatcherAccessor;
import org.joml.Quaternionf;

final class OreEntityPreviewRenderScope implements AutoCloseable {
    private final OreEntityRenderDispatcherAccessor dispatcher;
    private final Quaternionf camera;
    private final boolean shadows;
    private final boolean hitboxes;

    OreEntityPreviewRenderScope(OreEntityRenderDispatcherAccessor dispatcher, Quaternionf camera) {
        this.dispatcher = dispatcher;
        this.camera = new Quaternionf(dispatcher.panelworks$getCameraOrientation());
        shadows = dispatcher.panelworks$getRenderShadow();
        hitboxes = dispatcher.panelworks$getRenderHitBoxes();
        dispatcher.panelworks$setCameraOrientation(new Quaternionf(camera));
        dispatcher.panelworks$setRenderShadow(false);
        dispatcher.panelworks$setRenderHitBoxes(false);
    }

    @Override
    public void close() {
        dispatcher.panelworks$setCameraOrientation(camera);
        dispatcher.panelworks$setRenderShadow(shadows);
        dispatcher.panelworks$setRenderHitBoxes(hitboxes);
    }
}
