package com.codex.composer.api.v1.networking.struct.packet.builder;

import static com.codex.composer.api.v1.networking.struct.PacketHandler.Handler7;

import com.codex.composer.api.v1.networking.struct.PacketEndec;
import com.codex.composer.api.v1.networking.struct.PacketHandler;
import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import com.codex.composer.api.v1.networking.struct.packet.Packet7;
import com.codex.composer.api.v1.registry.lazy.DeferredPacketRegistry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class PacketBuilder7<C, A1, A2, A3, A4, A5, A6, A7> {
    private final Identifier id;
    private final Side side;
    private final DeferredPacketRegistry registry;
    private final List<Param<?>> params;
    private Supplier<Handler7<C, A1, A2, A3, A4, A5, A6, A7>> handler;
    private int splitLimit = -1;

    PacketBuilder7(Identifier id, Side side, DeferredPacketRegistry registry, List<Param<?>> params) {
        this.id = id;
        this.side = side;
        this.registry = registry;
        this.params = params;
    }

    public <A8> PacketBuilder8<C, A1, A2, A3, A4, A5, A6, A7, A8> parameter(String name, PacketEndec<A8> endec) {
        return parameter(name, endec, null);
    }

    public <A8> PacketBuilder8<C, A1, A2, A3, A4, A5, A6, A7, A8> parameter(String name, PacketEndec<A8> endec, A8 def) {
        List<Param<?>> next = new ArrayList<>(params);
        next.add(new Param<>(name, endec, def));
        return new PacketBuilder8<>(id, side, registry, next);
    }

    public PacketBuilder7<C, A1, A2, A3, A4, A5, A6, A7> handler(Supplier<Handler7<C, A1, A2, A3, A4, A5, A6, A7>> handler) {
        this.handler = handler;
        return this;
    }

    //? if >=1.21.11 {
    /*public PacketBuilder7<C, A1, A2, A3, A4, A5, A6, A7> split(int at) {
        this.splitLimit = at;
        return this;
    }

    public PacketBuilder7<C, A1, A2, A3, A4, A5, A6, A7> split() {
        this.splitLimit = side.serverbound() ? 32_000 : 1_000_000;
        return this;
    }
    *///? }

    public Packet7<C, A1, A2, A3, A4, A5, A6, A7> build() {
        Objects.requireNonNull(handler);
        Packet7<C, A1, A2, A3, A4, A5, A6, A7> packet = new Packet7<>(id, side, params, PacketHandler.shouldMakeHandler(side) ? handler.get() : null, splitLimit);
        registry.track(packet);
        return packet;
    }
}
