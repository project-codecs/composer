package com.codex.composer.testmod.block.entity;

//? if 1.21.4 {
import com.codex.composer.api.v1.multiblock.ingame.MultiblockController;
import com.codex.composer.api.v1.multiblock.ingame.MultiblockHost;
import com.codex.composer.testmod.block.TestControllerBlock;
import com.codex.composer.testmod.registry.TestBlockEntities;
import com.codex.composer.testmod.registry.TestMultiblocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.Direction;
import org.jetbrains.annotations.NotNull;

public class TestControllerBlockEntity extends BlockEntity implements MultiblockHost {
    private final MultiblockController controller = new MultiblockController(this);

    public TestControllerBlockEntity(BlockPos pos, BlockState state) {
        super(TestBlockEntities.CONTROLLER, pos, state);
    }

    @Override
    public MultiblockController getMultiblockController() {
        return controller;
    }

    @Override
    public Identifier multiblock() {
        return TestMultiblocks.BASIC_3X3X6;
    }

    public boolean isFormed() {
        return controller.isFormed();
    }

    @Override
    public Direction getOrientation(BlockState state) {
        return state.get(TestControllerBlock.FACING).getOpposite();
    }

    @Override
    protected void writeNbt(@NotNull NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        nbt.putBoolean("formed", controller.isFormed());
    }

    @Override
    public void readNbt(@NotNull NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        controller.restoreFormed(nbt.getBoolean("formed"));
    }
}
//? }