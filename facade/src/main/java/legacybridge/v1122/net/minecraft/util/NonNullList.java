// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraft.util;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** A list that refuses nulls; a fixed-size one (withSize) resets to its fill value on clear(). */
public class NonNullList<E> extends java.util.AbstractList<E> {
    private final List<E> delegate;
    private final E defaultElement;

    /** create */
    public static <E> NonNullList<E> func_191196_a() { return new NonNullList<>(); }
    /** withSize */
    public static <E> NonNullList<E> func_191197_a(int size, E fill) {
        Objects.requireNonNull(fill);
        Object[] a = new Object[size];
        Arrays.fill(a, fill);
        return new NonNullList<>((List<E>) Arrays.asList(a), fill);
    }
    protected NonNullList() { this(new java.util.ArrayList<>(), null); }
    protected NonNullList(List<E> delegate, E defaultElement) { this.delegate = delegate; this.defaultElement = defaultElement; }

    public E get(int i) { return delegate.get(i); }
    public E set(int i, E e) { Objects.requireNonNull(e); return delegate.set(i, e); }
    public void add(int i, E e) { Objects.requireNonNull(e); delegate.add(i, e); }
    public E remove(int i) { return delegate.remove(i); }
    public int size() { return delegate.size(); }
    public void clear() {
        if (defaultElement == null) super.clear();
        else for (int i = 0; i < size(); i++) set(i, defaultElement);
    }
    /** from(defaultElement, elements...): a fixed-size list of those elements */
    public static NonNullList func_193580_a(Object fill, Object[] elements) {
        Objects.requireNonNull(fill);
        for (Object e : elements) Objects.requireNonNull(e);
        return new NonNullList<>(new java.util.ArrayList<>(Arrays.asList(elements)), fill);
    }
}
