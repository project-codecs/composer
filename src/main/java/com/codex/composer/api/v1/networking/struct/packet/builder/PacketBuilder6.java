package com.codex.composer.api.v1.networking.struct.packet.builder;

import static com.codex.composer.api.v1.networking.struct.PacketHandler.Handler6;

import com.codex.composer.api.v1.networking.struct.PacketEndec;
import com.codex.composer.api.v1.networking.struct.PacketHandler;
import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import com.codex.composer.api.v1.networking.struct.packet.Packet6;
import com.codex.composer.api.v1.registry.lazy.DeferredPacketRegistry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class PacketBuilder6<C, A1, A2, A3, A4, A5, A6> {
    private final Identifier id;
    private final Side side;
    private final DeferredPacketRegistry registry;
    private final List<Param<?>> params;
    private Supplier<Handler6<C, A1, A2, A3, A4, A5, A6>> handler;
    private int splitLimit = -1;

    PacketBuilder6(Identifier id, Side side, DeferredPacketRegistry registry, List<Param<?>> params) {
        this.id = id;
        this.side = side;
        this.registry = registry;
        this.params = params;
    }

    public <A7> PacketBuilder7<C, A1, A2, A3, A4, A5, A6, A7> parameter(String name, PacketEndec<A7> endec) {
        return parameter(name, endec, null);
    }

    public <A7> PacketBuilder7<C, A1, A2, A3, A4, A5, A6, A7> parameter(String name, PacketEndec<A7> endec, A7 def) {
        List<Param<?>> next = new ArrayList<>(params);
        next.add(new Param<>(name, endec, def));
        return new PacketBuilder7<>(id, side, registry, next);
    }

    public PacketBuilder6<C, A1, A2, A3, A4, A5, A6> handler(Supplier<Handler6<C, A1, A2, A3, A4, A5, A6>> handler) {
        this.handler = handler;
        return this;
    }

    //? if >=1.21.11 {
    /*public PacketBuilder6<C, A1, A2, A3, A4, A5, A6> split(int at) {
        this.splitLimit = at;
        return this;
    }

    public PacketBuilder6<C, A1, A2, A3, A4, A5, A6> split() {
        this.splitLimit = side.serverbound() ? 32_000 : 1_000_000;
        return this;
    }
    *///? }

    public Packet6<C, A1, A2, A3, A4, A5, A6> build() {
        Objects.requireNonNull(handler);
        Packet6<C, A1, A2, A3, A4, A5, A6> packet = new Packet6<>(id, side, params, PacketHandler.shouldMakeHandler(side) ? handler.get() : null, splitLimit);
        registry.track(packet);
        return packet;
    }
}
