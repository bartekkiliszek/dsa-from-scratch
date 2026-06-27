package dev.bkiliszek.dsa;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * Temporary smoke test — only confirms the toolchain (Maven + JUnit 5 + AssertJ)
 * is wired correctly and {@code mvn test} is green.
 *
 * DELETE me once the first real test exists (e.g. BinarySearchTest).
 */
class BuildSanityTest {

    @Test
    void toolchainWorks() {
        assertThat(1 + 1).isEqualTo(2);
    }
}
