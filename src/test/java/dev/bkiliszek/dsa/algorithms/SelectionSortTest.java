package dev.bkiliszek.dsa.algorithms;

import org.junit.jupiter.api.DisplayName;

/** The shared sort contract, bound to {@link SelectionSort#sort}. */
@DisplayName("SelectionSort.sort")
class SelectionSortTest extends SortContractTest {

    @Override
    protected int[] sort(int[] input) {
        return SelectionSort.sort(input);
    }
}
