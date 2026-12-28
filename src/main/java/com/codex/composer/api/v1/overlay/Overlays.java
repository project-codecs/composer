package com.codex.composer.api.v1.overlay;

import com.codex.composer.api.v1.networking.struct.PacketEndec;
import com.codex.composer.internal.networking.ModNetworking;
import com.codex.composer.internal.overlay.OverlayHandler;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.*;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import com.codex.composer.api.v1.overlay.impl.AnimatedOverlay;
import com.codex.composer.api.v1.overlay.impl.Overlay;
import com.codex.ambarella.api.v1.util.math.Vec2d;
import com.codex.composer.api.v1.util.misc.PacketSerializer;
import com.codex.composer.api.v1.util.render.Opacitator;
import com.codex.composer.internal.Composer;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

//? if >=1.21
import net.minecraft.client.render.RenderTickCounter;

//? if >=1.21.3
import net.minecraft.client.render.RenderLayer;

//? if >=1.21.6 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client./^? if >=26.2 { ^//^render^//^? } else { ^/gl/^? }^/.RenderPipelines;
*///? }

//? if 26.4 {
/*import com.mojang.blaze3d.textures.AbstractTexture;
import com.mojang.blaze3d.textures.GpuTexture;
import net.minecraft.client.gui.render.GuiLayer;
*///? }

public class Overlays {
    public static final PacketEndec<Overlay> ENDEC = PacketEndec.of(OverlayHandler::writeToPacket, OverlayHandler::readFromPacket);

    public static <T extends Overlay> void send(ServerPlayerEntity player, T overlay) {
        ServerPlayNetworking.send(player, ModNetworking.SHOW_OVERLAY.of(overlay));
    }

    public static void sendTextured(ServerPlayerEntity player, Identifier texture, Overlay.Anchor anchor, AnimatedOverlay.Animation animation, double scale, int duration) {
        send(player, new TextureOverlay(texture, anchor, animation,  scale, duration, false));
    }

    public static void sendTextured(ServerPlayerEntity player, Identifier texture, Overlay.Anchor anchor, AnimatedOverlay.Animation animation, int duration) {
        send(player, new TextureOverlay(texture, anchor, animation,  1, duration, false));
    }

    public static void sendTextured(ServerPlayerEntity player, Identifier texture, Overlay.Anchor anchor, AnimatedOverlay.Animation animation, double scale, int enter, int hold, int exit) {
        send(player, new TextureOverlay(texture, anchor, animation,  scale, enter, hold, exit, false));
    }

    public static void sendTextured(ServerPlayerEntity player, Identifier texture, Overlay.Anchor anchor, AnimatedOverlay.Animation animation, int enter, int hold, int exit) {
        send(player, new TextureOverlay(texture, anchor, animation,  1, enter, hold, exit, false));
    }

    public static void sendText(ServerPlayerEntity player, Overlay.Anchor anchor, AnimatedOverlay.Animation animation, String text, int color, double scale, boolean shadow, int enter, int hold, int exit) {
        send(player, new TextOverlay(anchor, animation,  text, color, scale, shadow, enter, hold, exit));
    }

    public static void sendText(ServerPlayerEntity player, Overlay.Anchor anchor, AnimatedOverlay.Animation animation, String text, int color, boolean shadow, int enter, int hold, int exit) {
        send(player, new TextOverlay(anchor, animation,  text, color, 1, shadow, enter, hold, exit));
    }

    public static void sendText(ServerPlayerEntity player, Overlay.Anchor anchor, AnimatedOverlay.Animation animation, String text, int color, double scale, boolean shadow, int duration) {
        send(player, new TextOverlay(anchor, animation,  text, color, scale, shadow, duration));
    }

    public static void sendText(ServerPlayerEntity player, Overlay.Anchor anchor, AnimatedOverlay.Animation animation, String text, int color, boolean shadow, int duration) {
        send(player, new TextOverlay(anchor, animation,  text, color, 1, shadow, duration));
    }

    public static class TextureOverlay extends AnimatedOverlay {
        private static final Identifier ID = Composer.identify("textured");
        private final Identifier texture;
        private final Double scale;
        private Vec2d size;
        private boolean removed = false;
        private final boolean shouldLoadTextures;

