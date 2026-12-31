package com.codex.composer.api.v1.networking.struct;

public enum Side {
    PC2S(true, true),
    PS2C(true, false),
    CC2S(false, true),
    CS2C(false, false);

    public final boolean play;
    private final boolean serverbound;

    Side(boolean play, boolean serverbound) {
        this.play = play;
        this.serverbound = serverbound;
    }

    public boolean serverbound() {
        return serverbound;
    }

    public boolean clientbound() {
        return !serverbound();
    }
}
