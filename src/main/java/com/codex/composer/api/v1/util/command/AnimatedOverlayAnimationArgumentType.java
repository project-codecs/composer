package com.codex.composer.api.v1.util.command;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.command.argument.EnumArgumentType;
import net.minecraft.server.command.ServerCommandSource;
import com.codex.composer.api.v1.overlay.impl.AnimatedOverlay;

//? if >=26.4
//import com.codex.composer.internal.registry.ModArgumentTypes;

public class AnimatedOverlayAnimationArgumentType extends EnumArgumentType<AnimatedOverlay.Animation> {
    public AnimatedOverlayAnimationArgumentType() {
        super(AnimatedOverlay.Animation.CODEC, AnimatedOverlay.Animation::values);
    }

    public static final AnimatedOverlayAnimationArgumentType INSTANCE = new AnimatedOverlayAnimationArgumentType();

    //~ if >=26.4 'AnimatedOverlayAnimationArgumentType' -> 'com.mojang.brigadier.arguments.ArgumentType<AnimatedOverlay.Animation>'
    public static AnimatedOverlayAnimationArgumentType all() {
        //? if <=26.3
        return INSTANCE;

        //? if >=26.4
        //return INSTANCE.createArgumentType();
    }

    public static AnimatedOverlay.Animation getAnchor(CommandContext<ServerCommandSource> ctx, String name) {
        return ctx.getArgument(name, AnimatedOverlay.Animation.class);
    }

    //? if >=26.4 {
    /*@Override
    public Serializer<? extends EnumArgumentType<AnimatedOverlay.Animation>> getSerializer() {
        return ModArgumentTypes.ANIMATED_OVERLAY_ANIMATION;
    }
    *///? }
}
