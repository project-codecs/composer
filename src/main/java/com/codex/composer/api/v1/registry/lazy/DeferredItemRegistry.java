package com.codex.composer.api.v1.registry.lazy;

import com.codex.composer.api.v0.registry.lazy.AbstractItemRegisterable;
import com.codex.composer.api.v1.registry.util.ComposedBlockFamily;
import com.codex.composer.api.v2.registry.lazy.struct.ComposedItemFamily;
import net.minecraft.block.Block;
import net.minecraft.data.family.BlockFamily;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

//? legacy {
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
//? } else
//import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

//? if >=1.20.6
import net.minecraft.registry.RegistryKeys;

@ApiStatus.Obsolete
@Deprecated(since = "5.5", forRemoval = true)
public class DeferredItemRegistry extends EmptyDeferredRegistry implements AbstractItemRegisterable {
    private final RegistryKey<ItemGroup> itemGroupKey;
    private final List<Item> registeredItems = new ArrayList<>();

    public DeferredItemRegistry(String modId, RegistryKey<ItemGroup> itemGroupKey) {
        super(modId);
        this.itemGroupKey = itemGroupKey;
    }

    public Item register(String name) {
        return register(name, Item::new, new Item.Settings(), true);
    }

    @Override
    @ApiStatus.Internal
    public BlockItem registerBlock(Block block, String name) {
        return register(block, name);
    }

    public Item register(String name, UnaryOperator<Item.Settings> settingsBuilder) {
        return register(name, Item::new, settingsBuilder.apply(new Item.Settings()), true);
    }

    public Item register(String name, UnaryOperator<Item.Settings> settingsBuilder, boolean addToGroup) {
        return register(name, Item::new, settingsBuilder.apply(new Item.Settings()), addToGroup);
    }

    public <I extends Item> I register(String name, Function<Item.Settings, I> provider) {
        return register(name, provider, new Item.Settings(), true);
    }

    public <I extends Item> I register(String name, Function<Item.Settings, I> provider, boolean addToGroup) {
        return register(name, provider, new Item.Settings(), addToGroup);
    }

    public <I extends Item> I register(String name, Function<Item.Settings, I> provider, UnaryOperator<Item.Settings> settingsBuilder) {
        return register(name, provider, settingsBuilder.apply(new Item.Settings()), true);
    }

    public <I extends Item> I register(String name, Function<Item.Settings, I> provider, UnaryOperator<Item.Settings> settingsBuilder, boolean addToGroup) {
        return register(name, provider, settingsBuilder.apply(new Item.Settings()), addToGroup);
    }

    public <I extends Item, S extends Item.Settings> I register(String name, Function<S, I> provider, S settings) {
        return register(name, provider, settings, true);
    }

    public <B extends Block> BlockItem register(B block, String name) {
        return register(block, name, new Item.Settings());
    }

    public <B extends Block> BlockItem register(B block, String name, boolean addToGroup) {
        return register(block, name, new Item.Settings(), addToGroup);
    }

    public <B extends Block> BlockItem register(B block, String name, UnaryOperator<Item.Settings> settingsBuilder) {
        return register(block, name, settingsBuilder, true);
    }

    public <B extends Block> BlockItem register(B block, String name, UnaryOperator<Item.Settings> settingsBuilder, boolean addToGroup) {
        Item.Settings settings = settingsBuilder.apply(new Item.Settings());
        return register(block, name, settings, addToGroup);
    }

    public <B extends Block, S extends Item.Settings> BlockItem register(B block, String name, S settings) {
        return register(block, name, settings, true);
    }

    public <B extends Block, S extends Item.Settings> BlockItem register(B block, String name, S settings, boolean addToGroup) {
        return register(name, s -> new BlockItem(block, s), settings, addToGroup);
    }

    public ComposedItemFamily registerFamily(ComposedBlockFamily family) {
        return registerFamily(family, true);
    }

    public ComposedItemFamily registerFamily(ComposedBlockFamily family, boolean addToGroup) {
        family.locked();
        EnumMap<BlockFamily.Variant, BlockItem> map = new EnumMap<>(BlockFamily.Variant.class);
        BlockItem base = null;

        if (family.ownsBase()) {
            Identifier id = Registries.BLOCK.getId(family.getBase());
            if (!Objects.equals(id.getNamespace(), modId)) throw new IllegalStateException("Mismatched mod id!");
            base = register(family.getBase(), id.getPath(), addToGroup);
        }

        family.getVariants().stream().filter(Predicate.not(ComposedBlockFamily.DO_NOT_REGISTER_ITEM::contains)).forEach(variant -> {
            Identifier id = Registries.BLOCK.getId(family.get(variant));
            if (!Objects.equals(id.getNamespace(), modId)) throw new IllegalStateException("Mismatched mod id!");
            map.put(variant, register(family.get(variant), id.getPath(), addToGroup));
        });

        return family.bindItemFamily(ComposedItemFamily.of(family).bind(base, map));
    }

    /** @deprecated use {@link #registerFamily(ComposedBlockFamily, boolean)}, which returns a {@link ComposedItemFamily}. */
    @Deprecated(since = "5.3", forRemoval = true)
    public Function<BlockFamily.Variant, BlockItem> register(ComposedBlockFamily family, boolean addToGroup) {
        return family.bindItemMap(registerFamily(family, addToGroup).asFunction());
    }

    /** @deprecated use {@link #registerFamily(ComposedBlockFamily)}. */
    @Deprecated(since = "5.3", forRemoval = true)
    public Function<BlockFamily.Variant, BlockItem> register(ComposedBlockFamily family) {
        return register(family, true);
    }

    //? if >=1.21.3
    @SuppressWarnings("unchecked")
    private <I extends Item, S extends Item.Settings> I register(String name, @NotNull Function<? super S, I> provider, @NotNull S settings, boolean addToGroup) {
        Identifier id = id(name);

        S finalSettings = settings;
        //? if >=1.21.3
        finalSettings = (S) finalSettings.registryKey(RegistryKey.of(RegistryKeys.ITEM, id));

        I item = provider.apply(finalSettings);
        I registered = Registry.register(Registries.ITEM, id, item);

        if (addToGroup) registeredItems.add(registered);
        return registered;
    }

    public void finalizeRegistration() {
        if (itemGroupKey != null) {
            /*? if legacy {*/ItemGroupEvents.modifyEntriesEvent/*? } else {*//*CreativeModeTabEvents.modifyOutputEvent*//*? }*/(itemGroupKey)
                    .register(entries -> registeredItems.forEach(item -> entries.add(item.getDefaultStack())));
        }
    }
}
