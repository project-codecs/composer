package com.codex.composer.internal.networking.handler;

import com.codex.composer.api.v1.networking.context.ServerContext;
import com.codex.composer.api.v1.networking.struct.PacketHandler;
import net.fabricmc.fabric.api.event.Event;
import com.codex.composer.api.v1.events.ServerScrollEvents;
import com.codex.composer.api.v1.events.ServerScrollEvents.ServerScrollAction;
import net.minecraft.util.Identifier;

import java.util.List;

 public class ScrollActionHandler implements PacketHandler.Handler2<ServerContext, Identifier, Double> {
    private static final List<Event<ServerScrollAction>> priorities = List.of(ServerScrollEvents.HIGH_PRIORITY, ServerScrollEvents.MEDIUM_PRIORITY, ServerScrollEvents.LOW_PRIORITY);

    public void handle(Identifier channel, Double amount, ServerContext context) {
        for (Event<ServerScrollAction> event : priorities)
            if (event.invoker().onScroll(channel, context.player(), context.responder(), amount)) return;
    }
}
