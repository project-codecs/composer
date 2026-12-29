package com.codex.composer.api.v1.datagen;

import com.codex.composer.api.v1.datagen.util.AutomaticModelTargets;
import com.codex.composer.api.v1.registry.util.ComposedBlockFamily;
import com.codex.composer.api.v2.registry.lazy.struct.ComposedItemFamily;
import com.google.gson.JsonElement;
import net.minecraft.block.Block;
import net.minecraft.data.DataOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.DataWriter;

import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import net.minecraft.data.family.BlockFamily;
import net.minecraft.item.BlockItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

//? if <=1.21.3 {
/*import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.client.BlockStateModelGenerator;
import net.minecraft.data.client.BlockStateSupplier;
import net.minecraft.data.client.ItemModelGenerator;
import net.minecraft.item.Item;
import net.minecraft.data.client.Model;
import net.minecraft.data.client.Models;
import net.minecraft.util.Identifier;
import java.util.HashSet;
import java.util.Set;
*///? } else {
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.item.ItemAsset;
import net.minecraft.client.render.item.model.ItemModel;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;

import net.minecraft.client.data.*;
//? }

//? if >=1.21.5 {
/*import net.minecraft.client.render.model.json.BlockModelDefinition;
import com.google.common.collect.Maps;
*///? }

