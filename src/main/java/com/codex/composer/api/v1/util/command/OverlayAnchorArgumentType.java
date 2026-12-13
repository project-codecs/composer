package com.codex.composer.api.v1.util.command;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.command.argument.EnumArgumentType;
import net.minecraft.server.command.ServerCommandSource;
import com.codex.composer.api.v1.overlay.impl.Overlay;

//? if >=26.4
//import com.codex.composer.internal.registry.ModArgumentTypes;

public class OverlayAnchorArgumentType extends EnumArgumentType<Overlay.Anchor> {
    public OverlayAnchorArgumentType() {
        super(Overlay.Anchor.CODEC, Overlay.Anchor::values);
    }

    public static final OverlayAnchorArgumentType INSTANCE = new OverlayAnchorArgumentType();

    //~ if >=26.4 'OverlayAnchorArgumentType' -> 'com.mojang.brigadier.arguments.ArgumentType<Overlay.Anchor>'
    public static OverlayAnchorArgumentType all() {
        //? if <=26.3
        return INSTANCE;

        //? if >=26.4
        //return INSTANCE.createArgumentType();
    }

    public static Overlay.Anchor getAnchor(CommandContext<ServerCommandSource> ctx, String name) {
        return ctx.getArgument(name, Overlay.Anchor.class);
    }

    //? if >=26.4 {
    /*@Override
    public Serializer<? extends EnumArgumentType<Overlay.Anchor>> getSerializer() {
        return ModArgumentTypes.OVERLAY_ANCHOR;
    }
    *///? }
}
