package com.codex.composer.api.v1.datagen.automata;

import com.codex.composer.api.v1.datagen.ComposerModelProvider;
import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.gson.*;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.DataWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

@SuppressWarnings("UnusedReturnValue")
public class ComposerDataPack {
    private final FabricDataGenerator.Pack pack;
    private final MergeGroup group = new MergeGroup();

    private ComposerDataPack(FabricDataGenerator.Pack pack) {
        this.pack = pack;
    }

    public static ComposerDataPack of(FabricDataGenerator.Pack pack) {
        return new ComposerDataPack(pack);
    }

    public <T extends DataProvider> T addProvider(FabricDataGenerator.Pack.Factory<T> factory) {
        AtomicReference<T> created = new AtomicReference<>();
        pack.addProvider((FabricDataGenerator.Pack.Factory<DataProvider>) output -> {
            created.set(factory.create(output));
            return group.wrap(created.get());
        });
        return created.get();
    }

    public <T extends DataProvider> T addProvider(FabricDataGenerator.Pack.RegistryDependentFactory<T> factory) {
        AtomicReference<T> created = new AtomicReference<>();
        pack.addProvider((output, lookup) -> {
            created.set(factory.create(output, lookup));
            return group.wrap(created.get());
        });
        return created.get();
    }

    public ComposerDataPack oreSets() { return oreSets(true); }
    public ComposerDataPack oreSets(boolean blockTags) { OreSetDataProviders.generateFor(this, blockTags); return this; }

    public ComposerDataPack blockSets() { return blockSets(true); }
    public ComposerDataPack blockSets(boolean blockTags) { ComposedBlockSetDataProviders.generateFor(this, blockTags); return this; }

    private static final class MergeGroup {
        private static final Logger LOGGER = LoggerFactory.getLogger("Composer Datagen");
        private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

        private final List<DataProvider> delegates = new ArrayList<>();
        private final Map<String, Integer> nameCounts = new HashMap<>();
        private CompletableFuture<List<Map<Path, byte[]>>> plan;

        DataProvider wrap(DataProvider delegate) {
            int index = delegates.size();
            delegates.add(delegate);

            int count = nameCounts.merge(delegate.getName(), 1, Integer::sum);
            String name = count == 1 ? delegate.getName() : delegate.getName() + " #" + count;

            return new DataProvider() {
                @Override
                public CompletableFuture<?> run(DataWriter writer) {
                    return plan().thenAccept(files -> write(writer, files.get(index)));
                }

                @Override
                public String getName() {
                    return name;
                }
            };
        }

        private synchronized CompletableFuture<List<Map<Path, byte[]>>> plan() {
            if (plan == null) plan = generate();
            return plan;
        }

        private CompletableFuture<List<Map<Path, byte[]>>> generate() {
            List<Buffer> buffers = new ArrayList<>();
            List<CompletableFuture<?>> futures = new ArrayList<>();
            List<ComposerModelProvider> modelProviders = new ArrayList<>();
            List<Buffer> modelBuffers = new ArrayList<>();

            for (DataProvider delegate : delegates) {
                Buffer buffer = new Buffer();
                buffers.add(buffer);

                if (delegate instanceof ComposerModelProvider modelProvider) {
                    modelProviders.add(modelProvider);
                    modelBuffers.add(buffer);
                    continue;
                }

                futures.add(delegate.run(buffer).whenComplete((result, error) -> {
                    if (error != null) LOGGER.error("{} failed", delegate.getName(), error);
                    else LOGGER.info("{} generated {} files", delegate.getName(), buffer.files.size());
                }));
            }

            if (!modelProviders.isEmpty()) {
                futures.add(ComposerModelProvider.runTogether(modelProviders, modelBuffers)
                        .whenComplete((result, error) -> {
                            if (error != null) LOGGER.error("Model generation failed", error);
                            else for (int i = 0; i < modelProviders.size(); i++) {
                                LOGGER.info("{} generated {} files", modelProviders.get(i).getName(), modelBuffers.get(i).files.size());
                            }
                        }));
            }

            return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).thenApply(ignored -> assign(buffers));
        }

