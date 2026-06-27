package dev.bkiliszek.dsa.algorithms;

import org.junit.jupiter.api.DisplayName;

/** The shared contract suite, bound to {@link BinarySearch#searchSafeShift} (JDK {@code >>>} trick). */
@DisplayName("BinarySearch.searchSafeShift (overflow-safe, >>>)")
class BinarySearchSafeShiftTest extends BinarySearchContractTest {

    @Override
    protected int search(int[] sortedAsc, int target) {
        return BinarySearch.searchSafeShift(sortedAsc, target);
    }
}
