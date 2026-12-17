package com.emergent.doom.cell;

import com.emergent.doom.execution.CellBasedExecutionEngine;
import com.emergent.doom.factory.SortingCellFactory;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for FibonacciSortingCell behavior per docs/algotypes/fibonacci_jump_sort_spec.md
 * Section 2.1: scan Fibonacci distances ascending, all left distances before any
 * right distance; swap left with a larger value, right with a smaller value.
 */
public class FibonacciSortingCellTest {

    /**
     * Build the neighborhood view the engine would build for the cell at
     * {@code position}: neighbors at Fibonacci distances in both directions.
     */
    private NeighborhoodView<Integer, SortingAlgotype> engineStyleView(int[] values, int position) {
        List<AbstractCell<Integer, SortingAlgotype>> cells = new ArrayList<>();
        for (int i = 0; i < values.length; i++) {
            cells.add(new FibonacciSortingCell(values[i], i));
        }
        List<AbstractCell<Integer, SortingAlgotype>> visible = new ArrayList<>();
        List<Integer> positions = new ArrayList<>();
        for (int distance : FibonacciSequence.distancesBelow(values.length)) {
            int left = position - distance;
            if (left >= 0) {
                visible.add(cells.get(left));
                positions.add(left);
            }
            int right = position + distance;
            if (right < values.length) {
                visible.add(cells.get(right));
                positions.add(right);
            }
        }
        return new NeighborhoodView<>(cells.get(position), position, values.length, visible, positions);
    }

    @Test
    public void algotypeIsFibonacci() {
        FibonacciSortingCell cell = new FibonacciSortingCell(7, 0);
        assertEquals(SortingAlgotype.FIBONACCI, cell.readAlgotype());
    }

    @Test
    public void nearestLeftLargerWins() {
        // Viewing cell at position 5 (value 50). Larger values to the left at
        // distance 1 (position 4, value 60) and distance 3 (position 2, value 80).
        // The nearest one (distance 1) must be chosen.
        int[] values = {10, 10, 80, 10, 60, 50, 10, 10, 10, 10};
        FibonacciSortingCell cell = new FibonacciSortingCell(50, 5);
        Optional<Integer> target = cell.calculateTargetPositionGiven(engineStyleView(values, 5));
        assertEquals(Optional.of(4), target);
    }

    @Test
    public void leftCheckedBeforeRightRegardlessOfDistance() {
        // Larger value far left (distance 5, position 0) and smaller value near
        // right (distance 1, position 6). Spec Section 2.1 checks all left
        // distances first, so the left target wins.
        int[] values = {99, 10, 10, 10, 10, 50, 1, 10, 10, 10};
        FibonacciSortingCell cell = new FibonacciSortingCell(50, 5);
        Optional<Integer> target = cell.calculateTargetPositionGiven(engineStyleView(values, 5));
        assertEquals(Optional.of(0), target);
    }

    @Test
    public void rightSmallerUsedWhenNoLeftLarger() {
        // All left neighbors smaller; smaller value at right distance 2 (position 7).
        int[] values = {10, 10, 10, 10, 10, 50, 90, 10, 90, 90};
        // position 7 has value 10 < 50 at distance 2; position 6 (distance 1) is 90.
        FibonacciSortingCell cell = new FibonacciSortingCell(50, 5);
        Optional<Integer> target = cell.calculateTargetPositionGiven(engineStyleView(values, 5));
        assertEquals(Optional.of(7), target);
    }

    @Test
    public void noBeneficialSwapMeansNoMove() {
        // Left all smaller, right all larger: locally sorted w.r.t. Fibonacci view.
        int[] values = {10, 10, 10, 10, 10, 50, 90, 90, 90, 90};
        FibonacciSortingCell cell = new FibonacciSortingCell(50, 5);
        NeighborhoodView<Integer, SortingAlgotype> view = engineStyleView(values, 5);
        assertEquals(Optional.empty(), cell.calculateTargetPositionGiven(view));
        assertFalse(cell.shouldMoveGiven(view));
    }

    @Test
    public void factoryCreatesRealFibonacciCells() {
        SortingCellFactory factory = new SortingCellFactory(42L);
        int[] values = {5, 3, 4, 1, 2};
        List<AbstractSortingCell> cells = factory.createCells(Map.of(SortingAlgotype.FIBONACCI, 1.0), values);
        assertEquals(values.length, cells.size());
        for (AbstractSortingCell cell : cells) {
            assertTrue(cell instanceof FibonacciSortingCell,
                    "FIBONACCI distribution must produce FibonacciSortingCell, got " + cell.getClass());
            assertEquals(SortingAlgotype.FIBONACCI, cell.readAlgotype());
        }
    }

    @Test
    public void pureFibonacciPopulationSortsAndBeatsBubbleOnSwaps() {
        int n = 50;
        int trials = 10;
        long fibTotal = 0;
        long bubbleTotal = 0;
        for (int trial = 0; trial < trials; trial++) {
            long seed = 1000L + trial;
            int[] values = shuffledValues(n, seed);
            fibTotal += runAndCountSwaps(SortingAlgotype.FIBONACCI, values, seed);
            bubbleTotal += runAndCountSwaps(SortingAlgotype.BUBBLE, values, seed);
        }
        System.out.printf("N=%d, %d trials: FIBONACCI total swaps=%d, BUBBLE total swaps=%d%n",
                n, trials, fibTotal, bubbleTotal);
        assertTrue(fibTotal < bubbleTotal,
                "FIBONACCI should use fewer swaps than BUBBLE: fib=" + fibTotal + " bubble=" + bubbleTotal);
    }

    private int[] shuffledValues(int n, long seed) {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            list.add(i);
        }
        Collections.shuffle(list, new Random(seed));
        int[] values = new int[n];
        for (int i = 0; i < n; i++) {
            values[i] = list.get(i);
        }
        return values;
    }

    private long runAndCountSwaps(SortingAlgotype algotype, int[] values, long seed) {
        SortingCellFactory factory = new SortingCellFactory(seed);
        List<AbstractSortingCell> cells = factory.createCells(Map.of(algotype, 1.0), values.clone());
        CellBasedExecutionEngine engine = new CellBasedExecutionEngine();
        long swaps = 0;
        int steps = 0;
        // Note: no early exit on a zero-swap step. BUBBLE cells pick a random
        // direction each step, so a step can produce zero swaps by chance long
        // before the array is sorted; only the sorted check (or the step cap)
        // ends the run.
        while (!isSorted(cells) && steps < 100_000) {
            swaps += engine.executeStep(cells);
            steps++;
        }
        assertTrue(isSorted(cells), algotype + " population failed to sort");
        return swaps;
    }

    private boolean isSorted(List<AbstractSortingCell> cells) {
        for (int i = 0; i < cells.size() - 1; i++) {
            if (cells.get(i).readValue() > cells.get(i + 1).readValue()) {
                return false;
            }
        }
        return true;
    }
}
