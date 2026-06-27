# dsa-from-scratch

Data structures and algorithms implemented **from scratch** in Java — for the
`algorytmy-i-struktury-danych` track (Wave 1, Slot 6). Trajectory: visual intuition
(Bhargava *Grokking Algorithms*) → hand-written implementation with tests → Skiena as the canon.

Principle: the code here serves learning, not production. Everything is first implemented
by hand, then guarded with edge-case tests (empty input, single element, missing element,
boundaries, large N).

## Stack

- Java 21
- Maven
- JUnit 5 (Jupiter) + AssertJ

## Layout

```
src/main/java/dev/bkiliszek/dsa/
├── algorithms/        # binary search, sorts, divide & conquer, graphs...
├── datastructures/    # custom HashMap, list, tree, heap...
└── bench/             # didactic benchmarks comparing algorithms (not tests)
src/test/java/dev/bkiliszek/dsa/   # tests mirroring algorithms/datastructures
```

## Running

```bash
mvn test                  # run all tests
mvn clean test            # from a clean state
mvn -q compile exec:java  # run the algorithm benchmark (AlgorithmBenchmark)
```

The benchmark contrasts search algorithms (linear vs your binary vs `Arrays.binarySearch`)
on growing input sizes, so O(log n) vs O(n) becomes visible. It calls each algorithm as a
black box, so run it once binary search is implemented (before that it prints `not impl.`).

To compare another implementation, add one line in `algorithms()` inside
`AlgorithmBenchmark` — any method with signature `int f(int[], int)` plugs in as a
method reference (e.g. `BinarySearchV2::search`, `BinarySearch::searchRecursive`).

## What I learned here

<!-- 1–2 sentences per implemented item. Write in your own words. -->
- _(to be filled in after binary search)_
