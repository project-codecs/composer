package com.codex.composer.internal.data.assets;

import com.codex.composer.api.v1.datagen.ComposerModelProvider;
import com.codex.composer.internal.Composer;
import com.codex.composer.internal.registry.ModBlocks;
import com.codex.composer.internal.registry.ModItems;

//? if <=1.21.3 {
/*import net.minecraft.data.client.*;
*///? } else
import net.minecraft.client.data.*;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;

public class ModModelProvider extends ComposerModelProvider {
    public ModModelProvider(FabricDataOutput output) {
        super(output);
        enableAutomaticItemModels(Composer.MOD_ID);
    }
}
