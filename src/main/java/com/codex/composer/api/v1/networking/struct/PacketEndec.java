package com.codex.composer.api.v1.networking.struct;

import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;

//? if >=1.20.6 {
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
//?}

public interface PacketEndec<T> {
    void write(PacketByteBuf buf, T value);
    T read(PacketByteBuf buf);

    default boolean requiresRegistry() { return false; }

    static <T> PacketEndec<T> of(BiConsumer<PacketByteBuf, T> writer, Function<PacketByteBuf, T> reader) {
        return new PacketEndec<>() {
            @Override public void write(PacketByteBuf buf, T value) { writer.accept(buf, value); }
            @Override public T read(PacketByteBuf buf) { return reader.apply(buf); }
        };
    }

    static <T> PacketEndec<List<T>> list(PacketEndec<T> element) {
        PacketEndec<List<T>> base = of((buf, list) -> {
            buf.writeVarInt(list.size());
            for (T t : list) element.write(buf, t);
        }, buf -> {
            int n = buf.readVarInt();
            List<T> out = new ArrayList<>(n);
            for (int i = 0; i < n; i++) out.add(element.read(buf));
            return out;
        });
        return new PacketEndec<>() {
            @Override public void write(PacketByteBuf buf, List<T> value) { base.write(buf, value); }
            @Override public List<T> read(PacketByteBuf buf) { return base.read(buf); }
            @Override public boolean requiresRegistry() { return element.requiresRegistry(); }
        };
    }

    PacketEndec<Boolean> BOOL = of(PacketByteBuf::writeBoolean, PacketByteBuf::readBoolean);
    PacketEndec<Byte> BYTE = of((b, v) -> b.writeByte(v), PacketByteBuf::readByte);
    PacketEndec<byte[]> BYTE_ARRAY = of((b, v) -> b.writeByteArray(v), buf -> buf.readByteArray());
    PacketEndec<Short> SHORT = of((b, v) -> b.writeShort(v), PacketByteBuf::readShort);
    PacketEndec<Integer> INT = of(PacketByteBuf::writeVarInt, PacketByteBuf::readVarInt);
    PacketEndec<Long> LONG = of(PacketByteBuf::writeVarLong, PacketByteBuf::readVarLong);
    PacketEndec<Float> FLOAT = of(PacketByteBuf::writeFloat, PacketByteBuf::readFloat);
    PacketEndec<Double> DOUBLE = of(PacketByteBuf::writeDouble, PacketByteBuf::readDouble);
    PacketEndec<String> STRING = of(PacketByteBuf::writeString, PacketByteBuf::readString);
    PacketEndec<UUID> UUID = of((b, v) -> b.writeUuid(v), buf -> buf.readUuid());
    PacketEndec<Identifier> IDENTIFIER = of(PacketByteBuf::writeIdentifier, PacketByteBuf::readIdentifier);
    PacketEndec<BlockPos> BLOCK_POS  = of((b, v) -> b.writeBlockPos(v), buf -> buf.readBlockPos());

    //? if >=1.20.6 {
    static <T> PacketEndec<T> of(PacketCodec<PacketByteBuf, T> codec) {
        return of(codec::encode, codec::decode);
    }

    static <T> PacketEndec<T> ofRegistry(PacketCodec<RegistryByteBuf, T> codec) {
        return new PacketEndec<>() {
            @Override public void write(PacketByteBuf buf, T value) { codec.encode(PacketEndec.registryBuf(buf), value); }
            @Override public T read(PacketByteBuf buf) { return codec.decode(PacketEndec.registryBuf(buf)); }
            @Override public boolean requiresRegistry() { return true; }
        };
    }

    private static RegistryByteBuf registryBuf(PacketByteBuf buf) {
        if (buf instanceof RegistryByteBuf registryBuf) return registryBuf;
        throw new IllegalStateException("This parameter needs a RegistryByteBuf (play phase), got " + buf.getClass().getName());
    }

    PacketEndec<ItemStack> ITEM_STACK = ofRegistry(ItemStack.PACKET_CODEC);
    //?} else {
    /*PacketEndec<ItemStack> ITEM_STACK = of((b, v) -> b.writeItemStack(v), PacketByteBuf::readItemStack);
    *///?}
}