        private static List<Map<Path, byte[]>> assign(List<Buffer> buffers) {
            Map<Path, List<byte[]>> all = new TreeMap<>();
            Map<Path, Integer> owners = new HashMap<>();
            List<Map<Path, byte[]>> result = new ArrayList<>();

            for (int i = 0; i < buffers.size(); i++) {
                result.add(new TreeMap<>());
                for (Map.Entry<Path, List<byte[]>> e : buffers.get(i).files.entrySet()) {
                    all.computeIfAbsent(e.getKey(), k -> new ArrayList<>()).addAll(e.getValue());
                    owners.putIfAbsent(e.getKey(), i);
                }
            }

            all.forEach((path, blobs) -> result.get(owners.get(path)).put(path, merge(path, blobs)));
            return result;
        }

        private static void write(DataWriter writer, Map<Path, byte[]> files) {
            try {
                for (Map.Entry<Path, byte[]> e : files.entrySet()) writer.write(e.getKey(), e.getValue(), Hashing.sha1().hashBytes(e.getValue()));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        private static byte[] merge(Path path, List<byte[]> blobs) {
            String p = path.toString().replace('\\', '/');
            boolean json = p.endsWith(".json");
            boolean tag = json && p.contains("/tags/");

            if (!tag && blobs.size() == 1) return blobs.get(0);
            if (tag) return toBytes(mergeTags(blobs));

            byte[] first = blobs.get(0);
            if (!json) {
                for (byte[] b : blobs) if (!Arrays.equals(first, b)) throw new IllegalStateException("Conflicting non-JSON output at " + p);
                return first;
            }

            JsonElement result = parse(first);
            for (int i = 1; i < blobs.size(); i++) result = deepMerge(p, result, parse(blobs.get(i)));
            return toBytes(result);
        }

        private static JsonObject mergeTags(List<byte[]> blobs) {
            boolean replace = false;
            Map<String, JsonElement> values = new TreeMap<>();

            for (byte[] blob : blobs) {
                JsonObject tag = parse(blob).getAsJsonObject();
                if (tag.has("replace") && tag.get("replace").getAsBoolean()) replace = true;
                if (!tag.has("values")) continue;

                for (JsonElement entry : tag.getAsJsonArray("values")) {
                    String id = entry.isJsonPrimitive() ? entry.getAsString() : entry.getAsJsonObject().get("id").getAsString();
                    JsonElement existing = values.get(id);
                    if (existing == null || (existing.isJsonObject() && entry.isJsonPrimitive())) values.put(id, entry);
                }
            }

            JsonObject out = new JsonObject();
            out.addProperty("replace", replace);
            JsonArray array = new JsonArray();
            values.values().forEach(array::add);
            out.add("values", array);
            return out;
        }

        private static JsonElement deepMerge(String path, JsonElement a, JsonElement b) {
            if (a.equals(b)) return a;
            if (a.isJsonObject() && b.isJsonObject()) {
                JsonObject out = a.getAsJsonObject().deepCopy();
                for (Map.Entry<String, JsonElement> e : b.getAsJsonObject().entrySet()) {
                    JsonElement existing = out.get(e.getKey());
                    out.add(e.getKey(), existing == null ? e.getValue() : deepMerge(path + "#" + e.getKey(), existing, e.getValue()));
                }

                return out;
            }

            throw new IllegalStateException("Conflicting data generated for " + path);
        }

        private static JsonElement parse(byte[] bytes) {
            return JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8));
        }

        private static byte[] toBytes(JsonElement element) {
            return GSON.toJson(element).getBytes(StandardCharsets.UTF_8);
        }

        private static final class Buffer implements DataWriter {
            final Map<Path, List<byte[]>> files = new ConcurrentHashMap<>();

            @Override
            public void write(Path path, byte[] data, HashCode hashCode) {
                files.computeIfAbsent(path.normalize(), k -> Collections.synchronizedList(new ArrayList<>())).add(data);
            }
        }
    }
}
