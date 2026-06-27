package dev.bkiliszek.dsa.algorithms;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.IntStream;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

/**
 * Specification of binary search as tests (red until {@link BinarySearch#search}
 * is implemented). Contract: returns the index of an element equal to {@code target},
 * or {@code -1} if absent.
 *
 * <p>A test checks the <b>promise</b> of the contract, not how a given implementation
 * happens to behave. That principle drives two non-obvious choices below:
 * <ul>
 *   <li><b>Duplicates</b> are asserted <i>weakly</i> ({@code a[result] == target}), because
 *       the contract promises <i>an</i> index, not <i>which</i> one. Asserting a specific
 *       index would test this implementation's accident, not the contract.</li>
 *   <li>A class-level {@link Timeout} turns the "value in a gap" case into an
 *       <b>infinite-loop detector</b>: a {@code lo = mid} bug (instead of {@code lo = mid + 1})
 *       hangs forever, so without a timeout the build would stall instead of failing red.</li>
 * </ul>
 *
 * <p><b>Deliberately NOT asserted</b> (these are observations/demos, not contract — keep them
 * out of the assertion suite):
 * <ul>
 *   <li><b>Unsorted input</b> — the contract says the result is <i>undefined</i>. A test that
 *       asserts anything here would break on every legal implementation change. Explore it in a
 *       throwaway {@code main}/print, not here.</li>
 *   <li><b>null array</b> — unspecified by the contract (it only says "may be empty"). Don't
 *       silently assert; if you decide to extend the contract (e.g. throws NPE), add an explicit
 *       {@code assertThrows} test then.</li>
 *   <li><b>mid overflow</b> — known footgun ({@code (lo + hi) / 2} vs {@code lo + (hi - lo) / 2}),
 *       but unreachable in a unit test (needs ~2 billion elements). Write the safe form, don't test it.</li>
 *   <li><b>Performance (O(log n))</b> — step counts and linear-vs-binary comparisons are
 *       measurements, not assertions. They belong in a separate demo, not the contract suite.</li>
 * </ul>
 */
@DisplayName("BinarySearch")
@Timeout(5) // seconds — guards against infinite loops (off-by-one in the loop bounds)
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

        private final int[] oddLength = {1, 3, 5, 7, 9, 11, 13};   // length 7
        private final int[] evenLength = {2, 4, 6, 8, 10, 12};     // length 6

        @Test
        @DisplayName("element at the start -> index 0")
        void atStart() {
            assertThat(BinarySearch.search(oddLength, 1)).isEqualTo(0);
        }

        @Test
        @DisplayName("element at the end -> last index")
        void atEnd() {
            assertThat(BinarySearch.search(oddLength, 13)).isEqualTo(oddLength.length - 1);
        }

        @Test
        @DisplayName("element in the middle -> correct index")
        void inTheMiddle() {
            assertThat(BinarySearch.search(oddLength, 7)).isEqualTo(3);
        }

        @ParameterizedTest(name = "element {0} found at the correct index (odd-length array)")
        @ValueSource(ints = {1, 3, 5, 7, 9, 11, 13})
        void everyElementFoundOddLength(int target) {
            int idx = BinarySearch.search(oddLength, target);
            assertThat(idx).isNotNegative();
            assertThat(oddLength[idx]).isEqualTo(target);
        }

        @Test
        @DisplayName("even-length array -> mid rounding handled (every element found at its index)")
        void evenLengthArray() {
            for (int i = 0; i < evenLength.length; i++) {
                assertThat(BinarySearch.search(evenLength, evenLength[i])).isEqualTo(i);
            }
            assertThat(BinarySearch.search(evenLength, 7)).isEqualTo(-1); // odd value, absent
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
        @DisplayName("value in a gap between elements -> -1 (also an infinite-loop detector via @Timeout)")
        void inAGap() {
            assertThat(BinarySearch.search(a, 8)).isEqualTo(-1);
        }
    }

    @Nested
    @DisplayName("duplicates — contract only promises *an* index, not which one")
    class Duplicates {

        // WEAK assertion on purpose: the returned index must point at the target,
        // but we do NOT assert *which* of the equal elements is returned.
        // Asserting a specific index would test this implementation, not the contract.
        // (If you later want "first occurrence", that's a different algorithm — lower bound —
        //  and only then may you assert a specific index.)

        @Test
        @DisplayName("repeated target -> returned index points at the target")
        void repeatedTarget() {
            int[] a = {1, 2, 2, 2, 3};
            int idx = BinarySearch.search(a, 2);
            assertThat(idx).isNotNegative();
            assertThat(a[idx]).isEqualTo(2);
        }

        @Test
        @DisplayName("all elements equal -> some valid index pointing at the target")
        void allEqual() {
            int[] a = {7, 7, 7, 7};
            int idx = BinarySearch.search(a, 7);
            assertThat(idx).isNotNegative();
            assertThat(a[idx]).isEqualTo(7);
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
