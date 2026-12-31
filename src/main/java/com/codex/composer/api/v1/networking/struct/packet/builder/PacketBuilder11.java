package com.codex.composer.api.v1.networking.struct.packet.builder;

import static com.codex.composer.api.v1.networking.struct.PacketHandler.Handler11;

import com.codex.composer.api.v1.networking.struct.PacketEndec;
import com.codex.composer.api.v1.networking.struct.PacketHandler;
import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import com.codex.composer.api.v1.networking.struct.packet.Packet11;
import com.codex.composer.api.v1.registry.lazy.DeferredPacketRegistry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class PacketBuilder11<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11> {
    private final Identifier id;
    private final Side side;
    private final DeferredPacketRegistry registry;
    private final List<Param<?>> params;
    private Supplier<Handler11<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11>> handler;
    private int splitLimit = -1;

    PacketBuilder11(Identifier id, Side side, DeferredPacketRegistry registry, List<Param<?>> params) {
        this.id = id;
        this.side = side;
        this.registry = registry;
        this.params = params;
    }

    public <A12> PacketBuilder12<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12> parameter(String name, PacketEndec<A12> endec) {
        return parameter(name, endec, null);
    }

    public <A12> PacketBuilder12<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12> parameter(String name, PacketEndec<A12> endec, A12 def) {
        List<Param<?>> next = new ArrayList<>(params);
        next.add(new Param<>(name, endec, def));
        return new PacketBuilder12<>(id, side, registry, next);
    }

    public PacketBuilder11<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11> handler(Supplier<Handler11<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11>> handler) {
        this.handler = handler;
        return this;
    }

    //? if >=1.21.11 {
    /*public PacketBuilder11<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11> split(int at) {
        this.splitLimit = at;
        return this;
    }

    public PacketBuilder11<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11> split() {
        this.splitLimit = side.serverbound() ? 32_000 : 1_000_000;
        return this;
    }
    *///? }

    public Packet11<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11> build() {
        Objects.requireNonNull(handler);
        Packet11<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11> packet = new Packet11<>(id, side, params, PacketHandler.shouldMakeHandler(side) ? handler.get() : null, splitLimit);
        registry.track(packet);
        return packet;
    }
}
