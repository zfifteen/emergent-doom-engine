package com.emergent.doom.cell;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Fibonacci sort cell implementation with Fibonacci-distance viewing.
 *
 * <p><strong>PURPOSE:</strong> Implement the FIBONACCI algotype defined in
 * docs/algotypes/fibonacci_jump_sort_spec.md: the cell views neighbors at
 * Fibonacci distances {1, 2, 3, 5, 8, ...} in both directions and greedily
 * targets the nearest beneficial swap, checking all left distances before
 * any right distance (spec Section 2.1).</p>
 *
 * <p><strong>KEY BEHAVIORAL CHARACTERISTICS:</strong></p>
 * <ul>
 *   <li>Visibility: Neighbors at Fibonacci distances only (logarithmic coverage)</li>
 *   <li>Movement: Swap left with the nearest larger value at a Fibonacci distance;
 *       if none exists, swap right with the nearest smaller value at a Fibonacci distance</li>
 *   <li>Strategy: Exploratory - long-range jumps restructure globally, short
 *       distances clean up locally</li>
 *   <li>Deterministic: No randomness; the same view always yields the same target</li>
 * </ul>
 *
 * <p><strong>ARCHITECTURE NOTE:</strong> Algotype is immutable (FIBONACCI) and travels
 * with the cell during swaps, per the Levin-aligned design. The engine is responsible
 * for supplying a neighborhood view containing exactly the Fibonacci-distance
 * neighbors (see CellBasedExecutionEngine).</p>
 *
 * <p><strong>EXPECTED INPUTS:</strong> value (int), initialPosition (int)</p>
 * <p><strong>EXPECTED OUTPUTS:</strong> Movement decisions based on Fibonacci-distance views</p>
 * <p><strong>DATA FLOW:</strong> Engine provides NeighborhoodView of Fibonacci-distance
 * neighbors → Cell scans distances ascending, left then right → Swap target or none</p>
 */
public class FibonacciSortingCell extends AbstractSortingCell {

    /**
     * Create a FibonacciSortingCell with specified value and position.
     *
     * @param value the sort key value
     * @param initialPosition the starting position in array
     */
    public FibonacciSortingCell(int value, int initialPosition) {
        super(value, SortingAlgotype.FIBONACCI, initialPosition);
    }

    /**
     * Determine if this cell should attempt to move given its neighbors.
     *
     * <p>Returns true exactly when a beneficial Fibonacci-distance swap exists,
     * i.e. when {@link #calculateTargetPositionGiven} returns a target.</p>
     *
     * @param neighbors the neighborhood view for this cell
     * @return true if a beneficial swap target exists
     */
    @Override
    public boolean shouldMoveGiven(NeighborhoodView<Integer, SortingAlgotype> neighbors) {
        return calculateTargetPositionGiven(neighbors).isPresent();
    }

    /**
     * Calculate the target position for this cell's move, per spec Section 2.1.
     *
     * <p><strong>PROCESS:</strong></p>
     * <ol>
     *   <li>Index the visible neighbors by position</li>
     *   <li>For each Fibonacci distance in ascending order, check the left neighbor
     *       at that distance: if it exists and its value is greater than this cell's
     *       value, return its position</li>
     *   <li>Otherwise, for each Fibonacci distance in ascending order, check the right
     *       neighbor at that distance: if it exists and its value is smaller than
     *       this cell's value, return its position</li>
     *   <li>If no beneficial swap exists, return Optional.empty()</li>
     * </ol>
     *
     * @param neighbors the neighborhood view for this cell
     * @return Optional containing target position, or empty if no beneficial swap
     */
    @Override
    public Optional<Integer> calculateTargetPositionGiven(
            NeighborhoodView<Integer, SortingAlgotype> neighbors) {
        int position = neighbors.getCurrentPosition();
        int arraySize = neighbors.getArraySize();

        // Index visible neighbors by their array position for distance lookups
        Map<Integer, AbstractCell<Integer, SortingAlgotype>> byPosition = new HashMap<>();
        for (int i = 0; i < neighbors.getNeighborCount(); i++) {
            byPosition.put(neighbors.getNeighborPositionAt(i), neighbors.getNeighborAt(i));
        }

        // Left first (spec Section 2.1): nearest larger value at a Fibonacci distance
        for (int distance : FibonacciSequence.distancesBelow(arraySize)) {
            int leftPos = position - distance;
            if (leftPos < 0) {
                continue;
            }
            AbstractCell<Integer, SortingAlgotype> left = byPosition.get(leftPos);
            if (left != null && left.readValue() > this.value) {
                return Optional.of(leftPos);
            }
        }

        // Then right: nearest smaller value at a Fibonacci distance
        for (int distance : FibonacciSequence.distancesBelow(arraySize)) {
            int rightPos = position + distance;
            if (rightPos >= arraySize) {
                continue;
            }
            AbstractCell<Integer, SortingAlgotype> right = byPosition.get(rightPos);
            if (right != null && right.readValue() < this.value) {
                return Optional.of(rightPos);
            }
        }

        return Optional.empty();
    }
}
