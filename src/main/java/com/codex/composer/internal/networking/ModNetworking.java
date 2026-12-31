package com.codex.composer.internal.networking;

import com.codex.composer.api.v1.networking.context.ClientContext;
import com.codex.composer.api.v1.networking.context.ServerContext;
import com.codex.composer.api.v1.networking.struct.PacketEndec;
import com.codex.composer.api.v1.networking.struct.packet.Packet1;
import com.codex.composer.api.v1.networking.struct.packet.Packet2;
import com.codex.composer.api.v1.overlay.Overlays;
import com.codex.composer.api.v1.overlay.impl.Overlay;
import com.codex.composer.api.v1.registry.lazy.DeferredPacketRegistry;
import com.codex.composer.internal.Composer;
import com.codex.composer.internal.networking.handler.ClearOverlaysHandler;
import com.codex.composer.internal.networking.handler.ScrollActionHandler;
import com.codex.composer.internal.networking.handler.ShowCreditsHandler;
import com.codex.composer.internal.networking.handler.ShowOverlayHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

public class ModNetworking {
    private static final DeferredPacketRegistry PACKETS = new DeferredPacketRegistry(Composer.MOD_ID);

    // S2C Play
    public static final Packet2<ClientContext, Boolean, Boolean> CLEAR_OVERLAYS = PACKETS.playS2C("clear_overlays")
            .parameter("visible", PacketEndec.BOOL, false)
            .parameter("queue", PacketEndec.BOOL, false)
            .handler(ClearOverlaysHandler::new)
            .build();

    @SuppressWarnings("Convert2MethodRef")
    public static final Packet2<ClientContext, Boolean, Boolean> SHOW_CREDITS = PACKETS.playS2C("show_credits")
            .parameter("credits", PacketEndec.BOOL, true)
            .parameter("poem", PacketEndec.BOOL, true)
            .handler(() -> new ShowCreditsHandler())
            .build();

    public static final Packet1<ClientContext, Overlay> SHOW_OVERLAY = PACKETS.playS2C("show_overlay")
            .parameter("overlay", Overlays.ENDEC)
            .handler(ShowOverlayHandler::new)
            .build();

    // C2S Play
    public static final Packet2<ServerContext, Identifier, Double> SCROLL_ACTION = PACKETS.playC2S("scroll_action")
            .parameter("channel", PacketEndec.IDENTIFIER)
            .parameter("amount", PacketEndec.DOUBLE, 0d)
            .handler(ScrollActionHandler::new)
            .build();

    public static void initialize() {
        PACKETS.register();
    }

    @Environment(EnvType.CLIENT)
    public static void initializeClient() {
        PACKETS.registerClient();
    }
}
