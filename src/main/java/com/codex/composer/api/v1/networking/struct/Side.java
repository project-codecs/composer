package com.codex.composer.api.v1.networking.struct;

public enum Side {
    PC2S(true),
    PS2C(true),
    CC2S(false),
    CS2C(false);

    public final boolean play;

    Side(boolean play) {
        this.play = play;
    }

    public boolean serverbound() {
        return this == PC2S || this == CC2S;
    }

    public boolean clientbound() {
        return !serverbound();
    }
}
