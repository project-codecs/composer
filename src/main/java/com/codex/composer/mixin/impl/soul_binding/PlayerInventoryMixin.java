package com.codex.composer.mixin.impl.soul_binding;

import com.codex.composer.api.v1.item.settings.component.SoulboundComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInventory.class)
public abstract class PlayerInventoryMixin {
    //? if minecraft: >=26.3 {
    /*@Shadow public abstract ItemStack getSelectedStack();

    @Inject(method = "dropSelectedItem", at = @At("HEAD"), cancellable = true)
    public void composer$preventSoulboundDrop(boolean entireStack, CallbackInfoReturnable<ItemStack> cir) {
        if (SoulboundComponent.shouldNotDrop(getSelectedStack())) cir.setReturnValue(getSelectedStack());
    }
    *///? }
}
