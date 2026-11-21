package com.codex.composer.api.v1.networking.context;

import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public record ClientContext(MinecraftClient client, ClientPlayerEntity player, PacketSender responder) {}
