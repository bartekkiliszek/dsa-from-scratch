package dev.bkiliszek.dsa.algorithms;

/**
 * Linear (sequential) search — the {@code O(n)} baseline used to contrast against
 * {@link BinarySearch}. Scans element by element; works on any array (sorted or not).
 *
 * <p>Same contract as {@link BinarySearch}: returns the index of an element equal to
 * {@code target}, or {@code -1} if absent. This one is provided as the comparison
 * baseline (it is not the Slot 6 implementation exercise).
 */
public final class LinearSearch {

    private LinearSearch() {
        // utility class — no instances
    }

    /**
     * @param array  array to scan (does not need to be sorted)
     * @param target the value to look for
     * @return the index of the first element equal to {@code target}, or {@code -1} if absent
     */
    public static int search(int[] array, int target) {
        for (int i = 0; i < array.length; i++) {
            if (array[i] == target) {
                return i;
            }
        }
        return -1;
    }
}
