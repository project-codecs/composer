package com.codex.composer.internal.networking.handler;

import com.codex.composer.api.v1.networking.context.ClientContext;
import com.codex.composer.api.v1.networking.struct.PacketHandler;
import com.codex.composer.api.v1.overlay.impl.Overlay;
import com.codex.composer.api.v1.overlay.OverlayManager;

 public class ShowOverlayHandler implements PacketHandler.Handler1<ClientContext, Overlay> {
     public void handle(Overlay overlay, ClientContext context) {
        OverlayManager.getInstance().queue(overlay);
     }
 }
