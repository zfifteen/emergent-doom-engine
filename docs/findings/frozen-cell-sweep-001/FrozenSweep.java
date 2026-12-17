import com.emergent.doom.cell.AbstractSortingCell;
import com.emergent.doom.cell.SortingAlgotype;
import com.emergent.doom.execution.CellBasedExecutionEngine;
import com.emergent.doom.factory.SortingCellFactory;
import com.emergent.doom.group.CellStatus;
import com.emergent.doom.metrics.DelayedGratificationCalculator;

import java.util.*;

/**
 * Frozen-cell delayed-gratification sweep (issue #181), run against the
 * hazard/fibonacci-algotype-integration branch so FIBONACCI is included.
 *
 * Paired design: for each trial seed, the same shuffled values and the same
 * frozen positions are reused across every algotype / frozen-type / count
 * condition (frozen sets are nested: count k uses the first k positions).
 *
 * Sortedness = 100 * (1 - monotonicityError/(N-1)), where monotonicity
 * error = number of adjacent pairs a[i] > a[i+1] (Levin et al. 2024).
 * Recorded after each engine step (one full sweep over all cells).
 * DG computed with the repo's own DelayedGratificationCalculator.
 */
public class FrozenSweep {
    static int monotonicityError(List<AbstractSortingCell> cells) {
        int err = 0;
        for (int i = 0; i + 1 < cells.size(); i++) {
            if (cells.get(i).readValue() > cells.get(i + 1).readValue()) err++;
        }
        return err;
    }

    static double sortedness(List<AbstractSortingCell> cells) {
        return 100.0 * (1.0 - (double) monotonicityError(cells) / (cells.size() - 1));
    }

    public static void main(String[] args) {
        int n = args.length > 0 ? Integer.parseInt(args[0]) : 50;
        int trials = args.length > 1 ? Integer.parseInt(args[1]) : 100;
        int[] frozenCounts = {0, 1, 2, 3};
        String[] frozenTypes = {"movable", "immovable"};
        DelayedGratificationCalculator dg = new DelayedGratificationCalculator();

        System.out.println("algotype,frozen_type,frozen_count,trial,seed,steps,swaps,final_error,final_sortedness,dg_total,dg_events,max_sortedness_drop,sorted");
        for (SortingAlgotype algotype : SortingAlgotype.values()) {
            for (String frozenType : frozenTypes) {
                for (int frozenCount : frozenCounts) {
                    if (frozenCount == 0 && frozenType.equals("immovable")) continue; // same as movable 0
                    for (int trial = 0; trial < trials; trial++) {
                        long seed = 20000L + trial;
                        // Paired inputs
                        List<Integer> vals = new ArrayList<>();
                        for (int i = 0; i < n; i++) vals.add(i);
                        Collections.shuffle(vals, new Random(seed));
                        int[] values = vals.stream().mapToInt(Integer::intValue).toArray();
                        List<Integer> positions = new ArrayList<>();
                        for (int i = 0; i < n; i++) positions.add(i);
                        Collections.shuffle(positions, new Random(seed + 777000L));

                        SortingCellFactory factory = new SortingCellFactory(seed);
                        List<AbstractSortingCell> cells =
                                factory.createCells(Map.of(algotype, 1.0), values.clone());
                        for (int k = 0; k < frozenCount; k++) {
                            cells.get(positions.get(k)).updateStatusTo(
                                    frozenType.equals("movable") ? CellStatus.FREEZE : CellStatus.SLEEP);
                        }

                        CellBasedExecutionEngine engine = new CellBasedExecutionEngine();
                        List<Double> trajectory = new ArrayList<>();
                        trajectory.add(sortedness(cells));
                        long swaps = 0;
                        int steps = 0;
                        int stagnant = 0;
                        while (monotonicityError(cells) > 0 && steps < 20000 && stagnant < 50) {
                            int s = engine.executeStep(cells);
                            swaps += s;
                            steps++;
                            trajectory.add(sortedness(cells));
                            stagnant = (s == 0) ? stagnant + 1 : 0;
                        }
                        double maxDrop = 0;
                        double peak = trajectory.get(0);
                        for (double v : trajectory) {
                            peak = Math.max(peak, v);
                            maxDrop = Math.max(maxDrop, peak - v);
                        }
                        System.out.printf(Locale.US, "%s,%s,%d,%d,%d,%d,%d,%d,%.3f,%.6f,%d,%.3f,%s%n",
                                algotype, frozenType, frozenCount, trial, seed, steps, swaps,
                                monotonicityError(cells), sortedness(cells),
                                dg.calculate(trajectory), dg.countDGEvents(trajectory),
                                maxDrop, monotonicityError(cells) == 0);
                    }
                }
            }
        }
    }
}
