package com.codex.composer.testmod.block.entity;

//? if 1.21.4 {
import com.codex.composer.api.v1.block.entity.MultiblockExtensionBlockEntity;
import com.codex.composer.testmod.registry.TestBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

public class TestExtensionBlockEntity extends BlockEntity implements MultiblockExtensionBlockEntity {
    @Nullable
    private BlockPos controllerPos;

    @Nullable
    private Identifier extensionId;

    public TestExtensionBlockEntity(BlockPos pos, BlockState state) {
        super(TestBlockEntities.EXTENSION, pos, state);
    }

    @Override
    public void onAttached(BlockPos controllerPos, Identifier extensionId) {
        this.controllerPos = controllerPos.toImmutable();
        this.extensionId = extensionId;
    }

    @Override
    public void onDetached(BlockPos controllerPos) {
        if (controllerPos.equals(this.controllerPos)) {
            this.controllerPos = null;
            this.extensionId = null;
        }
    }

    public boolean isAttached() {
        return controllerPos != null;
    }
}
//? }