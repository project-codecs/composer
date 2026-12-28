package com.codex.composer.internal.command;

import com.codex.composer.api.v1.overlay.impl.AnimatedOverlay;
import com.codex.composer.api.v1.util.command.AnimatedOverlayAnimationArgumentType;
import com.codex.composer.api.v1.util.command.ComposerCommand;
import com.codex.composer.internal.networking.ModNetworking;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.argument.EnumArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.StringIdentifiable;

import java.util.List;
import java.util.Locale;

//? if >=26.4
//import com.codex.composer.internal.registry.ModArgumentTypes;

public class CreditsCommand extends ComposerCommand {
    @Override
    public void register(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess registryAccess, CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(
                CommandManager.literal("credits").then(
                        CommandManager.argument("for", EntityArgumentType.players()).then(
                                CommandManager.argument("type", CreditsTypeArgumentType.all()).executes(this::roll)
                        )
                )
        );
    }

    private int roll(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        CreditsType type = CreditsTypeArgumentType.get(ctx, "type");
        List<ServerPlayerEntity> players = (List<ServerPlayerEntity>) EntityArgumentType.getPlayers(ctx, "for"); // Safe to type cast because internally it is an ArrayList<SPE>

        players.forEach(player -> ServerPlayNetworking.send(player, ModNetworking.SHOW_CREDITS.of(type.credits, type.poem)));

        return success(ctx, Text.translatable("composer.credits.success" + type.suffix, players.size()));
    }

    @Override
    protected Text buildPrefix() {
        return wrapBrackets(createGradient(Text.translatable("composer.registry.prefix"), 0xffaa00, 0xffff55));
    }

    public enum CreditsType implements StringIdentifiable {
        CREDITS(true, false, "_credits"),
        POEM(false, true, "_poem"),
        BOTH(true, true, "_both");
        public static final com.mojang.serialization.Codec<CreditsType> CODEC = StringIdentifiable.createCodec(CreditsType::values);

        public final boolean credits;
        public final boolean poem;
        public final String suffix;

        CreditsType(boolean credits, boolean poem, String suffix) {
            this.credits = credits;
            this.poem = poem;
            this.suffix = suffix;
        }

        @Override
        public String asString() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static class CreditsTypeArgumentType extends EnumArgumentType<CreditsType> {
        public CreditsTypeArgumentType() {
            super(CreditsType.CODEC, CreditsType::values);
        }

        public static final CreditsTypeArgumentType INSTANCE = new CreditsTypeArgumentType();

        //~ if >=26.4 'CreditsTypeArgumentType' -> 'com.mojang.brigadier.arguments.ArgumentType<CreditsType>'
        public static CreditsTypeArgumentType all() {
            //? if <=26.3
            return INSTANCE;

            //? if >=26.4
            //return INSTANCE.createArgumentType();
        }

        public static CreditsType get(CommandContext<ServerCommandSource> ctx, String name) {
            return ctx.getArgument(name, CreditsType.class);
        }

        //? if >=26.4 {
        /*@Override
        public Serializer<? extends EnumArgumentType<CreditsType>> getSerializer() {
            return ModArgumentTypes.CREDITS_TYPE;
        }
        *///? }
    }

}
