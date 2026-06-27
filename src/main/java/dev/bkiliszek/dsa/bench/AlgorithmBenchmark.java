package dev.bkiliszek.dsa.bench;

import dev.bkiliszek.dsa.algorithms.BinarySearch;
import dev.bkiliszek.dsa.algorithms.LinearSearch;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

/**
 * A didactic micro-benchmark that contrasts search algorithms on growing input sizes,
 * so you can <i>see</i> O(log n) vs O(n) instead of just reading about it.
 *
 * <p>It treats each algorithm as a <b>black box</b> (calls its {@code search} method), so it
 * does not depend on how {@link BinarySearch} is implemented.
 *
 * <p><b>Adding an implementation to compare:</b> register it in {@link #algorithms()} — one line
 * per algorithm. Anything matching {@code int f(int[], int)} plugs in as a method reference
 * (your own variants, a recursive version, {@link Arrays#binarySearch(int[], int)}, ...).
 *
 * <p>Two lessons it is built to reveal:
 * <ol>
 *   <li><b>Scaling.</b> Multiply the input size by 10 and linear search gets ~10x slower, while
 *       every O(log n) variant barely moves. That gap <i>is</i> O(n) vs O(log n).</li>
 *   <li><b>"Better complexity != always faster".</b> On tiny arrays linear search can win, and
 *       different O(log n) variants differ only by constants/overhead — which this table makes
 *       visible.</li>
 * </ol>
 *
 * <p>Method: each algorithm is warmed up (to let the JIT compile it), then run repeatedly for
 * ~50 ms; we report the best nanoseconds-per-call across a few rounds. This is a teaching tool,
 * not a rigorous benchmark — for publication-grade numbers use JMH. The measured case is the
 * <b>worst case</b> (an absent value larger than everything), which forces linear search to scan
 * the whole array and every binary variant to its full depth.
 *
 * <p>Run: {@code mvn -q compile exec:java}
 */
public final class AlgorithmBenchmark {

    /** A search over a sorted int array — lets us plug algorithms in as method references. */
    @FunctionalInterface
    interface IntSearch {
        int search(int[] sortedAsc, int target);
    }

    private record Algo(String name, IntSearch fn) {}

    // ────────────────────────────────────────────────────────────────────────────────────────
    //  REGISTER ALGORITHMS TO COMPARE HERE — add one line per implementation.
    //  Any method with signature `int f(int[] sortedAsc, int target)` works as a method ref, e.g.:
    //      new Algo("binary v2",        BinarySearchV2::search),
    //      new Algo("binary recursive", BinarySearch::searchRecursive),
    //  Note: Arrays.binarySearch returns a different sentinel for absent values
    //  (-(insertion point) - 1, not -1) — comparable by *time*, not by return value.
    // ────────────────────────────────────────────────────────────────────────────────────────
    private static List<Algo> algorithms() {
        return List.of(
                new Algo("linear", LinearSearch::search),
                new Algo("binary (mine)", BinarySearch::search),
                new Algo("binary (safe)", BinarySearch::searchSafe),
                new Algo("binary (safe >>>)", BinarySearch::searchSafeShift),
                new Algo("binary (recursive)", BinarySearch::searchRecursive),
                new Algo("Arrays.binarySearch", Arrays::binarySearch));
    }

    private static final int[] SIZES = {10, 100, 1_000, 100_000, 1_000_000, 10_000_000};
    private static final long WARMUP_NANOS = 100_000_000L;  // 100 ms
    private static final long MEASURE_NANOS = 50_000_000L;  // 50 ms per round
    private static final int ROUNDS = 5;
    private static final int SIZE_COL = 14;

    /** Keeps the JIT from optimizing away calls whose results are otherwise unused. */
    private static volatile long blackhole;

    public static void main(String[] args) {
        List<Algo> algos = algorithms();
        int col = Math.max(12, algos.stream().mapToInt(a -> a.name().length()).max().orElse(12) + 3);

        System.out.println("Worst-case search (absent value). Values are ns/op — lower is better.\n");
        System.out.printf("%-" + SIZE_COL + "s", "size");
        for (Algo a : algos) {
            System.out.printf("%" + col + "s", a.name());
        }
        System.out.println();
        System.out.println("-".repeat(SIZE_COL + col * algos.size()));

        for (int size : SIZES) {
            int[] arr = IntStream.range(0, size).map(i -> i * 2).toArray(); // 0,2,4,... (sorted)
            int target = size * 2 + 1; // larger than everything and odd -> guaranteed absent

            System.out.printf("%-" + SIZE_COL + "d", size);
            for (Algo a : algos) {
                System.out.printf("%" + col + "s", measureOrNa(a.fn(), arr, target));
            }
            System.out.println();
        }

        System.out.println("\n(blackhole=" + blackhole + " — ignore; only here to defeat dead-code elimination)");
    }

    /** Returns a formatted ns/op string, or "not impl." if the algorithm isn't implemented yet. */
    private static String measureOrNa(IntSearch fn, int[] arr, int target) {
        try {
            warmup(fn, arr, target);
            return String.format("%.1f", measure(fn, arr, target));
        } catch (UnsupportedOperationException e) {
            return "not impl.";
        }
    }

    private static void warmup(IntSearch fn, int[] arr, int target) {
        long sink = 0;
        long start = System.nanoTime();
        do {
            sink ^= fn.search(arr, target);
        } while (System.nanoTime() - start < WARMUP_NANOS);
        blackhole ^= sink;
    }

    /** Runs the call repeatedly for ~MEASURE_NANOS per round; returns the best ns-per-call. */
    private static double measure(IntSearch fn, int[] arr, int target) {
        double best = Double.MAX_VALUE;
        long sink = 0;
        for (int round = 0; round < ROUNDS; round++) {
            long reps = 0;
            long start = System.nanoTime();
            long elapsed;
            do {
                sink ^= fn.search(arr, target);
                reps++;
                elapsed = System.nanoTime() - start;
            } while (elapsed < MEASURE_NANOS);
            best = Math.min(best, (double) elapsed / reps);
        }
        blackhole ^= sink;
        return best;
    }
}