//? if <=1.21.3 {
/*public abstract class ComposerModelProvider implements DataProvider {
    private ItemModelGenerator itemModelGenerator;
    private final AutomaticModelTargets<Item> automaticItems = new AutomaticModelTargets<>(Registries.ITEM);
    private final AutomaticModelTargets<Block> automaticBlocks = new AutomaticModelTargets<>(Registries.BLOCK);
    private final DataOutput.PathResolver blockstatesPathResolver;
    private final DataOutput.PathResolver modelsPathResolver;

    public ComposerModelProvider(FabricDataOutput output) {
        this.blockstatesPathResolver = output.getResolver(DataOutput.OutputType.RESOURCE_PACK, "blockstates");
        this.modelsPathResolver = output.getResolver(DataOutput.OutputType.RESOURCE_PACK, "models");
    }

    public void generateBlocks(BlockStateModelGenerator generator) {};
    public void generateItems(ItemModelGenerator generator) {};

    protected final void enableAutomaticItemModels(String modId) {
        automaticItems.addNamespace(modId);
    }

    protected final void enableAutomaticItemModels(Supplier<? extends Iterable<? extends Item>> items) {
        automaticItems.addSource(items);
    }

    protected final void enableAutomaticBlockItemModels(Supplier<? extends Iterable<? extends Block>> blocks) {
        enableAutomaticItemModels(() -> StreamSupport.stream(blocks.get().spliterator(), false)
                .map(Block::asItem)
                .filter(item -> item instanceof BlockItem)
                .toList());
    }

    protected final void enableAutomaticBlockModels(String modId) {
        automaticBlocks.addNamespace(modId);
    }

    protected final void enableAutomaticBlockModels(Supplier<? extends Iterable<? extends Block>> blocks) {
        automaticBlocks.addSource(blocks);
    }

    protected final void excludeAutomaticItemModels(Item... items) {
        automaticItems.exclude(Arrays.asList(items));
    }

    protected final void excludeAutomaticBlockModels(Block... blocks) {
        automaticBlocks.exclude(Arrays.asList(blocks));
    }

    protected final void excludeAutomaticModels(Block... blocks) {
        excludeAutomaticBlockModels(blocks);
        for (Block block : blocks) {
            if (block.asItem() instanceof BlockItem item) excludeAutomaticItemModels(item);
        }
    }

    private static void registerAutomaticItem(ItemModelGenerator generator, Item item) {
        if (item instanceof BlockItem blockItem) {
            Identifier id = Registries.BLOCK.getId(blockItem.getBlock());
            generator.register(item, new Model(Optional.of(id.withPath("block/" + id.getPath())), Optional.empty()));
        } else generator.register(item, Models.GENERATED);
    }

    private static Identifier itemModelId(Item item) {
        Identifier id = Registries.ITEM.getId(item);
        return id.withPath("item/" + id.getPath());
    }

    public void blockItemModelFor(Item item, Block from) {
        Identifier id = Registries.BLOCK.getId(from);
        itemModelGenerator.register(item, new Model(Optional.ofNullable(id.withPath("block/" + id.getPath())), Optional.empty()));
    }

    public void blockItemModelFor(BlockItem blockItem) {
        if (blockItem == null) return;
        blockItemModelFor(blockItem, blockItem.getBlock());
    }

    public void cubeAllBlockFamily(BlockStateModelGenerator generator, ComposedBlockFamily family) {
        generator.registerCubeAllModelTexturePool(family.getBase()).family(family.getResult());
    }

    public void blockItemModelsFor(ComposedItemFamily itemFamily) {
        Stream.of(itemFamily.getBase(),
                itemFamily.chiseled(),
                itemFamily.cracked(),
                itemFamily.cut(),
                itemFamily.polished(),
                itemFamily.mosaic(),
                itemFamily.pressurePlate(),
                itemFamily.customFenceGate(),
                itemFamily.fenceGate()
        ).filter(Objects::nonNull).forEach(this::blockItemModelFor);
    }

    @Override
    public CompletableFuture<?> run(DataWriter writer) {
        return runTogether(List.of(this), List.of(writer));
    }

    public static CompletableFuture<?> runTogether(List<ComposerModelProvider> providers, List<? extends DataWriter> writers) {
        if (providers.size() != writers.size()) throw new IllegalArgumentException("Expected one writer per model provider");
        if (providers.isEmpty()) return CompletableFuture.completedFuture(null);

        List<Generation> explicit = new ArrayList<>();
        Set<Block> existingBlocks = new HashSet<>();
        Set<Identifier> existingModels = new HashSet<>();
        Set<Item> excludedByBlockGenerators = new HashSet<>();

        for (ComposerModelProvider provider : providers) {
            Generation generation = new Generation(Set.of());
            explicit.add(generation);
            provider.itemModelGenerator = generation.itemGenerator;
            try {
                provider.generateBlocks(generation.blockGenerator);
                generation.beginExplicitItems();
                provider.generateItems(generation.itemGenerator);
                generation.replaceableItemModels.clear();
            } finally {
                provider.itemModelGenerator = null;
            }

            existingBlocks.addAll(generation.blockStates.keySet());
            existingModels.addAll(generation.models.keySet());
            excludedByBlockGenerators.addAll(generation.excludedByBlockGenerator);
        }

        Set<Identifier> reservedModels = new HashSet<>(existingModels);
        for (AutomaticModelTargets<Item> targets : providers.stream().map(p -> p.automaticItems).toList()) {
            for (Item item : targets.exclusions()) reservedModels.add(itemModelId(item));
        }

        Generation fallback = new Generation(reservedModels);
        for (Block block : AutomaticModelTargets.collectAll(providers.stream().map(p -> p.automaticBlocks).toList())) {
            if (!existingBlocks.contains(block) && !fallback.blockStates.containsKey(block)) fallback.blockGenerator.registerSimpleCubeAll(block);
        }

        for (Item item : AutomaticModelTargets.collectAll(providers.stream().map(p -> p.automaticItems).toList())) {
            Identifier id = itemModelId(item);
            if (excludedByBlockGenerators.contains(item) || fallback.excludedByBlockGenerator.contains(item) || existingModels.contains(id) || fallback.models.containsKey(id)) continue;
            registerAutomaticItem(fallback.itemGenerator, item);
        }

        List<CompletableFuture<?>> futures = new ArrayList<>();
        for (int i = 0; i < providers.size(); i++) futures.add(explicit.get(i).write(providers.get(i), writers.get(i)));
        futures.add(fallback.write(providers.get(0), writers.get(0)));
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private static final class Generation {
        private final Map<Block, BlockStateSupplier> blockStates = new HashMap<>();
        private final Map<Identifier, Supplier<JsonElement>> models = new HashMap<>();
        private final Set<Identifier> replaceableItemModels = new HashSet<>();
        private final Set<Item> excludedByBlockGenerator = new HashSet<>();
        private final BlockStateModelGenerator blockGenerator;
        private final ItemModelGenerator itemGenerator;

        Generation(Set<Identifier> externalModels) {
            Consumer<BlockStateSupplier> blockConsumer = supplier -> {
                Block block = supplier.getBlock();
                if (blockStates.putIfAbsent(block, supplier) != null) throw new IllegalStateException("Duplicate blockstate definition for " + block);
            };

            BiConsumer<Identifier, Supplier<JsonElement>> modelConsumer = (id, supplier) -> {
                if (externalModels.contains(id)) return;
                if (models.containsKey(id) && !replaceableItemModels.remove(id)) throw new IllegalStateException("Duplicate model definition for " + id);
                models.put(id, supplier);
            };

            blockGenerator = new BlockStateModelGenerator(blockConsumer, modelConsumer, excludedByBlockGenerator::add);
            itemGenerator = new ItemModelGenerator(modelConsumer);
        }

        void beginExplicitItems() {
            models.keySet().stream().filter(id -> id.getPath().startsWith("item/")).forEach(replaceableItemModels::add);
        }

        CompletableFuture<?> write(ComposerModelProvider provider, DataWriter writer) {
            return CompletableFuture.allOf(
                    provider.writeJsons(writer, blockStates, b -> provider.blockstatesPathResolver.resolveJson(b.getRegistryEntry().registryKey().getValue())),
                    provider.writeJsons(writer, models, provider.modelsPathResolver::resolveJson)
            );
        }
    }

    @Override
    public String getName() {
        return "Models";
    }

    private <T> CompletableFuture<?> writeJsons(DataWriter writer, Map<T, ? extends Supplier<JsonElement>> map, Function<T, Path> pathGetter) {
        return CompletableFuture.allOf(map.entrySet().stream()
                .map(entry -> DataProvider.writeToPath(writer, entry.getValue().get(), pathGetter.apply(entry.getKey())))
                .toArray(CompletableFuture[]::new));
    }
}
*///?} else {
@SuppressWarnings("deprecation")
@Environment(EnvType.CLIENT)
public abstract class ComposerModelProvider implements DataProvider {
    private ItemModelGenerator itemModelGenerator;
    private final AutomaticModelTargets<Item> automaticItems = new AutomaticModelTargets<>(Registries.ITEM);
    private final AutomaticModelTargets<Block> automaticBlocks = new AutomaticModelTargets<>(Registries.BLOCK);
    private final DataOutput.PathResolver blockstatesPathResolver;
    private final DataOutput.PathResolver itemsPathResolver;
    private final DataOutput.PathResolver modelsPathResolver;