        private TextureOverlay(Identifier texture, Anchor anchor, Animation animation, double scale, int duration, boolean shouldLoadTextures) {
            super(anchor, animation, duration);
            this.texture = texture;
            this.scale = scale;
            this.shouldLoadTextures = shouldLoadTextures;
            init();
        }

        private TextureOverlay(Identifier texture, Anchor anchor, Animation animation, double scale, int enter, int hold, int exit, boolean shouldLoadTextures) {
            super(anchor, animation, enter, hold, exit);
            this.texture = texture;
            this.scale = scale;
            this.shouldLoadTextures = shouldLoadTextures;
            init();
        }

        private void remove() {
            this.removed = true;
        }

        @Override
        protected boolean lateInit() {
            return true;
        }

        @Override
        protected void init() {
            if (!shouldLoadTextures) return;

            //? if <=1.21.4 {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null) return;

            AbstractTexture tex = client.getTextureManager().getTexture(texture);
            if (tex == null) {
                client.player.sendMessage(Text.literal("§cInvalid texture for overlay: " + texture), false);
                remove();
                return;
            }

            Vec2d shape;
            try {
                shape = loadSize(tex);
            } catch (Exception e) {
                client.player.sendMessage(Text.literal("§cFailed to load overlay texture: " + texture), false);
                remove();
                return;
            }

            size = shape.mul(scale);
            if (size == null) remove();
            //? } else {
            /*size = new Vec2d(0, 0);
            *///? }
        }

        @Override
        protected void render(DrawContext context,/*? if <=1.20.6 {*//*float*//*? } else {*/RenderTickCounter/*? }*/ f, int x, int y) {
            //? if <=1.21.4 {
            if (size == null) {
                remove();
                return;
            }
            //? } else {
            /*if (size.x == 0 && size.y == 0) {
                MinecraftClient client = MinecraftClient.getInstance();
                if (client.player == null) return;

                AbstractTexture tex = client.getTextureManager().getTexture(texture);
                if (tex == null) {
                    client.player.sendMessage(Text.literal("§cInvalid texture for overlay: " + texture)/^? if legacy {^/, false/^? }^/);
                    remove();
                    return;
                }

                Vec2d shape;
                try {
                    shape = loadSize(tex);
                } catch (Exception e) {
                    client.player.sendMessage(Text.literal("§cFailed to load overlay texture: " + texture)/^? if legacy {^/, false/^? }^/);
                    remove();
                    return;
                }

                size = shape.mul(scale);
                if (size == null) remove();
            }
            *///? }

            Opacitator.drawWithOpacity(
                    getOpacity(f),
                    //? if <=1.20.6 {
                    /*(ignored, ignored1) -> context.drawTexture(
                            texture,
                            x, y,
                            0, 0,
                            size.x(), size.y(),
                            size.x(), size.y()
                    )
                    *///? } else if <=1.21 {
                    /*(alpha, ignored) -> context.drawTexturedQuad(
                            texture,
                            x, x + getSize().x(),
                            y, y + getSize().y(),
                            100,
                            0f, 1f,
                            0f, 1f,
                            1f, 1f, 1f, alpha
                    )
                    *///? } else {
                    (ignored, alpha) -> context.drawTexturedQuad(
                            /*? if <=1.21.5 {*/RenderLayer::getGuiTextured,/*? } elif <=26.3 { *//*RenderPipelines.GUI,*//*? } else {*//*GuiLayer.TEXTURED,*//*?} */
                            texture,
                            x, x + getSize().x(),
                            y, y + getSize().y(),
                            0f, 1f,
                            0f, 1f,
                            (alpha << 24) | 0x00FFFFFF
                    )
                    //? }
            );
        }

        @Override
        protected Vec2d getPadding() {
            return new Vec2d(10, 10);
        }

        @Override
        protected Vec2d getSize() {
            return size;
        }

