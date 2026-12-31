package com.codex.composer.api.v1.networking.struct.packet.builder;

import static com.codex.composer.api.v1.networking.struct.PacketHandler.Handler9;

import com.codex.composer.api.v1.networking.struct.PacketEndec;
import com.codex.composer.api.v1.networking.struct.PacketHandler;
import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import com.codex.composer.api.v1.networking.struct.packet.Packet9;
import com.codex.composer.api.v1.registry.lazy.DeferredPacketRegistry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class PacketBuilder9<C, A1, A2, A3, A4, A5, A6, A7, A8, A9> {
    private final Identifier id;
    private final Side side;
    private final DeferredPacketRegistry registry;
    private final List<Param<?>> params;
    private Supplier<Handler9<C, A1, A2, A3, A4, A5, A6, A7, A8, A9>> handler;
    private int splitLimit = -1;

    PacketBuilder9(Identifier id, Side side, DeferredPacketRegistry registry, List<Param<?>> params) {
        this.id = id;
        this.side = side;
        this.registry = registry;
        this.params = params;
    }

    public <A10> PacketBuilder10<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10> parameter(String name, PacketEndec<A10> endec) {
        return parameter(name, endec, null);
    }

    public <A10> PacketBuilder10<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10> parameter(String name, PacketEndec<A10> endec, A10 def) {
        List<Param<?>> next = new ArrayList<>(params);
        next.add(new Param<>(name, endec, def));
        return new PacketBuilder10<>(id, side, registry, next);
    }

    public PacketBuilder9<C, A1, A2, A3, A4, A5, A6, A7, A8, A9> handler(Supplier<Handler9<C, A1, A2, A3, A4, A5, A6, A7, A8, A9>> handler) {
        this.handler = handler;
        return this;
    }

    //? if >=1.21.11 {
    /*public PacketBuilder9<C, A1, A2, A3, A4, A5, A6, A7, A8, A9> split(int at) {
        this.splitLimit = at;
        return this;
    }

    public PacketBuilder9<C, A1, A2, A3, A4, A5, A6, A7, A8, A9> split() {
        this.splitLimit = side.serverbound() ? 32_000 : 1_000_000;
        return this;
    }
    *///? }

    public Packet9<C, A1, A2, A3, A4, A5, A6, A7, A8, A9> build() {
        Objects.requireNonNull(handler);
        Packet9<C, A1, A2, A3, A4, A5, A6, A7, A8, A9> packet = new Packet9<>(id, side, params, PacketHandler.shouldMakeHandler(side) ? handler.get() : null, splitLimit);
        registry.track(packet);
        return packet;
    }
}