    public ComposerModelProvider(DataOutput output) {
        this.blockstatesPathResolver = output.getResolver(DataOutput.OutputType.RESOURCE_PACK, "blockstates");
        this.itemsPathResolver = output.getResolver(DataOutput.OutputType.RESOURCE_PACK, "items");
        this.modelsPathResolver = output.getResolver(DataOutput.OutputType.RESOURCE_PACK, "models");
    }

    public void generateBlocks(BlockStateModelGenerator generator) {};
    public void generateItems(ItemModelGenerator generator) {};

    protected final void enableAutomaticItemModels(String modId) {
        automaticItems.addNamespace(modId);
    }

    protected final void enableAutomaticItemModels(Supplier<? extends Iterable<? extends Item>> items) {
        automaticItems.addSource(items);
    }

    protected final void enableAutomaticBlockItemModels(Supplier<? extends Iterable<? extends Block>> blocks) {
        enableAutomaticItemModels(() -> StreamSupport.stream(blocks.get().spliterator(), false)
                .map(Block::asItem)
                .filter(item -> item instanceof BlockItem)
                .toList());
    }

    protected final void enableAutomaticBlockModels(String modId) {
        automaticBlocks.addNamespace(modId);
    }

    protected final void enableAutomaticBlockModels(Supplier<? extends Iterable<? extends Block>> blocks) {
        automaticBlocks.addSource(blocks);
    }

    protected final void excludeAutomaticItemModels(Item... items) {
        automaticItems.exclude(Arrays.asList(items));
    }

    protected final void excludeAutomaticBlockModels(Block... blocks) {
        automaticBlocks.exclude(Arrays.asList(blocks));
    }

    protected final void excludeAutomaticModels(Block... blocks) {
        excludeAutomaticBlockModels(blocks);
        for (Block block : blocks) {
            if (block.asItem() instanceof BlockItem item) excludeAutomaticItemModels(item);
        }
    }

    private static void registerAutomaticItem(ItemModelGenerator generator, Item item) {
        if (item instanceof BlockItem blockItem) {
            Identifier id = Registries.BLOCK.getId(blockItem.getBlock());
            generator.register(item, new Model(Optional.of(id.withPath("block/" + id.getPath())), Optional.empty()));
        } else generator.register(item, Models.GENERATED);
    }