        @Contract("null -> fail")
        private @NotNull Vec2d loadSize(AbstractTexture tex) throws Exception {
            //? if <=26.3 {
            if (tex instanceof NativeImageBackedTexture nat) {
                NativeImage image = nat.getImage();
                if (image == null) {
                    throw new Exception("NativeImageBackedTexture image is null");
                }
                return new Vec2d(image.getWidth(), image.getHeight());
            }

            if (tex instanceof ResourceTexture res) {
                //? if <=1.21.3 {
                /*ResourceTexture.TextureData data = res.loadTextureData(MinecraftClient.getInstance().getResourceManager());

                if (data == null || data.image == null) {
                    throw new Exception("ResourceTexture failed to load TextureData");
                }

                return new Vec2d(data.image.getWidth(), data.image.getHeight());
                *///? } else {
                TextureContents contents = res.loadContents(MinecraftClient.getInstance().getResourceManager());

                if (contents == null || contents.image() == null) {
                    throw new Exception("ResourceTexture failed to load TextureContents");
                }

                return new Vec2d(contents.image().getWidth(), contents.image().getHeight());
                //? }
            }

            throw new Exception("Unsupported AbstractTexture type: " + tex.getClass().getName());
            //?} else {
            /*GpuTexture gpu = tex.textureView().getTexture();
            return new Vec2d(gpu.getWidth(0), gpu.getHeight(0));
            *///? }
        }

        @Override
        public boolean shouldRemove() {
            return super.shouldRemove() || removed;
        }

        @Override
        public Identifier getId() {
            return ID;
        }

        public static class Serializer implements PacketSerializer<TextureOverlay> {
            @Override
            public void write(TextureOverlay object, PacketByteBuf buf) {
                buf.writeIdentifier(object.texture);
                buf.writeEnumConstant(object.anchor);
                buf.writeDouble(object.scale);
                object.writeAnimation(buf);
            }

            @Override
            public TextureOverlay read(PacketByteBuf buf) {
                return new TextureOverlay(
                        buf.readIdentifier(),
                        buf.readEnumConstant(Anchor.class),
                        null,
                        buf.readDouble(),
                        3,
                        true
                ).readAnimation(buf);
            }
        }
    }

    public static class TextOverlay extends AnimatedOverlay {
        private static final Identifier ID = Composer.identify("text");
        private final String text;
        private final int color;
        private final double scale;
        private final boolean shadow;

        private TextOverlay(Anchor anchor, Animation animation, String text, int color, double scale, boolean shadow, int duration) {
            super(anchor, animation, duration);
            this.text = text;
            this.color = color;
            this.scale = scale;
            this.shadow = shadow;
        }

        private TextOverlay(Anchor anchor, Animation animation, String text, int color, double scale, boolean shadow, int enter, int hold, int exit) {
            super(anchor, animation, enter, hold, exit);
            this.text = text;
            this.color = color;
            this.scale = scale;
            this.shadow = shadow;
        }

        @Override
        protected void render(DrawContext context, /*? if <=1.20.6 {*//*float*//*? } else {*/RenderTickCounter/*? }*/ f, int x, int y) {
            TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
            float opacity = getOpacity(f);
            Opacitator.drawWithOpacity(opacity, false, (ignored, alpha) -> context.drawText(textRenderer, text, x, y, (alpha << 24) | color, shadow));
        }

        @Override
        protected Vec2d getPadding() {
            return new Vec2d(10, 10);
        }

        @Override
        protected Vec2d getSize() {
            TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
            return new Vec2d(textRenderer.getWidth(text), textRenderer.getWrappedLinesHeight(Text.literal(text), Integer.MAX_VALUE));
        }

        @Override
        public Identifier getId() {
            return ID;
        }

        public static class Serializer implements PacketSerializer<TextOverlay> {
            @Override
            public void write(TextOverlay object, PacketByteBuf buf) {
                buf.writeEnumConstant(object.anchor);
                buf.writeString(object.text);
                buf.writeInt(object.color);
                buf.writeDouble(object.scale);
                buf.writeBoolean(object.shadow);
                object.writeAnimation(buf);
            }

            @Override
            public TextOverlay read(PacketByteBuf buf) {
                return new TextOverlay(
                        buf.readEnumConstant(Anchor.class),
                        null,
                        buf.readString(),
                        buf.readInt(),
                        buf.readDouble(),
                        buf.readBoolean(),
                        3
                ).readAnimation(buf);
            }
        }
    }
}
