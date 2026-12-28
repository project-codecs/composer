package com.codex.composer.api.v1.util.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;

//? if <=26.3 {
import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.serialize.ArgumentSerializer;
import net.minecraft.network.PacketByteBuf;
//? } else {
/*import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import com.codex.composer.internal.registry.ModArgumentTypes;
*///? }

//? if >=26.4 {
/*import com.mojang.serialization.Codec;
import net.minecraft.command.RegistrySource;
import net.minecraft.command.argument.Argument;
import net.minecraft.command.suggestion.SuggestionSource;
*///? }

//~ if >=26.4 'ArgumentType<' -> 'Argument.Free<'
public class ColorArgumentType implements ArgumentType<Integer> {
    private static final char[] HEX_DIGITS = "0123456789ABCDEF".toCharArray();
    private final boolean includeAlpha;

    protected ColorArgumentType(boolean includeAlpha) {
        this.includeAlpha = includeAlpha;
    }

    //~ if >=26.4 'ColorArgumentType' -> 'com.mojang.brigadier.arguments.ArgumentType<Integer>'
    public static ColorArgumentType rgb() {
        //? if <=26.3
        return new ColorArgumentType(false);

        //? if >=26.4
        //return new ColorArgumentType(false).createArgumentType();
    }

    //~ if >=26.4 'ColorArgumentType' -> 'com.mojang.brigadier.arguments.ArgumentType<Integer>'
    public static ColorArgumentType rgba() {
        //? if <=26.3
        return new ColorArgumentType(true);

        //? if >=26.4
        //return new ColorArgumentType(true).createArgumentType();
    }

    @Override
    public Integer parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        if (!reader.canRead() || reader.peek() != '#') throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherParseException().create("Color must start with #");
        reader.skip();

        StringBuilder hex = new StringBuilder();
        while (reader.canRead() && hex.length() < 8 && isHex(reader.peek())) {
            hex.append(reader.read());
        }

        boolean valid = hex.length() == 6 || (includeAlpha && hex.length() == 8);
        if (!valid) throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherParseException().create("Color must be in #RRGGBB or #RRGGBBAA format");

        return (int) Long.parseLong(hex.toString(), 16);
    }

    private boolean isHex(char c) {
        return (c >= '0' && c <= '9') ||
                (c >= 'a' && c <= 'f') ||
                (c >= 'A' && c <= 'F');
    }

    @Override
    //? if <=26.3 {
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
    //? } else {
    /*public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionSource> context, SuggestionsBuilder builder) {
    *///? }
        String remaining = builder.getRemaining();

        if (!remaining.startsWith("#")) {
            builder.suggest("#");
            return builder.buildFuture();
        }

        int length = remaining.length() - 1;
        if (length >= (includeAlpha ? 8 : 6)) return builder.buildFuture();

        for (char c : HEX_DIGITS) {
            builder.suggest(remaining + c);
        }

        return builder.buildFuture();
    }

    //? if <=26.3 {
    public enum Serializer implements ArgumentSerializer<ColorArgumentType, Serializer.Properties> {
        INSTANCE;

        @Override
        public void writePacket(Properties properties, PacketByteBuf buf) {
            buf.writeBoolean(properties.includeAlpha);
        }

        @Override
        public Properties fromPacket(PacketByteBuf buf) {
            return new Properties(buf.readBoolean());
        }

        @Override
        public void writeJson(Properties properties, JsonObject json) {
            json.addProperty("include_alpha", properties.includeAlpha);
        }

        @Override
        public Properties getArgumentTypeProperties(ColorArgumentType argumentType) {
            return new Properties(argumentType.includeAlpha);
        }

        public static class Properties implements ArgumentTypeProperties<ColorArgumentType> {
            private final boolean includeAlpha;

            public Properties(boolean includeAlpha) {
                this.includeAlpha = includeAlpha;
            }

            @Override
            public ColorArgumentType createType(CommandRegistryAccess registryAccess) {
                return new ColorArgumentType(includeAlpha);
            }

            @Override
            public ArgumentSerializer<ColorArgumentType, ?> getSerializer() {
                return Serializer.INSTANCE;
            }
        }
    }
    //?} else {
    /*public static final Argument.Serializer<ColorArgumentType> SERIALIZER = new Serializer<>(
            Codec.BOOL.optionalFieldOf("includeAlpha", false).xmap(ColorArgumentType::new, ColorArgumentType::includeAlpha),
            PacketCodec.tuple(PacketCodecs.BOOLEAN, ColorArgumentType::includeAlpha, ColorArgumentType::new)
    );

    @Override
    public Serializer<? extends Argument.Free<Integer>> getSerializer() {
        return ModArgumentTypes.COLOR;
    }

    public boolean includeAlpha() {
        return includeAlpha;
    }
    *///? }
}
