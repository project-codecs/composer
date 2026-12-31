package com.codex.composer.api.v1.networking.struct.packet.builder;

import static com.codex.composer.api.v1.networking.struct.PacketHandler.Handler12;

import com.codex.composer.api.v1.networking.struct.PacketHandler;
import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import com.codex.composer.api.v1.networking.struct.packet.Packet12;
import com.codex.composer.api.v1.registry.lazy.DeferredPacketRegistry;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class PacketBuilder12<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12> {
    private final Identifier id;
    private final Side side;
    private final DeferredPacketRegistry registry;
    private final List<Param<?>> params;
    private Supplier<Handler12<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12>> handler;
    private int splitLimit = -1;

    PacketBuilder12(Identifier id, Side side, DeferredPacketRegistry registry, List<Param<?>> params) {
        this.id = id;
        this.side = side;
        this.registry = registry;
        this.params = params;
    }

    public PacketBuilder12<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12> handler(Supplier<Handler12<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12>> handler) {
        this.handler = handler;
        return this;
    }

    //? if >=1.21.11 {
    /*public PacketBuilder12<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12> split(int at) {
        this.splitLimit = at;
        return this;
    }

    public PacketBuilder12<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12> split() {
        this.splitLimit = side.serverbound() ? 32_000 : 1_000_000;
        return this;
    }
    *///? }

    public Packet12<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12> build() {
        Objects.requireNonNull(handler);
        Packet12<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12> packet = new Packet12<>(id, side, params, PacketHandler.shouldMakeHandler(side) ? handler.get() : null, splitLimit);
        registry.track(packet);
        return packet;
    }
}
