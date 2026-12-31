package com.codex.composer.networking;

import com.codex.composer.api.v1.networking.ComposedPayload;
import com.codex.composer.api.v1.networking.struct.PacketEndec;
import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import com.codex.composer.api.v1.networking.struct.packet.Packet2;
import com.codex.composer.support.MinecraftBootstrap;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MinecraftBootstrap.class)
class ComposedPacketTest {
    private final List<Object> received = new ArrayList<>();

    private Packet2<String, Integer, List<String>> packet() {
        // We can't do this sadly because this would need a ClientContext which we cannot provide for obvious reasons
//        return new DeferredPacketRegistry("test")
//                .playS2C("packet")
//                .parameter("number", PacketEndec.INT, null)
//                .parameter("words", PacketEndec.list(PacketEndec.STRING), List.of("default"))
//                .handler(() -> (number, words, context) -> received.addAll(List.of(number, words, context)))
//                .build();

        return new Packet2<>(
                Identifier.of("test", "packet"),
                Side.PS2C,
                List.of(
                        new Param<>("number", PacketEndec.INT, null),
                        new Param<>("words", PacketEndec.list(PacketEndec.STRING), List.of("default"))
                ),
                (number, words, context) -> received.addAll(List.of(number, words, context)),
                -1
        );
    }

    @Test
    void roundTripReachesTheHandler() {
        var packet = packet();
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        ComposedPayload payload = packet.of(-7, List.of("a", "b"));
        payload.write(buf);
        packet.dispatch(packet.read(buf), "context");

        assertEquals(List.of(-7, List.of("a", "b"), "context"), received);
        assertEquals(0, buf.readableBytes());
    }

    @Test
    void defaultsAndRequiredParameters() {
        var packet = packet();
        assertEquals(List.of("default"), packet.of(1, null).values()[1]);
        assertThrows(IllegalArgumentException.class, () -> packet.of(null, null));
    }

    //? if >=1.20.6 {
    @Test
    void registryParametersAreRejectedOutsidePlay() {
        assertTrue(PacketEndec.list(PacketEndec.ITEM_STACK).requiresRegistry());
        List<Param<?>> params = List.of(new Param<>("a", PacketEndec.ITEM_STACK, null), new Param<>("b", PacketEndec.INT, 0));
        assertThrows(IllegalArgumentException.class, () -> new Packet2<>(Identifier.of("test", "config"), Side.CS2C, params, null, -1));
    }
    //? }
}