    private static Identifier itemModelId(Item item) {
        Identifier id = Registries.ITEM.getId(item);
        return id.withPath("item/" + id.getPath());
    }

    public void blockItemModelFor(Item item, Block from) {
        Identifier id = Registries.BLOCK.getId(from);
        itemModelGenerator.register(item, new Model(Optional.of(id.withPath("block/" + id.getPath())), Optional.empty()));
    }

    public void blockItemModelFor(BlockItem blockItem) {
        if (blockItem == null) return;
        blockItemModelFor(blockItem, blockItem.getBlock());
    }

    public void cubeAllBlockFamily(BlockStateModelGenerator generator, ComposedBlockFamily family) {
        generator.registerCubeAllModelTexturePool(family.getBase()).family(family.getResult());
    }

    public void blockItemModelsFor(ComposedItemFamily itemFamily) {
        Stream.of(itemFamily.getBase(),
                itemFamily.chiseled(),
                itemFamily.cracked(),
                itemFamily.cut(),
                itemFamily.polished(),
                itemFamily.mosaic(),
                itemFamily.pressurePlate(),
                itemFamily.customFenceGate(),
                itemFamily.fenceGate()
        ).filter(Objects::nonNull).forEach(this::blockItemModelFor);
    }

    @Override
    public CompletableFuture<?> run(DataWriter writer) {
        return runTogether(List.of(this), List.of(writer));
    }

