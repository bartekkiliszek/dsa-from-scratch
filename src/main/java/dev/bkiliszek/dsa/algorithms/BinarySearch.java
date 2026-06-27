package dev.bkiliszek.dsa.algorithms;

/**
 * Binary search over an array sorted in ascending order.
 *
 * <p>CONTRACT (the tests are written against this):
 * <ul>
 *   <li>returns the <b>index</b> of the element equal to {@code target},</li>
 *   <li>returns <b>-1</b> when the element is absent (including an empty array),</li>
 *   <li>assumes {@code sortedAsc} is sorted ascending (precondition — the result is
 *       undefined for unsorted input).</li>
 * </ul>
 *
 * <p>TODO (Slot 6): implement {@link #search(int[], int)}.
 * Run {@code mvn test} — the tests are red; drive them to green.
 * Mind the gotchas from the [[Binary Search]] note: off-by-one
 * ({@code hi = mid} vs {@code mid - 1}, the loop condition) and
 * integer overflow when computing {@code mid}.
 */
public final class BinarySearch {

    private BinarySearch() {
        // utility class — no instances
    }

    /**
     * @param sortedAsc array sorted in ascending order (may be empty)
     * @param target    the value to look for
     * @return the index of the element equal to {@code target}, or {@code -1} if absent
     */
    public static int search(int[] sortedAsc, int target) {
        int low = 0;
        int high = sortedAsc.length - 1;

        while (low <= high) {
            int mid = (low + high) / 2;
            int guess = sortedAsc[mid];
            if (guess == target) {
                return mid;
            } else if (guess > target) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return -1;
    }
}
