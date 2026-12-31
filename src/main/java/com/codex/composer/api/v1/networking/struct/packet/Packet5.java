package com.codex.composer.api.v1.networking.struct.packet;

import com.codex.composer.api.v1.networking.*;
import static com.codex.composer.api.v1.networking.struct.PacketHandler.Handler5;

import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import net.minecraft.util.Identifier;

import java.util.List;

public final class Packet5<C, A1, A2, A3, A4, A5> extends ComposedPacket<C> {
    private final Handler5<C, A1, A2, A3, A4, A5> handler;

    public Packet5(Identifier id, Side side, List<Param<?>> params, Handler5<C, A1, A2, A3, A4, A5> handler, int splitLimit) {
        super(id, side, params, splitLimit);
        this.handler = handler;
    }

    public ComposedPayload of(A1 a1, A2 a2, A3 a3, A4 a4, A5 a5) {
        return payload(new Object[]{a1, a2, a3, a4, a5});
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void invoke(Object[] v, C context) {
        if (handler != null) handler.handle((A1) v[0], (A2) v[1], (A3) v[2], (A4) v[3], (A5) v[4], context);
    }
}
