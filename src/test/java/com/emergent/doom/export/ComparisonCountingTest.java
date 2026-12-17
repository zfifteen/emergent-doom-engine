package com.emergent.doom.export;

import com.emergent.doom.cell.GenericCell;
import com.emergent.doom.probe.Probe;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Verifies that cumulative_comparisons in an exported trajectory is the
 * number of comparisons actually recorded by the probe (issue #182),
 * replacing the retired heuristic (cumulativeSwaps + (step + 1) * arraySize)
 * and its CSV warning line.
 *
 * The expected counts are known exactly: a textbook bubble sort with a
 * shrinking inner range over the reversed array [5,4,3,2,1] performs
 * 4 + 3 + 2 + 1 = 10 comparisons and 10 swaps.
 */
public class ComparisonCountingTest {

    @TempDir
    Path tempDir;

    @Test
    public void exportedComparisonsAreTheRecordedCounts() throws IOException {
        Probe<GenericCell> probe = new Probe<>();
        int[] values = {5, 4, 3, 2, 1};
        int cumulativeSwaps = 0;

        probe.recordSnapshot(0, toCells(values), 0);

        // Textbook bubble sort; every adjacent comparison is recorded.
        for (int pass = 0; pass < values.length - 1; pass++) {
            int swapsThisPass = 0;
            for (int i = 0; i < values.length - 1 - pass; i++) {
                probe.recordCompareAndSwap();
                if (values[i] > values[i + 1]) {
                    int tmp = values[i];
                    values[i] = values[i + 1];
                    values[i + 1] = tmp;
                    swapsThisPass++;
                }
            }
            cumulativeSwaps += swapsThisPass;
            probe.recordSnapshot(pass + 1, toCells(values), cumulativeSwaps);
        }

        ExperimentTrajectory trajectory = TrajectoryBuilder.fromProbe(
                probe, "BubbleSort", 0, 1, values.length, System.currentTimeMillis());
        List<ExperimentTrajectory.TrajectoryStep> steps = trajectory.getSteps();

        assertEquals(5, steps.size());
        int[] expectedComparisons = {0, 4, 7, 9, 10};
        int[] expectedSwaps = {0, 4, 7, 9, 10};
        for (int i = 0; i < steps.size(); i++) {
            assertEquals(expectedComparisons[i], steps.get(i).cumulativeComparisons(),
                    "cumulative comparisons at step " + i);
            assertEquals(expectedSwaps[i], steps.get(i).cumulativeSwaps(),
                    "cumulative swaps at step " + i);
        }

        Path csv = tempDir.resolve("counted.csv");
        TrajectoryDataExporter.exportTrajectoryToCSV(csv.toString(), trajectory);
        String content = Files.readString(csv);
        assertFalse(content.contains("WARNING"),
                "exported CSV must not carry the retired heuristic warning");
        assertFalse(content.contains("heuristic"),
                "exported CSV must not describe comparisons as a heuristic");
    }

    @Test
    public void unrecordedComparisonsExportAsZeroNotAnEstimate() {
        Probe<GenericCell> probe = new Probe<>();
        probe.recordSnapshot(0, toCells(new int[]{2, 1}), 0);
        probe.recordSnapshot(1, toCells(new int[]{1, 2}), 1);

        ExperimentTrajectory trajectory = TrajectoryBuilder.fromProbe(
                probe, "BubbleSort", 0, 1, 2, System.currentTimeMillis());

        // Nothing was recorded, so the export says 0 rather than inventing
        // swaps + (step + 1) * arraySize as the retired heuristic did.
        assertEquals(0, trajectory.getSteps().get(0).cumulativeComparisons());
        assertEquals(0, trajectory.getSteps().get(1).cumulativeComparisons());
    }

    private GenericCell[] toCells(int[] values) {
        GenericCell[] cells = new GenericCell[values.length];
        for (int i = 0; i < values.length; i++) {
            cells[i] = new GenericCell(values[i]);
        }
        return cells;
    }
}
