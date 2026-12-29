package com.codex.composer;

import com.codex.composer.support.MinecraftBootstrap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.spongepowered.asm.mixin.MixinEnvironment;

@ExtendWith(MinecraftBootstrap.class)
class MixinAuditTest {
    @Test
    void allMixinsApply() {
        MixinEnvironment.getCurrentEnvironment().audit();
    }
}
