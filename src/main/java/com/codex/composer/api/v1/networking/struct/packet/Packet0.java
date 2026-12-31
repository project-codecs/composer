package com.codex.composer.api.v1.networking.struct.packet;

import com.codex.composer.api.v1.networking.*;
import static com.codex.composer.api.v1.networking.struct.PacketHandler.Handler0;

import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import net.minecraft.util.Identifier;

import java.util.List;

public final class Packet0<C> extends ComposedPacket<C> {
    private final Handler0<C> handler;

    public Packet0(Identifier id, Side side, List<Param<?>> params, Handler0<C> handler, int splitLimit) {
        super(id, side, params, splitLimit);
        this.handler = handler;
    }

    public ComposedPayload of() {
        return payload(new Object[]{});
    }

    @Override
    protected void invoke(Object[] v, C context) {
        if (handler != null) handler.handle(context);
    }
}
