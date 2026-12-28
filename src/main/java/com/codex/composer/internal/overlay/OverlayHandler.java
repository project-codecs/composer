package com.codex.composer.internal.overlay;

import com.codex.composer.api.v1.util.misc.PacketSerializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.ApiStatus;
import com.codex.composer.api.v1.overlay.OverlayManager;
import com.codex.composer.api.v1.overlay.impl.Overlay;

//? if >=1.21
import net.minecraft.client.render.RenderTickCounter;

import static com.codex.composer.api.v1.registry.ComposerRegistries.OVERLAY_SERIALIZERS;
import static com.codex.composer.api.v1.registry.ComposerRegistryKeys.OVERLAY_SERIALIZERS_KEY;

@ApiStatus.Internal
public class OverlayHandler {
    @ApiStatus.Internal
    public static void tick(MinecraftClient ignored) {
        OverlayManager man = OverlayManager.getInstance();

        man.getVisible().forEach(Overlay::tick);
        man.getVisible().removeIf(Overlay::shouldRemove);

        Overlay next;
        while ((next = man.getQueue().peek()) != null && man.getVisible().stream().noneMatch(next::blockedBy)) {
            man.getVisible().add(man.getQueue().poll());
        }
    }

    @ApiStatus.Internal
    public static void render(DrawContext context/*? if <=1.20.6 {*//*, float f*//*? } elif <=26.3 {*/, RenderTickCounter f/*? }*/) {
        OverlayManager man = OverlayManager.getInstance();
        //~ if >=26.4 'context, f' -> 'context, context.getRenderTickCounter()'
        man.getVisible().forEach(overlay -> overlay.render(context, f));
    }

    public static Overlay readFromPacket(PacketByteBuf buf) {
        return serializer(buf.readIdentifier()).read(buf);
    }

    @SuppressWarnings("unchecked")
    public static void writeToPacket(PacketByteBuf buf, Overlay inst) {
        Identifier id = inst.getId();
        buf.writeIdentifier(id);
        ((PacketSerializer<Overlay>) serializer(id)).write(inst, buf);
    }

    private static PacketSerializer<? extends Overlay> serializer(Identifier id) {
        return OVERLAY_SERIALIZERS.getOrThrow(RegistryKey.of(OVERLAY_SERIALIZERS_KEY, id))/*? if >=1.21.3 { */.value()/*? }*/;
    }
}
