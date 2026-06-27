package dev.bkiliszek.dsa.algorithms;

import org.junit.jupiter.api.DisplayName;

/** The shared contract suite, bound to {@link BinarySearch#search} (primary iterative variant). */
@DisplayName("BinarySearch.search (iterative)")
class BinarySearchTest extends BinarySearchContractTest {

    @Override
    protected int search(int[] sortedAsc, int target) {
        return BinarySearch.search(sortedAsc, target);
    }
}
