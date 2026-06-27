package dev.bkiliszek.dsa.algorithms;

import org.junit.jupiter.api.DisplayName;

/** The shared contract suite, bound to {@link BinarySearch#searchRecursive} (recursive variant). */
@DisplayName("BinarySearch.searchRecursive (recursive)")
class BinarySearchRecursiveTest extends BinarySearchContractTest {

    @Override
    protected int search(int[] sortedAsc, int target) {
        return BinarySearch.searchRecursive(sortedAsc, target);
    }
}
