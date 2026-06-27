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

    /**
     * Overflow-safe variant — same contract as {@link #search(int[], int)}, but computes the
     * midpoint so that {@code low + high} can never overflow {@code int} (which would make
     * {@code mid} negative and blow up on near-2-billion-element arrays).
     */
    public static int searchSafe(int[] sortedAsc, int target) {
        int low = 0;
        int high = sortedAsc.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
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

    /**
     * Overflow-safe variant using the JDK trick: {@code (low + high) >>> 1}. The unsigned right
     * shift divides by two treating the sum's bits as unsigned, so even if {@code low + high}
     * overflows into a (signed) negative value, the midpoint still comes out correct — in one
     * branchless instruction. Same contract as {@link #search(int[], int)}; kept alongside
     * {@link #searchSafe(int[], int)} to compare the two overflow-safe approaches in the benchmark.
     */
    public static int searchSafeShift(int[] sortedAsc, int target) {
        int low = 0;
        int high = sortedAsc.length - 1;

        while (low <= high) {
            int mid = (low + high) >>> 1;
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

    /**
     * Recursive variant — same contract as {@link #search(int[], int)}. The public method is a thin
     * entry point; the real work is a private helper that carries the current {@code [low, high]}
     * window and recurses instead of looping.
     *
     * <p>Trade-off vs the iterative version: same O(log n) time, but O(log n) stack frames (one per
     * level) instead of O(1) memory. The JVM does not do tail-call optimization, so each level is a
     * real frame — fine here, since depth is only ~log2(n) (~31 even for 2 billion elements).
     */
    public static int searchRecursive(int[] sortedAsc, int target) {
        return searchRecursive(sortedAsc, target, 0, sortedAsc.length - 1);
    }

    private static int searchRecursive(int[] sortedAsc, int target, int low, int high) {
        if (low > high) {
            return -1; // base case: the window is empty -> not found
        }
        int mid = (low + high) >>> 1; // overflow-safe midpoint
        int guess = sortedAsc[mid];
        if (guess == target) {
            return mid;
        } else if (guess > target) {
            return searchRecursive(sortedAsc, target, low, mid - 1); // recurse into the left half
        } else {
            return searchRecursive(sortedAsc, target, mid + 1, high); // recurse into the right half
        }
    }
}
