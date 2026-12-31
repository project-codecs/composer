package com.codex.composer.api.v1.networking.struct.packet.builder;

import static com.codex.composer.api.v1.networking.struct.PacketHandler.Handler3;

import com.codex.composer.api.v1.networking.struct.PacketEndec;
import com.codex.composer.api.v1.networking.struct.PacketHandler;
import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import com.codex.composer.api.v1.networking.struct.packet.Packet3;
import com.codex.composer.api.v1.registry.lazy.DeferredPacketRegistry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class PacketBuilder3<C, A1, A2, A3> {
    private final Identifier id;
    private final Side side;
    private final DeferredPacketRegistry registry;
    private final List<Param<?>> params;
    private Supplier<Handler3<C, A1, A2, A3>> handler;
    private int splitLimit = -1;

    PacketBuilder3(Identifier id, Side side, DeferredPacketRegistry registry, List<Param<?>> params) {
        this.id = id;
        this.side = side;
        this.registry = registry;
        this.params = params;
    }

    public <A4> PacketBuilder4<C, A1, A2, A3, A4> parameter(String name, PacketEndec<A4> endec) {
        return parameter(name, endec, null);
    }

    public <A4> PacketBuilder4<C, A1, A2, A3, A4> parameter(String name, PacketEndec<A4> endec, A4 def) {
        List<Param<?>> next = new ArrayList<>(params);
        next.add(new Param<>(name, endec, def));
        return new PacketBuilder4<>(id, side, registry, next);
    }

    public PacketBuilder3<C, A1, A2, A3> handler(Supplier<Handler3<C, A1, A2, A3>> handler) {
        this.handler = handler;
        return this;
    }

    //? if >=1.21.11 {
    /*public PacketBuilder3<C, A1, A2, A3> split(int at) {
        this.splitLimit = at;
        return this;
    }

    public PacketBuilder3<C, A1, A2, A3> split() {
        this.splitLimit = side.serverbound() ? 32_000 : 1_000_000;
        return this;
    }
    *///? }

    public Packet3<C, A1, A2, A3> build() {
        Objects.requireNonNull(handler);
        Packet3<C, A1, A2, A3> packet = new Packet3<>(id, side, params, PacketHandler.shouldMakeHandler(side) ? handler.get() : null, splitLimit);
        registry.track(packet);
        return packet;
    }
}
