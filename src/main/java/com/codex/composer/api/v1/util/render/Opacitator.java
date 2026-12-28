package com.codex.composer.api.v1.util.render;

import net.minecraft.util.math.MathHelper;
import java.util.function.BiConsumer;

//? if <=1.21.5
import com.mojang.blaze3d.systems.RenderSystem;

public class Opacitator {
    public static void drawWithOpacity(float opacity, boolean apply, BiConsumer<Float, Integer> call) {
        if (apply) {
            //? if <=1.21.4
            RenderSystem.enableBlend();

            //? if <=1.21.5
            RenderSystem.setShaderColor(1f, 1f, 1f, opacity);
        }

        //~ if >=26.4 'MathHelper.clamp' -> 'Math.clamp'
        call.accept(opacity, Math.round(MathHelper.clamp(opacity * 255, 0, 255)));

        if (apply) {
            //? if <=1.21.5
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

            //? if <=1.21.4
            RenderSystem.disableBlend();
        }
    }

    public static void drawWithOpacity(float opacity, BiConsumer<Float, Integer> call) {
        drawWithOpacity(opacity, true, call);
    }
}
