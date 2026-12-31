package com.codex.composer.api.v1.networking.struct.packet.builder;

import static com.codex.composer.api.v1.networking.struct.PacketHandler.Handler1;

import com.codex.composer.api.v1.networking.struct.PacketEndec;
import com.codex.composer.api.v1.networking.struct.PacketHandler;
import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import com.codex.composer.api.v1.networking.struct.packet.Packet1;
import com.codex.composer.api.v1.registry.lazy.DeferredPacketRegistry;
import net.minecraft.util.Identifier;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class PacketBuilder1<C, A1> {
    private final Identifier id;
    private final Side side;
    private final DeferredPacketRegistry registry;
    private final List<Param<?>> params;
    private Supplier<Handler1<C, A1>> handler;
    private int splitLimit = -1;

    PacketBuilder1(Identifier id, Side side, DeferredPacketRegistry registry, List<Param<?>> params) {
        this.id = id;
        this.side = side;
        this.registry = registry;
        this.params = params;
    }

    public <A2> PacketBuilder2<C, A1, A2> parameter(String name, PacketEndec<A2> endec) {
        return parameter(name, endec, null);
    }

    public <A2> PacketBuilder2<C, A1, A2> parameter(String name, PacketEndec<A2> endec, A2 def) {
        List<Param<?>> next = new ArrayList<>(params);
        next.add(new Param<>(name, endec, def));
        return new PacketBuilder2<>(id, side, registry, next);
    }

    public PacketBuilder1<C, A1> handler(Supplier<Handler1<C, A1>> handler) {
        this.handler = handler;
        return this;
    }

    //? if >=1.21.11 {
    /*public PacketBuilder1<C, A1> split(int at) {
        this.splitLimit = at;
        return this;
    }

    public PacketBuilder1<C, A1> split() {
        this.splitLimit = side.serverbound() ? 32_000 : 1_000_000;
        return this;
    }
    *///? }

    public Packet1<C, A1> build() {
        Objects.requireNonNull(handler);
        Packet1<C, A1> packet = new Packet1<>(id, side, params, PacketHandler.shouldMakeHandler(side) ? handler.get() : null, splitLimit);
        registry.track(packet);
        return packet;
    }
}
