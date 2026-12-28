package com.codex.composer.internal.registry;

import com.codex.composer.api.v1.util.command.AnimatedOverlayAnimationArgumentType;
import com.codex.composer.api.v1.util.command.ColorArgumentType;
import com.codex.composer.api.v1.util.command.OverlayAnchorArgumentType;
import com.codex.composer.internal.Composer;
import com.codex.composer.internal.command.CreditsCommand;

//? if <=26.3 {
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.minecraft.command.argument.serialize.ConstantArgumentSerializer;
import net.minecraft.util.Identifier;
//? } else {
/*import com.codex.composer.api.v1.registry.lazy.DeferredArgumentTypeRegistry;
import net.minecraft.command.argument.Argument;
*///? }

public class ModArgumentTypes {
    //? if <=26.3 {
    public static final Identifier COLOR = Composer.identify("color");
    public static final Identifier OVERLAY_ANCHOR = Composer.identify("overlay_anchor");
    public static final Identifier ANIMATED_OVERLAY_ANIMATION = Composer.identify("animated_overlay_animation");
    public static final Identifier CREDITS_TYPE = Composer.identify("credits_type");
    //?} else {
    /*private static final DeferredArgumentTypeRegistry REGISTRY = new DeferredArgumentTypeRegistry(Composer.MOD_ID);

    public static final Argument.Serializer<ColorArgumentType> COLOR = REGISTRY.register("color", ColorArgumentType.SERIALIZER);
    public static final Argument.Serializer<OverlayAnchorArgumentType> OVERLAY_ANCHOR = REGISTRY.register("overlay_anchor", Argument.unitSerializer(OverlayAnchorArgumentType.INSTANCE));
    public static final Argument.Serializer<AnimatedOverlayAnimationArgumentType> ANIMATED_OVERLAY_ANIMATION = REGISTRY.register("animated_overlay_animation", Argument.unitSerializer(AnimatedOverlayAnimationArgumentType.INSTANCE));
    public static final Argument.Serializer<CreditsCommand.CreditsTypeArgumentType> CREDITS_TYPE = REGISTRY.register("credits_type", Argument.unitSerializer(CreditsCommand.CreditsTypeArgumentType.INSTANCE));
    *///? }

    public static void initialize() {
        //? if <=26.3 {
        ArgumentTypeRegistry.registerArgumentType(COLOR, ColorArgumentType.class, ColorArgumentType.Serializer.INSTANCE);
        ArgumentTypeRegistry.registerArgumentType(OVERLAY_ANCHOR, OverlayAnchorArgumentType.class, ConstantArgumentSerializer.of(OverlayAnchorArgumentType::all));
        ArgumentTypeRegistry.registerArgumentType(ANIMATED_OVERLAY_ANIMATION, AnimatedOverlayAnimationArgumentType.class, ConstantArgumentSerializer.of(AnimatedOverlayAnimationArgumentType::all));
        ArgumentTypeRegistry.registerArgumentType(CREDITS_TYPE, CreditsCommand.CreditsTypeArgumentType.class, ConstantArgumentSerializer.of(CreditsCommand.CreditsTypeArgumentType::all));
        //?}
    }
}
