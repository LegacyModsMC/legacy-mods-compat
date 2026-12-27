// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraft.util;

/** A list that refuses nulls; a fixed-size one (withSize) resets to its fill value on clear(). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class NonNullList<E> extends java.util.AbstractList<E> {
    private final java.util.List<E> delegate;
    private final E defaultElement;

    /** create */
    public static <E> NonNullList<E> func_191196_a() { return new NonNullList<>(); }
    /** withSize */
    public static <E> NonNullList<E> func_191197_a(int size, E fill) {
        java.util.Objects.requireNonNull(fill);
        Object[] a = new Object[size];
        java.util.Arrays.fill(a, fill);
        return new NonNullList<>((java.util.List<E>) java.util.Arrays.asList(a), fill);
    }
    protected NonNullList() { this(new java.util.ArrayList<>(), null); }
    protected NonNullList(java.util.List<E> delegate, E defaultElement) { this.delegate = delegate; this.defaultElement = defaultElement; }

    public E get(int i) { return delegate.get(i); }
    public E set(int i, E e) { java.util.Objects.requireNonNull(e); return delegate.set(i, e); }
    public void add(int i, E e) { java.util.Objects.requireNonNull(e); delegate.add(i, e); }
    public E remove(int i) { return delegate.remove(i); }
    public int size() { return delegate.size(); }
    public void clear() {
        if (defaultElement == null) super.clear();
        else for (int i = 0; i < size(); i++) set(i, defaultElement);
    }
    // ---- added by tools/stubgen --merge
    /** from(defaultElement, elements...): a fixed-size list of those elements */
    public static legacybridge.v1122.net.minecraft.util.NonNullList func_193580_a(java.lang.Object fill, java.lang.Object[] elements) {
        java.util.Objects.requireNonNull(fill);
        for (Object e : elements) java.util.Objects.requireNonNull(e);
        return new NonNullList<>(new java.util.ArrayList<>(java.util.Arrays.asList(elements)), fill);
    }
}
