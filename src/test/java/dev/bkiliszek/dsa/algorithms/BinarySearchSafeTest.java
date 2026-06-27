package dev.bkiliszek.dsa.algorithms;

import org.junit.jupiter.api.DisplayName;

/** The shared contract suite, bound to {@link BinarySearch#searchSafe} (overflow-safe variant). */
@DisplayName("BinarySearch.searchSafe (overflow-safe)")
class BinarySearchSafeTest extends BinarySearchContractTest {

    @Override
    protected int search(int[] sortedAsc, int target) {
        return BinarySearch.searchSafe(sortedAsc, target);
    }
}
