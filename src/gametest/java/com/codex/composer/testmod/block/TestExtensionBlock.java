package com.codex.composer.testmod.block;

//? if 1.21.4 {
import com.codex.composer.testmod.block.entity.TestExtensionBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;

public class TestExtensionBlock extends BlockWithEntity {
    public TestExtensionBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return createCodec(TestExtensionBlock::new);
    }

    @Override
    public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new TestExtensionBlockEntity(pos, state);
    }
}
//? }
