package dev.bkiliszek.dsa.algorithms;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Random;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Shared contract for <b>every</b> array sort. Subclass it and bind {@link #sort(int[])} to one
 * implementation; the whole suite then runs against that implementation. Adding a new sort
 * (quicksort, merge sort, ...) = a ~3-line subclass (see {@link SelectionSortTest}).
 *
 * <p>Contract under test: returns a <b>new</b> array with the same elements as the input
 * (same multiset), in <b>ascending</b> order, without mutating the input.
 *
 * <p>A test checks the <b>promise</b> of the contract, not how a given implementation happens to
 * behave. That drives the choices here:
 * <ul>
 *   <li><b>Sorted output</b> is verified against {@link Arrays#sort(int[])} as an <i>oracle</i>:
 *       clone the input, sort the clone with the JDK, and require the implementation to match it
 *       element for element. That checks order <i>and</i> multiset in one assertion.</li>
 *   <li><b>Input not mutated</b> is asserted separately, because the contract promises a fresh
 *       array — a subtle bug is to sort the caller's array in place and return it.</li>
 *   <li>A class-level {@link Timeout} turns any accidental infinite loop (a mis-shrunk remainder)
 *       into a red build instead of a hang.</li>
 * </ul>
 *
 * <p><b>Deliberately NOT asserted</b> (observations for the notes, not contract): stability
 * (undetectable for {@code int}s), in-place vs extra-space (an implementation detail, not a
 * promise), {@code null} input (unspecified), and performance (that belongs in a benchmark, not a
 * unit test — selection sort's {@code O(n^2)} is a property to reason about, not to assert on).
 */
@Timeout(10) // seconds — guards against an accidental infinite loop in the sort
abstract class SortContractTest {

    /** The implementation under test. Each subclass binds this to a single sort. */
    protected abstract int[] sort(int[] input);

    /** Asserts {@code sort(input)} equals the JDK-sorted clone, and that {@code input} is untouched. */
    private void assertSorts(int[] input) {
        int[] before = input.clone();
        int[] expected = input.clone();
        Arrays.sort(expected);

        int[] result = sort(input);

        assertThat(result).as("ascending, same multiset").containsExactly(expected);
        assertThat(input).as("input must not be mutated").containsExactly(before);
    }

    // ── size edge cases ──

    @Test
    @DisplayName("empty array -> empty array")
    void empty() {
        assertThat(sort(new int[] {})).isEmpty();
    }

    @Test
    @DisplayName("single element -> unchanged (as a new array)")
    void single() {
        assertSorts(new int[] {42});
    }

    @Test
    @DisplayName("two elements, out of order -> swapped")
    void twoOutOfOrder() {
        assertSorts(new int[] {9, 3});
    }

    @Test
    @DisplayName("two elements, already ordered -> kept")
    void twoInOrder() {
        assertSorts(new int[] {3, 9});
    }

    // ── ordering shapes ──

    @Test
    @DisplayName("already sorted -> unchanged order")
    void alreadySorted() {
        assertSorts(new int[] {1, 2, 3, 4, 5, 6, 7});
    }

    @Test
    @DisplayName("reverse sorted -> fully reordered")
    void reverseSorted() {
        assertSorts(new int[] {7, 6, 5, 4, 3, 2, 1});
    }

    @Test
    @DisplayName("unsorted with a mix of values")
    void unsortedMix() {
        assertSorts(new int[] {5, 1, 4, 2, 8, 0, 3});
    }

    // ── value shapes ──

    @Test
    @DisplayName("duplicates preserved (same multiset, not deduped)")
    void duplicates() {
        assertSorts(new int[] {3, 1, 2, 3, 1, 3, 2});
    }

    @Test
    @DisplayName("all elements equal")
    void allEqual() {
        assertSorts(new int[] {7, 7, 7, 7, 7});
    }

    @Test
    @DisplayName("negatives and zero mixed with positives")
    void negatives() {
        assertSorts(new int[] {3, -1, 0, -7, 5, -7, 2});
    }

    @Test
    @DisplayName("extreme values (MIN/MAX) sort correctly")
    void extremes() {
        assertSorts(new int[] {0, Integer.MAX_VALUE, Integer.MIN_VALUE, -1, 1});
    }

    // ── property-based sweep against the JDK oracle ──

    @ParameterizedTest(name = "random array, seed {0} -> matches Arrays.sort")
    @ValueSource(longs = {1L, 2L, 3L, 42L, 1234L, 99999L})
    void randomMatchesOracle(long seed) {
        Random rnd = new Random(seed); // seeded -> reproducible failures
        int[] input = rnd.ints(200, -1_000, 1_000).toArray();
        assertSorts(input);
    }

    // ── correctness at (modest) scale — kept small on purpose: this is O(n^2) ──

    @Test
    @DisplayName("larger reverse-sorted array (worst-ish case) still sorts correctly")
    void largerReverseSorted() {
        int n = 5_000; // O(n^2) ~ 25M comparisons — plenty for correctness, still fast
        int[] input = IntStream.range(0, n).map(i -> n - i).toArray(); // n, n-1, ..., 1
        assertSorts(input);
    }
}
