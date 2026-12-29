package com.codex.composer.testmod.registry;

//? if 1.21.4 {
import com.codex.composer.api.v1.registry.lazy.DeferredBlockRegistry;
import com.codex.composer.testmod.TestModMain;
import com.codex.composer.testmod.block.TestControllerBlock;
import com.codex.composer.testmod.block.TestExtensionBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;

public class TestBlocks {
    private static final DeferredBlockRegistry REGISTRY = new DeferredBlockRegistry(TestModMain.MOD_ID);

    public static final Block TEST_CONTROLLER = REGISTRY.register("test_controller", TestControllerBlock::new, AbstractBlock.Settings.copy(Blocks.YELLOW_CONCRETE));
    public static final Block TEST_EXTENSION = REGISTRY.register("test_extension", TestExtensionBlock::new, AbstractBlock.Settings.copy(Blocks.BLUE_CONCRETE));

    public static void initialize() {

    }
}
//? }
