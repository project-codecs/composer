package com.codex.composer.api.v1.networking.struct.packet.builder;

import static com.codex.composer.api.v1.networking.struct.PacketHandler.Handler0;

import com.codex.composer.api.v1.networking.struct.PacketEndec;
import com.codex.composer.api.v1.networking.struct.PacketHandler;
import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import com.codex.composer.api.v1.networking.struct.packet.Packet0;
import com.codex.composer.api.v1.registry.lazy.DeferredPacketRegistry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class PacketBuilder0<C> {
    private final Identifier id;
    private final Side side;
    private final DeferredPacketRegistry registry;
    private final List<Param<?>> params;
    private Supplier<Handler0<C>> handler;
    private int splitLimit = -1;

    public PacketBuilder0(Identifier id, Side side, DeferredPacketRegistry registry, List<Param<?>> params) {
        this.id = id;
        this.side = side;
        this.registry = registry;
        this.params = params;
    }

    public <A1> PacketBuilder1<C, A1> parameter(String name, PacketEndec<A1> endec) {
        return parameter(name, endec, null);
    }

    public <A1> PacketBuilder1<C, A1> parameter(String name, PacketEndec<A1> endec, A1 def) {
        List<Param<?>> next = new ArrayList<>(params);
        next.add(new Param<>(name, endec, def));
        return new PacketBuilder1<>(id, side, registry, next);
    }

    public PacketBuilder0<C> handler(Supplier<Handler0<C>> handler) {
        this.handler = handler;
        return this;
    }

    //? if >=1.21.11 {
    /*public PacketBuilder0<C> split(int at) {
        this.splitLimit = at;
        return this;
    }

    public PacketBuilder0<C> split() {
        this.splitLimit = side.serverbound() ? 32_000 : 1_000_000;
        return this;
    }
    *///? }

    public Packet0<C> build() {
        Objects.requireNonNull(handler);
        Packet0<C> packet = new Packet0<>(id, side, params, PacketHandler.shouldMakeHandler(side) ? handler.get() : null, splitLimit);
        registry.track(packet);
        return packet;
    }
}
