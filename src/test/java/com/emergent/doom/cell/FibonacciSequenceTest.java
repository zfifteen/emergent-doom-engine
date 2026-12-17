package com.emergent.doom.cell;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for FibonacciSequence viewing distances.
 *
 * Convention follows docs/algotypes/fibonacci_jump_sort_spec.md Section 4.1:
 * sequence starts [1, 2], each next term is the sum of the previous two,
 * and only distances strictly less than N are returned.
 */
public class FibonacciSequenceTest {

    @Test
    public void distancesForFifty() {
        assertEquals(List.of(1, 2, 3, 5, 8, 13, 21, 34), FibonacciSequence.distancesBelow(50));
    }

    @Test
    public void distancesExcludeArraySizeItself() {
        // 34 is a Fibonacci distance but must be excluded when N == 34
        assertEquals(List.of(1, 2, 3, 5, 8, 13, 21), FibonacciSequence.distancesBelow(34));
        // ...and included when N == 35
        assertEquals(List.of(1, 2, 3, 5, 8, 13, 21, 34), FibonacciSequence.distancesBelow(35));
    }

    @Test
    public void tinyArrays() {
        assertTrue(FibonacciSequence.distancesBelow(0).isEmpty());
        assertTrue(FibonacciSequence.distancesBelow(1).isEmpty());
        assertEquals(List.of(1), FibonacciSequence.distancesBelow(2));
        assertEquals(List.of(1, 2), FibonacciSequence.distancesBelow(3));
    }

    @Test
    public void distancesAreStrictlyIncreasing() {
        List<Integer> distances = FibonacciSequence.distancesBelow(1000);
        for (int i = 1; i < distances.size(); i++) {
            assertTrue(distances.get(i) > distances.get(i - 1),
                    "distances must be strictly increasing: " + distances);
        }
    }
}
