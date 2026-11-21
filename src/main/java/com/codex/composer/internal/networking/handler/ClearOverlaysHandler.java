package com.codex.composer.internal.networking.handler;

import com.codex.composer.api.v1.networking.context.ClientContext;
import com.codex.composer.api.v1.networking.struct.PacketHandler;
import com.codex.composer.api.v1.overlay.OverlayManager;

public class ClearOverlaysHandler implements PacketHandler.Handler2<ClientContext, Boolean, Boolean> {
    public void handle(Boolean visible, Boolean queue, ClientContext context) {
        if (queue) OverlayManager.getInstance().clearQueue();
        if (visible) OverlayManager.getInstance().clearVisible();
    }
}
