package dev.bkiliszek.dsa.algorithms;

import java.util.Arrays;

import static java.lang.System.arraycopy;

/**
 * Selection sort (Bhargava <i>Grokking Algorithms</i>, ch. 2) — the {@code O(n^2)} baseline sort.
 *
 * <p>The idea from the book: repeatedly scan the remaining elements, find the smallest, and append
 * it to the result. Doing that {@code n} times, over a shrinking remainder, is {@code n + (n-1) +
 * ... + 1}, i.e. {@code O(n^2)}. It is the naive sort you write before you meet the divide-and-conquer
 * ones (quicksort, merge sort) later in the book.
 *
 * <p>CONTRACT (the tests are written against this):
 * <ul>
 *   <li>returns a <b>new</b> array holding the same elements as {@code input}, in <b>ascending</b>
 *       order (same multiset — every value, with the same multiplicity, is preserved),</li>
 *   <li>does <b>not mutate</b> {@code input} (Bhargava's version builds a fresh array — keep that
 *       property; the tests assert the input is untouched),</li>
 *   <li>an empty array returns an empty array; a single element returns a copy of it.</li>
 * </ul>
 *
 * <p>TODO (Slot 6 / Bhargava ch. 2): implement {@link #sort(int[])}.
 * Run {@code mvn test} — {@link SelectionSortTest} is red; drive it to green.
 * The shape from the book: an outer loop that runs {@code n} times, and an inner
 * "find the index of the smallest remaining element" scan. Watch the two gotchas the tests
 * probe for — an <b>off-by-one</b> in the inner scan bounds, and accidentally <b>mutating the
 * input</b> instead of building a new array.
 *
 * <p>Two things deliberately left as observations for the notes, not asserted by the tests:
 * <ul>
 *   <li><b>Stability.</b> Selection sort is <i>not</i> stable — equal keys can swap relative order.
 *       Harmless for {@code int}s (you cannot tell two equal ints apart), which is exactly why the
 *       tests do not — and cannot — check it here.</li>
 *   <li><b>In-place vs new array.</b> The classic in-place variant swaps within one array (O(1)
 *       extra space); Bhargava's teaching variant builds a new one (O(n) extra). This class picks
 *       the new-array contract on purpose — revisit the trade-off when you meet it again.</li>
 * </ul>
 */
public final class SelectionSort {

    private SelectionSort() {
        // utility class — no instances
    }

    /**
     * @param input the array to sort (not mutated; may be empty)
     * @return a new array with the same elements as {@code input}, sorted ascending
     */
    public static int[] sort(int[] input) {
        int[] sortedCopy = Arrays.copyOf(input, input.length);

        for (int sortedPrefixEnd = 0; sortedPrefixEnd < sortedCopy.length; sortedPrefixEnd++) {
            int smallestIndex = findSmallestIndexFrom(sortedCopy, sortedPrefixEnd);
            swap(sortedCopy, sortedPrefixEnd, smallestIndex);
        }

        return sortedCopy;
    }

    private static int findSmallestIndexFrom(int[] array, int startIndex) {
        int smallestIndex = startIndex;
        for (int i = startIndex + 1; i < array.length; i++) {
            if (array[i] < array[smallestIndex]) {
                smallestIndex = i;
            }
        }
        return smallestIndex;
    }

    private static void swap(int[] array, int leftIndex, int rightIndex) {
        int temp = array[leftIndex];
        array[leftIndex] = array[rightIndex];
        array[rightIndex] = temp;
    }
}
