package com.codex.composer.api.v1.networking;

import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.network.PacketByteBuf;

//? if <=1.20.4 {
/*import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PacketType;
*///?} else {
import net.minecraft.network.packet.CustomPayload;
//?}

public class ComposedPayload implements /*? if <=1.20.4 { *//*FabricPacket*//*? } else {*/CustomPayload/*?}*/ {
    private final ComposedPacket<?> packet;
    private final Object[] values;

    ComposedPayload(ComposedPacket<?> packet, Object[] values) {
        this.packet = packet;
        this.values = values;
    }

    public Object[] values() { return values; }
    public ComposedPacket<?> packet() { return packet; }

    public void sendTo(PacketSender sender) {
        //? if <=1.20.4 {
        /*if (packet.side().play) sender.sendPacket(this);
        else {
            PacketByteBuf buf = PacketByteBufs.create();
            write(buf);
            sender.sendPacket(packet.id(), buf);
        }
        *///? } else
        sender.sendPacket(this);
    }

    //? if <=1.20.4 {
    /*@Override
    public void write(PacketByteBuf buf) { packet.write(buf, values); }

    @Override
    public PacketType<?> getType() { return packet.type(); }
    *///?} else {
    public void write(PacketByteBuf buf) { packet.write(buf, values); }

    @Override
    public Id<? extends CustomPayload> getId() { return packet.payloadId(); }
    //?}
}
