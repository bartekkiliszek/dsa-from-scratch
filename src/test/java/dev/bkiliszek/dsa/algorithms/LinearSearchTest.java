package dev.bkiliszek.dsa.algorithms;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link LinearSearch} baseline. Kept small — it only needs to be
 * correct enough to be a trustworthy comparison baseline for the benchmark.
 */
@DisplayName("LinearSearch")
class LinearSearchTest {

    @Test
    @DisplayName("empty array -> -1")
    void emptyArray() {
        assertThat(LinearSearch.search(new int[] {}, 42)).isEqualTo(-1);
    }

    @Test
    @DisplayName("element found -> its index")
    void found() {
        assertThat(LinearSearch.search(new int[] {5, 10, 15}, 10)).isEqualTo(1);
    }

    @Test
    @DisplayName("first matching index on duplicates")
    void firstMatch() {
        assertThat(LinearSearch.search(new int[] {1, 2, 2, 2, 3}, 2)).isEqualTo(1);
    }

    @Test
    @DisplayName("absent value -> -1")
    void absent() {
        assertThat(LinearSearch.search(new int[] {5, 10, 15}, 7)).isEqualTo(-1);
    }

    @Test
    @DisplayName("works on unsorted input (unlike binary search)")
    void unsorted() {
        assertThat(LinearSearch.search(new int[] {3, 1, 2}, 1)).isEqualTo(1);
    }
}
