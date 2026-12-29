package com.codex.composer.util;

import com.codex.composer.api.v1.util.wildcard.IdentifierWildcards;
import com.codex.composer.api.v1.util.wildcard.Wildcards;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class WildcardsTest {
    @ParameterizedTest
    @CsvSource({
            "a_b, a_b, true",
            "a_b, a_c, false",
            "a_*, a_b, true",
            "a_*, a_b_c, false",
            "a_**, a_b_c, true",
            "a_**, a, true",
            "**_c, a_b_c, true",
            "**_c, a_b, false",
            "a_**_d, a_d, true",
            "a_**_d, a_b_c_d, true",
            "ore*, ores, true",
            "a.b, axb, false"
    })
    void matches(String pattern, String path, boolean expected) {
        assertEquals(expected, Wildcards.matches(pattern, path, '_'));
    }

    @Test
    void identifierMatchesNamespaceAndPathSeparately() {
        assertTrue(IdentifierWildcards.matches("minecraft:oak_planks", "minecraft", "*_planks"));
        assertFalse(IdentifierWildcards.matches("minecraft:oak_planks", "composer", "**"));
        assertFalse(IdentifierWildcards.matches("no_colon", "**", "**"));
        assertFalse(IdentifierWildcards.matches("a:b:c", "**", "**"));
    }

    @Test
    void identifierWithEmptyPathDoesNotThrow() {
        assertDoesNotThrow(() -> IdentifierWildcards.matches("minecraft:", "**", "**"));
    }
}
