package com.codex.composer.overlays;

import com.codex.composer.api.v1.overlay.Overlays;
import com.codex.composer.api.v1.overlay.impl.AnimatedOverlay;
import com.codex.composer.api.v1.overlay.impl.Overlay;
import com.codex.composer.support.MinecraftBootstrap;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MinecraftBootstrap.class)
class TextOverlayTest {
    private static PacketByteBuf encoded() {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeEnumConstant(Overlay.Anchor.TOP_LEFT);            // anchor
        buf.writeString("hello");                                 // text
        buf.writeInt(0xFF00FF);                                // color
        buf.writeDouble(1.5);                                 // scale
        buf.writeBoolean(true);                              // shadow
        buf.writeEnumConstant(AnimatedOverlay.Animation.BOTH); // animation
        buf.writeInt(1);                                    // enter
        buf.writeInt(2);                                   // hold
        buf.writeInt(3);                                  // exit
        return buf;
    }

    @Test
    void serializerRoundTrips() {
        var serializer = new Overlays.TextOverlay.Serializer();
        PacketByteBuf original = encoded();
        byte[] expected = ByteBufUtil.getBytes(original);

        PacketByteBuf again = new PacketByteBuf(Unpooled.buffer());
        serializer.write(serializer.read(original), again);
        assertArrayEquals(expected, ByteBufUtil.getBytes(again));
    }

    @Test
    void expiresAfterEnterHoldExit() {
        var overlay = new Overlays.TextOverlay.Serializer().read(encoded());
        for (int tick = 0; tick < 6; tick++) {
            assertFalse(overlay.shouldRemove(), "removed early at tick " + tick);
            overlay.tick();
        }
        assertTrue(overlay.shouldRemove());
    }
}
