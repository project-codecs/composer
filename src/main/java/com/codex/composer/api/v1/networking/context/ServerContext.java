package com.codex.composer.api.v1.networking.context;

import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public record ServerContext(ServerPlayerEntity player, MinecraftServer server, PacketSender responder) {}
