package com.codex.composer.gametest;

//? if 1.21.4 {
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

public class SanityTest implements FabricGameTest {
    @GameTest(templateName = EMPTY_STRUCTURE)
    public void sanityTest(TestContext ctx) {
        ctx.assertTrue(true, "This should always pass! If it doesn't, god help you");
        ctx.complete();
    }
}
//? }
