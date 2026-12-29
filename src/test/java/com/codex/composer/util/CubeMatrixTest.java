package com.codex.composer.util;

import com.codex.composer.api.v1.util.misc.CubeMatrix;
import org.joml.Vector3i;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CubeMatrixTest {
    private static Vector3i at(int x, int y, int z) {
        return new Vector3i(x, y, z);
    }

    @Test
    void setGetRemove() {
        CubeMatrix<String> matrix = new CubeMatrix<>();
        matrix.set(at(1, 2, 3), "a");
        assertEquals("a", matrix.get(at(1, 2, 3)));
        assertTrue(matrix.has(at(1, 2, 3)));
        matrix.remove(at(1, 2, 3));
        assertFalse(matrix.has(at(1, 2, 3)));
    }

    @Test
    void boundsCoverAllEntries() {
        CubeMatrix<String> matrix = new CubeMatrix<>();
        matrix.set(at(-1, 0, 5), "a");
        matrix.set(at(3, 2, -4), "b");
        assertEquals(new CubeMatrix.Bounds(-1, 0, -4, 3, 2, 5), matrix.getBounds());
    }

    @Test
    void flatMapKeepsPositions() {
        CubeMatrix<Integer> matrix = new CubeMatrix<>();
        matrix.set(at(1, 1, 1), 2);
        assertEquals(4, matrix.flatMap(v -> v * 2).get(at(1, 1, 1)));
    }
}
