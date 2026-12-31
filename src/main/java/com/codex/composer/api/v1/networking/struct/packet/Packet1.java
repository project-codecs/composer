package com.codex.composer.api.v1.networking.struct.packet;

import com.codex.composer.api.v1.networking.*;
import static com.codex.composer.api.v1.networking.struct.PacketHandler.Handler1;

import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import net.minecraft.util.Identifier;

import java.util.List;

public final class Packet1<C, A1> extends ComposedPacket<C> {
    private final Handler1<C, A1> handler;

    public Packet1(Identifier id, Side side, List<Param<?>> params, Handler1<C, A1> handler, int splitLimit) {
        super(id, side, params, splitLimit);
        this.handler = handler;
    }

    public ComposedPayload of(A1 a1) {
        return payload(new Object[]{a1});
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void invoke(Object[] v, C context) {
        if (handler != null) handler.handle((A1) v[0], context);
    }
}
