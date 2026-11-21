package com.codex.composer.api.v1.networking.struct;

public record Param<T>(String name, PacketEndec<T> endec, T def) {}
