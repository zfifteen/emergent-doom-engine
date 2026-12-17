package com.emergent.doom.cell;

import java.util.ArrayList;
import java.util.List;

/**
 * Fibonacci viewing distances for the FIBONACCI algotype.
 *
 * <p><strong>PURPOSE:</strong> Generate the distance set {1, 2, 3, 5, 8, ...} used by
 * Fibonacci cells and by the execution engine when building their neighborhood views.
 * Single source of truth so the cell's decision logic and the engine's visibility
 * logic can never drift apart.</p>
 *
 * <p><strong>SEQUENCE CONVENTION:</strong> Follows docs/algotypes/fibonacci_jump_sort_spec.md
 * Section 4.1: the sequence starts [1, 2] and each subsequent term is the sum of the
 * previous two (3, 5, 8, 13, ...). Only distances strictly less than the array size
 * are returned, matching spec Section 1.2 ("use all Fibonacci numbers F_i where
 * F_i &lt; N").</p>
 */
public final class FibonacciSequence {

    private FibonacciSequence() {
        // Utility class, no instances
    }

    /**
     * Return all Fibonacci viewing distances strictly less than {@code arraySize},
     * in ascending order.
     *
     * @param arraySize the size of the cell array (N)
     * @return ascending list of distances d with 1 &lt;= d &lt; N drawn from
     *         {1, 2, 3, 5, 8, ...}; empty if arraySize &lt;= 1
     */
    public static List<Integer> distancesBelow(int arraySize) {
        List<Integer> distances = new ArrayList<>();
        if (arraySize <= 1) {
            return distances;
        }
        int previous = 1;
        int current = 2;
        distances.add(previous);
        while (current < arraySize) {
            distances.add(current);
            int next = previous + current;
            previous = current;
            current = next;
        }
        return distances;
    }
}
