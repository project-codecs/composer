package com.codex.composer.api.v1.networking.struct.packet;

import com.codex.composer.api.v1.networking.*;
import static com.codex.composer.api.v1.networking.struct.PacketHandler.Handler12;

import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import net.minecraft.util.Identifier;

import java.util.List;

public final class Packet12<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12> extends ComposedPacket<C> {
    private final Handler12<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12> handler;

    public Packet12(Identifier id, Side side, List<Param<?>> params, Handler12<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12> handler, int splitLimit) {
        super(id, side, params, splitLimit);
        this.handler = handler;
    }

    public ComposedPayload of(A1 a1, A2 a2, A3 a3, A4 a4, A5 a5, A6 a6, A7 a7, A8 a8, A9 a9, A10 a10, A11 a11, A12 a12) {
        return payload(new Object[]{a1, a2, a3, a4, a5, a6, a7, a8, a9, a10, a11, a12});
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void invoke(Object[] v, C context) {
        if (handler != null) handler.handle((A1) v[0], (A2) v[1], (A3) v[2], (A4) v[3], (A5) v[4], (A6) v[5], (A7) v[6], (A8) v[7], (A9) v[8], (A10) v[9], (A11) v[10], (A12) v[11], context);
    }
}
