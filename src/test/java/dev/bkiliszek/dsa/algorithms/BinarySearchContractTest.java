package dev.bkiliszek.dsa.algorithms;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Shared contract for <b>every</b> binary-search implementation. Subclass it and bind
 * {@link #search(int[], int)} to one variant; the whole suite then runs against that variant.
 * Adding a new implementation = a ~3-line subclass (see {@link BinarySearchTest}).
 *
 * <p>Contract under test: returns the index of an element equal to {@code target}, or {@code -1}
 * if absent (including an empty array); assumes ascending-sorted input.
 *
 * <p>A test checks the <b>promise</b> of the contract, not how a given implementation happens to
 * behave. That drives two non-obvious choices:
 * <ul>
 *   <li><b>Duplicates</b> are asserted <i>weakly</i> ({@code a[result] == target}), because the
 *       contract promises <i>an</i> index, not <i>which</i> one.</li>
 *   <li>A class-level {@link Timeout} turns the "value in a gap" case into an
 *       <b>infinite-loop detector</b>: a {@code low = mid} bug (instead of {@code low = mid + 1})
 *       hangs forever, so the build fails red instead of stalling.</li>
 * </ul>
 *
 * <p><b>Deliberately NOT asserted</b> (observations/demos, not contract): unsorted input (result
 * is undefined), {@code null} array (unspecified), mid overflow (unreachable in a unit test — needs
 * ~2 billion elements; write the safe form instead), and performance (that lives in the benchmark).
 */
@Timeout(5) // seconds — guards against infinite loops (off-by-one in the loop bounds)
abstract class BinarySearchContractTest {

    /** The implementation under test. Each subclass binds this to a single variant. */
    protected abstract int search(int[] sortedAsc, int target);

    private final int[] oddLength = {1, 3, 5, 7, 9, 11, 13}; // length 7
    private final int[] evenLength = {2, 4, 6, 8, 10, 12};   // length 6
    private final int[] missing = {1, 3, 5, 7, 9, 11, 13};

    // built once for all subclasses: 0, 2, 4, ... ; element at index i holds value 2*i
    private static final int N = 1_000_000;
    private static final int[] LARGE = IntStream.range(0, N).map(i -> i * 2).toArray();

    // ── array size edge cases ──

    @Test
    @DisplayName("empty array -> -1")
    void emptyArray() {
        assertThat(search(new int[] {}, 42)).isEqualTo(-1);
    }

    @Test
    @DisplayName("single element, found -> index 0")
    void singleElementFound() {
        assertThat(search(new int[] {42}, 42)).isEqualTo(0);
    }

    @Test
    @DisplayName("single element, not found -> -1")
    void singleElementNotFound() {
        assertThat(search(new int[] {42}, 7)).isEqualTo(-1);
    }

    @Test
    @DisplayName("two elements -> both found at their indices")
    void twoElements() {
        int[] a = {3, 9};
        assertThat(search(a, 3)).isEqualTo(0);
        assertThat(search(a, 9)).isEqualTo(1);
        assertThat(search(a, 5)).isEqualTo(-1);
    }

    // ── element position within the array ──

    @Test
    @DisplayName("element at the start -> index 0")
    void atStart() {
        assertThat(search(oddLength, 1)).isEqualTo(0);
    }

    @Test
    @DisplayName("element at the end -> last index")
    void atEnd() {
        assertThat(search(oddLength, 13)).isEqualTo(oddLength.length - 1);
    }

    @Test
    @DisplayName("element in the middle -> correct index")
    void inTheMiddle() {
        assertThat(search(oddLength, 7)).isEqualTo(3);
    }

    @ParameterizedTest(name = "element {0} found at the correct index (odd-length array)")
    @ValueSource(ints = {1, 3, 5, 7, 9, 11, 13})
    void everyElementFoundOddLength(int target) {
        int idx = search(oddLength, target);
        assertThat(idx).isNotNegative();
        assertThat(oddLength[idx]).isEqualTo(target);
    }

    @Test
    @DisplayName("even-length array -> mid rounding handled (every element found at its index)")
    void evenLengthArray() {
        for (int i = 0; i < evenLength.length; i++) {
            assertThat(search(evenLength, evenLength[i])).isEqualTo(i);
        }
        assertThat(search(evenLength, 7)).isEqualTo(-1); // odd value, absent
    }

    // ── missing element ──

    @Test
    @DisplayName("value smaller than all -> -1")
    void smallerThanMin() {
        assertThat(search(missing, 0)).isEqualTo(-1);
    }

    @Test
    @DisplayName("value larger than all -> -1")
    void largerThanMax() {
        assertThat(search(missing, 99)).isEqualTo(-1);
    }

    @Test
    @DisplayName("value in a gap between elements -> -1 (also an infinite-loop detector via @Timeout)")
    void inAGap() {
        assertThat(search(missing, 8)).isEqualTo(-1);
    }

    // ── duplicates — contract only promises *an* index, not which one (WEAK assertion) ──

    @Test
    @DisplayName("repeated target -> returned index points at the target")
    void repeatedTarget() {
        int[] a = {1, 2, 2, 2, 3};
        int idx = search(a, 2);
        assertThat(idx).isNotNegative();
        assertThat(a[idx]).isEqualTo(2);
    }

    @Test
    @DisplayName("all elements equal -> some valid index pointing at the target")
    void allEqual() {
        int[] a = {7, 7, 7, 7};
        int idx = search(a, 7);
        assertThat(idx).isNotNegative();
        assertThat(a[idx]).isEqualTo(7);
    }

    // ── large N (correctness at scale) ──

    @Test
    @DisplayName("first element of a large array")
    void largeFirst() {
        assertThat(search(LARGE, 0)).isEqualTo(0);
    }

    @Test
    @DisplayName("last element of a large array")
    void largeLast() {
        assertThat(search(LARGE, (N - 1) * 2)).isEqualTo(N - 1);
    }

    @Test
    @DisplayName("middle element of a large array")
    void largeMiddle() {
        int idx = N / 2;
        assertThat(search(LARGE, idx * 2)).isEqualTo(idx);
    }

    @Test
    @DisplayName("odd (absent) value in a large array -> -1")
    void largeAbsent() {
        assertThat(search(LARGE, 12345)).isEqualTo(-1); // odd -> not present
    }
}