    public static CompletableFuture<?> runTogether(List<ComposerModelProvider> providers, List<? extends DataWriter> writers) {
        if (providers.size() != writers.size()) throw new IllegalArgumentException("Expected one writer per model provider");
        if (providers.isEmpty()) return CompletableFuture.completedFuture(null);

        List<Generation> explicit = new ArrayList<>();
        Set<Block> existingBlocks = new HashSet<>();
        Set<Identifier> existingModels = new HashSet<>();
        Set<Item> existingAssets = new HashSet<>();

        for (ComposerModelProvider provider : providers) {
            Generation generation = new Generation(Set.of(), Set.of());
            explicit.add(generation);

            provider.itemModelGenerator = generation.itemGenerator;
            try {
                provider.generateBlocks(generation.blockGenerator);
                generation.modelSuppliers.beginExplicitItems();
                generation.itemAssets.beginExplicitItems();
                provider.generateItems(generation.itemGenerator);
                generation.modelSuppliers.endExplicitItems();
                generation.itemAssets.endExplicitItems();
            } finally {
                provider.itemModelGenerator = null;
            }

            existingBlocks.addAll(generation.blockStateSuppliers.blockStateSuppliers.keySet());
            existingModels.addAll(generation.modelSuppliers.modelSuppliers.keySet());
            existingAssets.addAll(generation.itemAssets.itemAssets.keySet());
            existingAssets.addAll(generation.itemAssets.aliases.keySet());
        }

        Set<Identifier> reservedModels = new HashSet<>(existingModels);
        Set<Item> reservedAssets = new HashSet<>(existingAssets);
        for (AutomaticModelTargets<Item> targets : providers.stream().map(p -> p.automaticItems).toList()) {
            for (Item item : targets.exclusions()) {
                reservedModels.add(itemModelId(item));
                reservedAssets.add(item);
            }
        }

        Generation fallback = new Generation(reservedModels, reservedAssets);
        for (Block block : AutomaticModelTargets.collectAll(providers.stream().map(p -> p.automaticBlocks).toList())) {
            if (!existingBlocks.contains(block) && !fallback.blockStateSuppliers.blockStateSuppliers.containsKey(block)) fallback.blockGenerator.registerSimpleCubeAll(block);
        }

        for (Item item : AutomaticModelTargets.collectAll(providers.stream().map(p -> p.automaticItems).toList())) {
            if (fallback.itemAssets.contains(item)) continue;
            Identifier id = itemModelId(item);
            if (fallback.modelSuppliers.contains(id)) {
                //? if >=1.21.11 {
                /*fallback.itemAssets.accept(item, ItemModels.basic(id), ItemAsset.Properties.DEFAULT);
                 *///? } else {
                fallback.itemAssets.accept(item, ItemModels.basic(id));
                //? }
            } else registerAutomaticItem(fallback.itemGenerator, item);
        }

        ItemAssets globalAssets = new ItemAssets();
        for (Generation generation : explicit) globalAssets.include(generation.itemAssets);
        globalAssets.include(fallback.itemAssets);
        for (Generation generation : explicit) generation.itemAssets.resolveAliasesFrom(globalAssets);
        fallback.itemAssets.resolveAliasesFrom(globalAssets);

        List<CompletableFuture<?>> futures = new ArrayList<>();
        for (int i = 0; i < providers.size(); i++) futures.add(explicit.get(i).write(providers.get(i), writers.get(i)));
        futures.add(fallback.write(providers.get(0), writers.get(0)));
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private static final class Generation {
        private final BlockStateSuppliers blockStateSuppliers = new BlockStateSuppliers();
        private final ItemAssets itemAssets;
        private final ModelSuppliers modelSuppliers;
        private final BlockStateModelGenerator blockGenerator;
        private final ItemModelGenerator itemGenerator;

        Generation(Set<Identifier> externalModels, Set<Item> externalAssets) {
            this.modelSuppliers = new ModelSuppliers(externalModels);
            this.itemAssets = new ItemAssets(externalAssets);
            this.blockGenerator = new BlockStateModelGenerator(blockStateSuppliers, itemAssets, modelSuppliers);
            this.itemGenerator = new ItemModelGenerator(itemAssets, modelSuppliers);
        }

        CompletableFuture<?> write(ComposerModelProvider provider, DataWriter writer) {
            return CompletableFuture.allOf(
                    blockStateSuppliers.writeAllToPath(writer, provider.blockstatesPathResolver),
                    modelSuppliers.writeAllToPath(writer, provider.modelsPathResolver),
                    itemAssets.writeAllToPath(writer, provider.itemsPathResolver)
            );
        }
    }

    @Override
    public String getName() {
        return "Models";
    }

    @Environment(EnvType.CLIENT)
    public static class ModelSuppliers implements BiConsumer<Identifier, ModelSupplier> {
        private final Map<Identifier, ModelSupplier> modelSuppliers = new HashMap<>();
        private final Set<Identifier> replaceableItemModels = new HashSet<>();
        private final Set<Identifier> externalModels;

        ModelSuppliers() {
            this(Set.of());
        }

        ModelSuppliers(Set<Identifier> externalModels) {
            this.externalModels = externalModels;
        }

        public void accept(Identifier identifier, ModelSupplier modelSupplier) {
            if (externalModels.contains(identifier)) return;
            if (this.modelSuppliers.containsKey(identifier) && !replaceableItemModels.remove(identifier)) throw new IllegalStateException("Duplicate model definition for " + identifier);
            this.modelSuppliers.put(identifier, modelSupplier);
        }

        public boolean contains(Identifier id) {
            return externalModels.contains(id) || this.modelSuppliers.containsKey(id);
        }

        private void beginExplicitItems() {
            this.modelSuppliers.keySet().stream().filter(id -> id.getPath().startsWith("item/")).forEach(replaceableItemModels::add);
        }

        private void endExplicitItems() {
            replaceableItemModels.clear();
        }

        public CompletableFuture<?> writeAllToPath(DataWriter writer, DataOutput.PathResolver pathResolver) {
            Objects.requireNonNull(pathResolver);
            return ComposerModelProvider.writeAllToPath(writer, pathResolver::resolveJson, this.modelSuppliers);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class BlockStateSuppliers implements Consumer</*? if <=1.21.4 { */BlockStateSupplier/*? } else {*//*BlockModelDefinitionCreator*//*?}*/> {
        private final Map<Block, /*? if <=1.21.4 { */BlockStateSupplier/*? } else {*//*BlockModelDefinitionCreator*//*?}*/> blockStateSuppliers = new HashMap<>();

        BlockStateSuppliers() {
        }

        public void accept(/*? if <=1.21.4 { */BlockStateSupplier/*? } else {*//*BlockModelDefinitionCreator*//*?}*/ blockStateSupplier) {
            Block block = blockStateSupplier.getBlock();
            /*? if <=1.21.4 { */BlockStateSupplier/*? } else {*//*BlockModelDefinitionCreator*//*?}*/ blockStateSupplier2 = this.blockStateSuppliers.put(block, blockStateSupplier);
            if (blockStateSupplier2 != null) throw new IllegalStateException("Duplicate blockstate definition for " + block);
        }

        //? if <=1.21.4 {
        public CompletableFuture<?> writeAllToPath(DataWriter writer, DataOutput.PathResolver pathResolver) {
            return ComposerModelProvider.writeAllToPath(writer, (block) -> pathResolver.resolveJson(block.getRegistryEntry().registryKey().getValue()), this.blockStateSuppliers);
        }
        //? } else {
        /*public CompletableFuture<?> writeAllToPath(DataWriter dataWriter, DataOutput.PathResolver pathResolver) {
            Map<Block, BlockModelDefinition> map = Maps.transformValues(this.blockStateSuppliers, BlockModelDefinitionCreator::createBlockModelDefinition);
            Function<Block, Path> function = (block) -> pathResolver.resolveJson(block.getRegistryEntry().registryKey().getValue());
            return DataProvider.writeAllToPath(dataWriter, BlockModelDefinition.CODEC, function, map);
        }
        *///? }
    }

    @Environment(EnvType.CLIENT)
    public static class ItemAssets implements ItemModelOutput {
        private final Map<Item, ItemAsset> itemAssets = new HashMap<>();
        private final Map<Item, Item> aliases = new HashMap<>();
        private final Set<Item> replaceableItems = new HashSet<>();
        private final Set<Item> externalAssets;

        ItemAssets() {
            this(Set.of());
        }

        ItemAssets(Set<Item> externalAssets) {
            this.externalAssets = externalAssets;
        }

        //? if >=1.21.11 {
        /*public void accept(Item item, ItemModel.Unbaked model, ItemAsset.Properties properties) {
            this.accept(item, new ItemAsset(model, properties));
        }
        *///? } else {
        public void accept(Item item, ItemModel.Unbaked model) {
            this.accept(item, new ItemAsset(model, ItemAsset.Properties.DEFAULT));
        }
        //? }

        private void accept(Item item, ItemAsset asset) {
            if (externalAssets.contains(item)) return;
            claim(item);
            this.itemAssets.put(item, asset);
        }

        private void claim(Item item) {
            if (contains(item) && !replaceableItems.remove(item)) throw new IllegalStateException("Duplicate item model definition for " + item);
            itemAssets.remove(item);
            aliases.remove(item);
        }

        public boolean contains(Item item) {
            return externalAssets.contains(item) || itemAssets.containsKey(item) || aliases.containsKey(item);
        }

        private void beginExplicitItems() {
            replaceableItems.addAll(itemAssets.keySet());
            replaceableItems.addAll(aliases.keySet());
        }

        private void endExplicitItems() {
            replaceableItems.clear();
        }

        public void acceptAlias(Item base, Item alias) {
            if (externalAssets.contains(alias)) return;
            claim(alias);
            aliases.put(alias, base);
        }

        private ItemAsset resolveAlias(Item item, Set<Item> visiting) {
            ItemAsset existing = itemAssets.get(item);
            if (existing != null) return existing;

            Item base = aliases.get(item);
            if (base == null) throw new IllegalStateException("Missing item model for alias target " + item);
            if (!visiting.add(item)) throw new IllegalStateException("Cyclic item model alias for " + item);

            ItemAsset asset = resolveAlias(base, visiting);
            visiting.remove(item);
            itemAssets.put(item, asset);
            return asset;
        }

        private void include(ItemAssets source) {
            source.itemAssets.forEach(itemAssets::putIfAbsent);
            source.aliases.forEach(aliases::putIfAbsent);
        }

        private void resolveAliasesFrom(ItemAssets global) {
            for (Map.Entry<Item, Item> alias : aliases.entrySet()) {
                Set<Item> visiting = new HashSet<>();
                visiting.add(alias.getKey());
                if (alias.getKey() == alias.getValue()) throw new IllegalStateException("Cyclic item model alias for " + alias.getKey());
                itemAssets.put(alias.getKey(), global.resolveAlias(alias.getValue(), visiting));
            }
        }

        public CompletableFuture<?> writeAllToPath(DataWriter writer, DataOutput.PathResolver pathResolver) {
            for (Item alias : aliases.keySet()) resolveAlias(alias, new HashSet<>());
            return DataProvider.writeAllToPath(writer, ItemAsset.CODEC, (item) -> pathResolver.resolveJson(item.getRegistryEntry().registryKey().getValue()), this.itemAssets);
        }
    }

    protected static <T> CompletableFuture<?> writeAllToPath(DataWriter writer, Function<T, Path> pathResolver, Map<T, ? extends Supplier<JsonElement>> idsToValues) {
        return DataProvider.writeAllToPath(writer, Supplier::get, pathResolver, idsToValues);
    }
}
//?}