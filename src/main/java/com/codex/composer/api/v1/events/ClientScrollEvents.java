package com.codex.composer.api.v1.events;

import com.codex.composer.internal.networking.ModNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public class ClientScrollEvents {
    public static final Event<ClientScrollAction> HIGH_PRIORITY = createEvent();
    public static final Event<ClientScrollAction> MEDIUM_PRIORITY = createEvent();
    public static final Event<ClientScrollAction> LOW_PRIORITY = createEvent();

    private static Event<ClientScrollAction> createEvent() {
        return EventFactory.createArrayBacked(ClientScrollAction.class, callbacks -> (client, world, player, scrollAmount) -> callActions(callbacks, client, world, player, scrollAmount));
    }

    @FunctionalInterface
    public interface ClientScrollAction {
        boolean onScroll(MinecraftClient client, @Nullable ClientWorld world, @Nullable ClientPlayerEntity player, double scrollAmount);

        default void sync(Identifier channel, double scrollAmount) {
            ClientPlayNetworking.send(ModNetworking.SCROLL_ACTION.of(channel, scrollAmount));
        }
    }

    public static abstract class ItemFilterClientScrollEvent implements ClientScrollAction {
        private final Hand hand;
        private final Item item;

        protected ItemFilterClientScrollEvent(Hand hand, Item item) {
            this.hand = hand;
            this.item = item;
        }

        protected ItemFilterClientScrollEvent(Item item) {
            this(Hand.MAIN_HAND, item);
        }

        @Override
        public boolean onScroll(MinecraftClient client, @Nullable ClientWorld world, @Nullable ClientPlayerEntity player, double scrollAmount) {
            if (player == null) return false;

            ItemStack stack = player.getStackInHand(hand);
            if (stack./*? if legacy {*/isOf/*? } else {*//*is*//*? }*/(item)) return onScroll(client, stack, world, player, scrollAmount);

            return false;
        }

        public abstract boolean onScroll(MinecraftClient client, ItemStack stack, @Nullable ClientWorld world, @Nullable ClientPlayerEntity player, double scrollAmount);
    }


    private static boolean callActions(ClientScrollAction[] callbacks, MinecraftClient client, @Nullable ClientWorld world, @Nullable ClientPlayerEntity player, double scrollAmount) {
        for (ClientScrollAction action : callbacks) if (action.onScroll(client, world, player, scrollAmount)) return true;
        return false;
    }
}
