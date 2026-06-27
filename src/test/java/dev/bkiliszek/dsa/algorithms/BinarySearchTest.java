package dev.bkiliszek.dsa.algorithms;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Specification of binary search as tests (red until {@link BinarySearch#search}
 * is implemented). Contract: returns the element's index, or -1 if absent.
 */
@DisplayName("BinarySearch")
class BinarySearchTest {

    @Nested
    @DisplayName("array size edge cases")
    class ArraySize {

        @Test
        @DisplayName("empty array -> -1")
        void emptyArray() {
            assertThat(BinarySearch.search(new int[] {}, 42)).isEqualTo(-1);
        }

        @Test
        @DisplayName("single element, found -> index 0")
        void singleElementFound() {
            assertThat(BinarySearch.search(new int[] {42}, 42)).isEqualTo(0);
        }

        @Test
        @DisplayName("single element, not found -> -1")
        void singleElementNotFound() {
            assertThat(BinarySearch.search(new int[] {42}, 7)).isEqualTo(-1);
        }

        @Test
        @DisplayName("two elements -> both found at their indices")
        void twoElements() {
            int[] a = {3, 9};
            assertThat(BinarySearch.search(a, 3)).isEqualTo(0);
            assertThat(BinarySearch.search(a, 9)).isEqualTo(1);
            assertThat(BinarySearch.search(a, 5)).isEqualTo(-1);
        }
    }

    @Nested
    @DisplayName("element position within the array")
    class Position {

        private final int[] a = {1, 3, 5, 7, 9, 11, 13}; // indices 0..6

        @Test
        @DisplayName("element at the start -> index 0")
        void atStart() {
            assertThat(BinarySearch.search(a, 1)).isEqualTo(0);
        }

        @Test
        @DisplayName("element at the end -> last index")
        void atEnd() {
            assertThat(BinarySearch.search(a, 13)).isEqualTo(a.length - 1);
        }

        @Test
        @DisplayName("element in the middle -> correct index")
        void inTheMiddle() {
            assertThat(BinarySearch.search(a, 7)).isEqualTo(3);
        }

        @ParameterizedTest(name = "element {0} found at the correct index")
        @ValueSource(ints = {1, 3, 5, 7, 9, 11, 13})
        void everyElementFound(int target) {
            int idx = BinarySearch.search(a, target);
            assertThat(idx).isNotNegative();
            assertThat(a[idx]).isEqualTo(target);
        }
    }

    @Nested
    @DisplayName("missing element")
    class Missing {

        private final int[] a = {1, 3, 5, 7, 9, 11, 13};

        @Test
        @DisplayName("value smaller than all -> -1")
        void smallerThanMin() {
            assertThat(BinarySearch.search(a, 0)).isEqualTo(-1);
        }

        @Test
        @DisplayName("value larger than all -> -1")
        void largerThanMax() {
            assertThat(BinarySearch.search(a, 99)).isEqualTo(-1);
        }

        @Test
        @DisplayName("value in a gap between elements -> -1")
        void inAGap() {
            assertThat(BinarySearch.search(a, 8)).isEqualTo(-1);
        }
    }

    @Nested
    @DisplayName("large N (performance and correctness at scale)")
    class LargeN {

        // 0, 2, 4, ... — 1_000_000 even numbers; element at index i holds value 2*i
        private static final int N = 1_000_000;
        private final int[] a = IntStream.range(0, N).map(i -> i * 2).toArray();

        @Test
        @DisplayName("first element of a large array")
        void first() {
            assertThat(BinarySearch.search(a, 0)).isEqualTo(0);
        }

        @Test
        @DisplayName("last element of a large array")
        void last() {
            assertThat(BinarySearch.search(a, (N - 1) * 2)).isEqualTo(N - 1);
        }

        @Test
        @DisplayName("middle element of a large array")
        void middle() {
            int idx = N / 2;
            assertThat(BinarySearch.search(a, idx * 2)).isEqualTo(idx);
        }

        @Test
        @DisplayName("odd (absent) value -> -1")
        void absent() {
            assertThat(BinarySearch.search(a, 12345)).isEqualTo(-1); // odd -> not present
        }
    }
}
