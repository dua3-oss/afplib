package com.dua3.afp.lib.base;

import org.jspecify.annotations.Nullable;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.RandomAccess;

/**
 * An ordered list of distinct children. A child can belong to one list.
 */
final class ContainmentList<T extends AfpObject> extends AbstractList<T> implements RandomAccess {
    private final AfpObject owner;
    private final List<T> children = new ArrayList<>();

    ContainmentList(AfpObject owner) {
        this.owner = owner;
    }

    AfpObject owner() {
        return owner;
    }

    @Override
    public T get(int index) {
        return children.get(index);
    }

    @Override
    public int size() {
        return children.size();
    }

    @Override
    public boolean add(T child) {
        if (child != null && child.container == this) {
            return false;
        }
        add(size(), child);
        return true;
    }

    @Override
    public void add(int index, T child) {
        Objects.checkIndex(index, size() + 1);
        validateNewChild(child);
        insert(index, child);
    }

    private void insert(int index, T child) {
        detach(child);
        children.add(index, child);
        child.container = this;
        modCount++;
    }

    @Override
    public boolean addAll(Collection<? extends T> elements) {
        return addAll(size(), elements);
    }

    @Override
    public boolean addAll(int index, Collection<? extends T> elements) {
        Objects.checkIndex(index, size() + 1);
        List<T> incoming = List.copyOf(elements);
        var seen = Collections.newSetFromMap(new IdentityHashMap<T, Boolean>());
        for (T child : incoming) {
            validateNewChild(child);
            if (!seen.add(child)) {
                throw new IllegalArgumentException("The child occurs twice in the collection");
            }
        }
        for (T child : incoming) {
            insert(index++, child);
        }
        return !incoming.isEmpty();
    }

    @Override
    public T set(int index, T child) {
        T previous = get(index);
        if (previous != child) {
            validateNewChild(child);
            detach(child);
            children.set(index, child);
            previous.container = null;
            child.container = this;
        }
        return previous;
    }

    @Override
    public T remove(int index) {
        T child = children.remove(index);
        child.container = null;
        modCount++;
        return child;
    }

    @Override
    public void sort(@Nullable Comparator<? super T> comparator) {
        children.sort(comparator);
        modCount++;
    }

    private void validateNewChild(T child) {
        Objects.requireNonNull(child, "AFP child");
        if (child.container == this) {
            throw new IllegalArgumentException("The child already belongs to this list");
        }
        for (@Nullable AfpObject ancestor = owner; ancestor != null; ancestor = ancestor.parent()) {
            if (ancestor == child) {
                throw new IllegalArgumentException("Adding this child would create a containment cycle");
            }
        }
    }

    private static void detach(AfpObject child) {
        if (child.container != null) {
            var previous = child.container;
            for (int index = 0; index < previous.size(); index++) {
                if (previous.get(index) == child) {
                    previous.remove(index);
                    return;
                }
            }
            throw new IllegalStateException("The child is missing from its containing list");
        }
    }
}
