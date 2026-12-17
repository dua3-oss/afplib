package com.dua3.afp.lib.base;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * A structured field, triplet, repeating group, or AFP document.
 */
public abstract class AfpObject {
    @Nullable ContainmentList<?> container;

    /**
     * Returns the containing object, or null for a detached object.
     */
    public final @Nullable AfpObject parent() {
        return container == null ? null : container.owner();
    }

    /**
     * Returns the current scalar attributes in model order.
     */
    public final Map<String, @Nullable Object> attributes() {
        Map<String, @Nullable Object> attributes = new LinkedHashMap<>();
        collectAttributes(attributes);
        return Collections.unmodifiableMap(attributes);
    }

    /**
     * Returns a snapshot of the immediate children in model order.
     */
    public final List<AfpObject> contents() {
        return childLists().stream().<AfpObject>flatMap(List::stream).toList();
    }

    /**
     * Copies the object, including its children and mutable byte arrays.
     */
    public final AfpObject deepCopy() {
        AfpObject copy = newInstance();
        copyInto(copy);
        return copy;
    }

    /**
     * Compares model types, attribute values, and ordered child lists.
     */
    public final boolean sameContent(@Nullable AfpObject other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        var otherAttributes = other.attributes();
        for (var attribute : attributes().entrySet()) {
            if (!Objects.deepEquals(attribute.getValue(), otherAttributes.get(attribute.getKey()))) {
                return false;
            }
        }

        var children = childLists();
        var otherChildren = other.childLists();
        for (int group = 0; group < children.size(); group++) {
            var left = children.get(group);
            var right = otherChildren.get(group);
            if (left.size() != right.size()) {
                return false;
            }
            for (int index = 0; index < left.size(); index++) {
                if (!left.get(index).sameContent(right.get(index))) {
                    return false;
                }
            }
        }
        return true;
    }

    private List<List<? extends AfpObject>> childLists() {
        List<List<? extends AfpObject>> children = new ArrayList<>();
        collectChildLists(children);
        return children;
    }

    protected void collectAttributes(Map<String, @Nullable Object> attributes) {
    }

    protected void collectChildLists(List<List<? extends AfpObject>> children) {
    }

    protected abstract AfpObject newInstance();

    protected void copyInto(AfpObject target) {
    }

    protected final <T extends AfpObject> List<T> containmentList() {
        return new ContainmentList<>(this);
    }

    @SuppressWarnings("unchecked")
    protected static <T extends AfpObject> void copyChildren(List<T> source, List<T> target) {
        for (T child : source) {
            // A model object's factory always produces the same concrete type.
            target.add((T) child.deepCopy());
        }
    }
}
