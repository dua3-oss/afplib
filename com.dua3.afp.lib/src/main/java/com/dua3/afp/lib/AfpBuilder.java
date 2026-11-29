package com.dua3.afp.lib;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import com.dua3.afp.lib.base.AfpObject;

/**
 * Builds an AFP model object with typed setters and child lists.
 */
public final class AfpBuilder<T extends AfpObject> {
    private final Supplier<T> factory;
    private final List<Consumer<T>> changes = new ArrayList<>();

    private AfpBuilder(Supplier<T> factory) {
        this.factory = factory;
    }

    public static <T extends AfpObject> AfpBuilder<T> of(Supplier<T> factory) {
        return new AfpBuilder<>(factory);
    }

    public <V extends @Nullable Object> AfpBuilder<T> with(BiConsumer<T, V> setter, V value) {
        changes.add(object -> setter.accept(object, value));
        return this;
    }

    public <M extends AfpObject> AfpBuilder<T> withMember(Function<T, List<M>> children, M member) {
        changes.add(object -> children.apply(object).add(member));
        return this;
    }

    public T build() {
        T object = factory.get();
        changes.forEach(change -> change.accept(object));
        return object;
    }
}
