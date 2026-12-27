package legacybridge.v1122.net.minecraftforge.common.util;

/** Forge 1.12.2's shapeless matching: give each input its own test (a bipartite matching). */
public class RecipeMatcher {
    private RecipeMatcher() {}

    /** For each input, the index of the test it takes; null when the inputs can't all be matched one to one. */
    public static <T> int[] findMatches(java.util.List<T> inputs, java.util.List<? extends java.util.function.Predicate<T>> tests) {
        int n = inputs.size();
        if (n != tests.size()) return null;
        int[] testOf = new int[n], inputOf = new int[n];
        java.util.Arrays.fill(testOf, -1);
        java.util.Arrays.fill(inputOf, -1);
        for (int i = 0; i < n; i++)
            if (!assign(i, inputs, tests, testOf, inputOf, new boolean[n])) return null;
        return testOf;
    }

    /** Augmenting path (Kuhn's algorithm): a free test for input i, or one whose input can move elsewhere. */
    private static <T> boolean assign(int i, java.util.List<T> inputs, java.util.List<? extends java.util.function.Predicate<T>> tests, int[] testOf, int[] inputOf, boolean[] seen) {
        for (int t = 0; t < tests.size(); t++) {
            if (seen[t] || !tests.get(t).test(inputs.get(i))) continue;
            seen[t] = true;
            if (inputOf[t] < 0 || assign(inputOf[t], inputs, tests, testOf, inputOf, seen)) {
                inputOf[t] = i;
                testOf[i] = t;
                return true;
            }
        }
        return false;
    }
}
