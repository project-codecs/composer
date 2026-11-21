package com.codex.composer.api.v1.networking.context;

import net.fabricmc.fabric.api.networking.v1.PacketSender;
//~ if <=1.20.4 'Configuration' -> 'Login' {
import net.minecraft.server.network.ServerConfigurationNetworkHandler;

public record ServerConfigContext(ServerConfigurationNetworkHandler networkHandler, PacketSender responder) {}
//~ }