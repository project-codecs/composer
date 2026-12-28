package com.codex.composer.api.v1.datagen.util;

import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.*;
import java.util.function.Supplier;

public class AutomaticModelTargets<T> {
    private final Registry<T> registry;
    private final Set<String> namespaces = new LinkedHashSet<>();
    private final List<Supplier<? extends Iterable<? extends T>>> sources = new ArrayList<>();
    private final Set<T> exclusions = new HashSet<>();

    public AutomaticModelTargets(Registry<T> registry) {
        this.registry = registry;
    }

    public void addNamespace(String namespace) {
        namespaces.add(Objects.requireNonNull(namespace));
    }

    public void addSource(Supplier<? extends Iterable<? extends T>> source) {
        sources.add(Objects.requireNonNull(source));
    }

    public void exclude(Collection<? extends T> entries) {
        exclusions.addAll(entries);
    }

    public Set<T> exclusions() {
        return Collections.unmodifiableSet(exclusions);
    }

    public static <T> Set<T> collectAll(Collection<AutomaticModelTargets<T>> targets) {
        Set<T> result = new LinkedHashSet<>();
        for (AutomaticModelTargets<T> target : targets) result.addAll(target.collect());
        for (AutomaticModelTargets<T> target : targets) result.removeAll(target.exclusions);
        return result;
    }

    public Set<T> collect() {
        Set<T> result = new LinkedHashSet<>();

        if (!namespaces.isEmpty()) {
            for (T entry : registry) {
                Identifier id = registry.getId(entry);
                if (id != null && namespaces.contains(id.getNamespace())) result.add(entry);
            }
        }

        for (Supplier<? extends Iterable<? extends T>> source : sources) {
            for (T entry : source.get()) result.add(Objects.requireNonNull(entry, "Automatic model target must not be null"));
        }

        result.removeAll(exclusions);
        return result;
    }
}
