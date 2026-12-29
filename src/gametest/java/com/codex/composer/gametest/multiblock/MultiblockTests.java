package com.codex.composer.gametest.multiblock;

//? if 1.21.4 {
import com.codex.composer.testmod.block.entity.TestControllerBlockEntity;
import com.codex.composer.testmod.block.entity.TestExtensionBlockEntity;
import com.codex.composer.testmod.registry.TestBlocks;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public class MultiblockTests implements FabricGameTest {
    private static final BlockPos CONTROLLER_A = new BlockPos(0, 1, 1);
    private static final BlockPos CONTROLLER_B = new BlockPos(1, 1, 2);
    private static final BlockPos CONTROLLER_C = new BlockPos(2, 1, 1);
    private static final BlockPos CONTROLLER_D = new BlockPos(1, 1, 0);

    @GameTest(templateName = "composer-test:valid_a")
    public void validRotated0(TestContext ctx) {
        assertFormed(ctx, CONTROLLER_A);
    }

    @GameTest(templateName = "composer-test:valid_b")
    public void validRotated90(TestContext ctx) {
        assertFormed(ctx, CONTROLLER_B);
    }

    @GameTest(templateName = "composer-test:valid_c")
    public void validRotated180(TestContext ctx) {
        assertFormed(ctx, CONTROLLER_C);
    }

    @GameTest(templateName = "composer-test:valid_d")
    public void validRotated270(TestContext ctx) {
        assertFormed(ctx, CONTROLLER_D);
    }

    @GameTest(templateName = "composer-test:valid_wildcards")
    public void validWildcards(TestContext ctx) {
        assertFormed(ctx, CONTROLLER_A);
    }

    @GameTest(templateName = "composer-test:invalid_mismatch")
    public void invalidMismatch(TestContext ctx) {
        assertNotFormed(ctx);
    }

    @GameTest(templateName = "composer-test:invalid_mismatch_air")
    public void invalidMismatchAir(TestContext ctx) {
        assertNotFormed(ctx);
    }

    @GameTest(templateName = "composer-test:invalid_mismatch_missing")
    public void invalidMismatchMissing(TestContext ctx) {
        assertNotFormed(ctx);
    }

    @GameTest(templateName = "composer-test:invalid_too_few_extensions")
    public void invalidTooFewExtensions(TestContext ctx) {
        assertNotFormed(ctx);
    }

    @GameTest(templateName = "composer-test:invalid_too_many_extensions")
    public void invalidTooManyExtensions(TestContext ctx) {
        assertNotFormed(ctx);
    }

    @GameTest(templateName = "composer-test:valid_a")
    public void extensionAttaches(TestContext ctx) {
        ctx.waitAndRun(2, () -> {
            TestExtensionBlockEntity extension = ctx.getBlockEntity(new BlockPos(1, 1, 2));
            ctx.assertTrue(extension.isAttached(), "Extension should be attached to the controller.");
            ctx.complete();
        });
    }

    @GameTest(templateName = "composer-test:valid_a")
    public void controllerRemovalDetachesExtensions(TestContext ctx) {
        ctx.waitAndRun(2, () -> {
            TestExtensionBlockEntity extension = ctx.getBlockEntity(new BlockPos(1, 1, 2));
            ctx.assertTrue(extension.isAttached(), "Extension should initially be attached.");
            ctx.setBlockState(CONTROLLER_A, Blocks.AIR);
            ctx.waitAndRun(2, () -> {
                ctx.assertFalse(extension.isAttached(), "Extension should detach when its controller is removed.");
                ctx.complete();
            });
        });
    }

    private static void assertFormed(TestContext ctx, BlockPos controllerPos) {
        ctx.waitAndRun(2, () -> {
            TestControllerBlockEntity controller = ctx.getBlockEntity(controllerPos);
            ctx.assertTrue(controller.isFormed(), "The valid structure should form.");
            ctx.complete();
        });
    }

    private static void assertNotFormed(TestContext ctx) {
        ctx.waitAndRun(2, () -> {
            TestControllerBlockEntity controller = ctx.getBlockEntity(MultiblockTests.CONTROLLER_A);
            ctx.assertFalse(controller.isFormed(), "The invalid structure should not form.");
            ctx.complete();
        });
    }
}
//? }
