package com.codex.composer.api.v1.networking;

import com.codex.composer.api.v1.networking.struct.PacketEndec;
import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

import java.util.List;

//? if <=1.20.4 {
/*import net.fabricmc.fabric.api.networking.v1.PacketType;
*///?} else {
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
//?}

public abstract class ComposedPacket<C> {
    private final Identifier id;
    private final Side side;
    private final List<Param<?>> params;
    private final int splitLimit;

    //? if <=1.20.4 {
    /*private final PacketType<ComposedPayload> type;
    *///?} else {
    private final CustomPayload.Id<ComposedPayload> payloadId;
    private final PacketCodec<PacketByteBuf, ComposedPayload> codec;
    //?}

    protected ComposedPacket(Identifier id, Side side, List<Param<?>> params, int splitLimit) {
        this.id = id;
        this.side = side;
        this.params = List.copyOf(params);
        this.splitLimit = splitLimit;

        if (!side.play) {
            for (Param<?> param : params) {
                if (param.endec().requiresRegistry()) throw new IllegalArgumentException(
                        "Parameter '" + param.name() + "' of configuration packet '" + id + "' needs registry accesss, " +
                                "which does not exist during the configuration stage."
                );
            }
        }

        //? if <=1.20.4 {
        /*this.type = PacketType.create(id, buf -> new ComposedPayload(this, this.read(buf)));
        *///?} else {
        this.payloadId = new CustomPayload.Id<>(id);
        this.codec = PacketCodec.of(ComposedPayload::write, buf -> new ComposedPayload(this, this.read(buf)));
        //?}
    }

    public Identifier id() { return id; }
    public Side side() { return side; }

    public int maxPart() {
        return Math.min(side.serverbound() ? 32_000 : 1_000_000, splitLimit);
    }

    public boolean isLarge() {
        return splitLimit != -1;
    }

    //? if <=1.20.4 {
    /*public PacketType<ComposedPayload> type() { return type; }
    *///?} else {
    public CustomPayload.Id<ComposedPayload> payloadId() { return payloadId; }
    public PacketCodec<PacketByteBuf, ComposedPayload> codec() { return codec; }
    //?}

    protected abstract void invoke(Object[] values, C context);

    @SuppressWarnings("unchecked")
    public final void dispatch(Object[] values, Object context) {
        invoke(values, (C) context);
    }

    protected final ComposedPayload payload(Object[] raw) {
        Object[] out = new Object[params.size()];
        for (int i = 0; i < out.length; i++) {
            Param<?> p = params.get(i);
            Object v = raw[i] != null ? raw[i] : p.def();
            if (v == null) throw new IllegalArgumentException("Parameter '" + p.name() + "' of packet " + id + " is required");
            out[i] = v;
        }
        return new ComposedPayload(this, out);
    }

    @SuppressWarnings("unchecked")
    final void write(PacketByteBuf buf, Object[] values) {
        for (int i = 0; i < values.length; i++)
            ((PacketEndec<Object>) params.get(i).endec()).write(buf, values[i]);
    }

    public final Object[] read(PacketByteBuf buf) {
        Object[] out = new Object[params.size()];
        for (int i = 0; i < out.length; i++) out[i] = params.get(i).endec().read(buf);
        return out;
    }
}
