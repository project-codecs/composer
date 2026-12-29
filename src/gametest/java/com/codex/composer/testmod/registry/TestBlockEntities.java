package com.codex.composer.testmod.registry;

//? if 1.21.4 {
import com.codex.composer.api.v1.registry.lazy.DeferredBlockEntityRegistry;
import com.codex.composer.testmod.TestModMain;
import com.codex.composer.testmod.block.entity.TestControllerBlockEntity;
import com.codex.composer.testmod.block.entity.TestExtensionBlockEntity;
import net.minecraft.block.entity.BlockEntityType;

public class TestBlockEntities {
    private static final DeferredBlockEntityRegistry REGISTRY = new DeferredBlockEntityRegistry(TestModMain.MOD_ID);

    public static final BlockEntityType<TestControllerBlockEntity> CONTROLLER = REGISTRY.register(
            "test_controller", TestControllerBlockEntity::new, TestBlocks.TEST_CONTROLLER
    );

    public static final BlockEntityType<TestExtensionBlockEntity> EXTENSION = REGISTRY.register(
            "test_extension", TestExtensionBlockEntity::new, TestBlocks.TEST_EXTENSION
    );

    public static void initialize() {

    }
}
//? }
