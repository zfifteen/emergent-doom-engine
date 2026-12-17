import com.emergent.doom.cell.AbstractSortingCell;
import com.emergent.doom.cell.SortingAlgotype;
import com.emergent.doom.execution.CellBasedExecutionEngine;
import com.emergent.doom.factory.SortingCellFactory;
import com.emergent.doom.group.CellStatus;

import java.util.*;

/**
 * Engine reproduction of the Fibonacci spec section 5 validation (issue #183).
 * Same protocol shape as the spec (paired seeds, N=50, total swaps,
 * 0 and 2 movable frozen cells) but n=100 trials instead of 10, run on the
 * sequential CellBasedExecutionEngine. Prints per-trial CSV to stdout and a
 * statistics summary to stderr.
 */
public class FibValidation {
    static int monotonicityError(List<AbstractSortingCell> cells) {
        int err = 0;
        for (int i = 0; i + 1 < cells.size(); i++) {
            if (cells.get(i).readValue() > cells.get(i + 1).readValue()) err++;
        }
        return err;
    }

    // --- minimal t-distribution CDF via regularized incomplete beta ---
    static double logGamma(double x) {
        double[] c = {0.99999999999980993, 676.5203681218851, -1259.1392167224028,
                771.32342877765313, -176.61502916214059, 12.507343278686905,
                -0.13857109526572012, 9.9843695780195716e-6, 1.5056327351493116e-7};
        if (x < 0.5) return Math.log(Math.PI) - Math.log(Math.sin(Math.PI * x)) - logGamma(1 - x);
        x -= 1;
        double a = c[0], t = x + 7.5;
        for (int i = 1; i < c.length; i++) a += c[i] / (x + i);
        return 0.5 * Math.log(2 * Math.PI) + (x + 0.5) * Math.log(t) - t + Math.log(a);
    }

    static double betaCf(double a, double b, double x) {
        double qab = a + b, qap = a + 1, qam = a - 1;
        double c = 1, d = 1 - qab * x / qap;
        if (Math.abs(d) < 1e-300) d = 1e-300;
        d = 1 / d;
        double h = d;
        for (int m = 1; m < 1000; m++) {
            int m2 = 2 * m;
            double aa = m * (b - m) * x / ((qam + m2) * (a + m2));
            d = 1 + aa * d; if (Math.abs(d) < 1e-300) d = 1e-300;
            c = 1 + aa / c; if (Math.abs(c) < 1e-300) c = 1e-300;
            d = 1 / d; h *= d * c;
            aa = -(a + m) * (qab + m) * x / ((a + m2) * (qap + m2));
            d = 1 + aa * d; if (Math.abs(d) < 1e-300) d = 1e-300;
            c = 1 + aa / c; if (Math.abs(c) < 1e-300) c = 1e-300;
            d = 1 / d;
            double del = d * c; h *= del;
            if (Math.abs(del - 1) < 3e-15) break;
        }
        return h;
    }

    static double betaI(double a, double b, double x) {
        if (x <= 0) return 0;
        if (x >= 1) return 1;
        double bt = Math.exp(logGamma(a + b) - logGamma(a) - logGamma(b)
                + a * Math.log(x) + b * Math.log(1 - x));
        if (x < (a + 1) / (a + b + 2)) return bt * betaCf(a, b, x) / a;
        return 1 - bt * betaCf(b, a, 1 - x) / b;
    }

    static double tCdf(double t, double df) {
        double x = df / (df + t * t);
        double ib = betaI(df / 2, 0.5, x);
        return t >= 0 ? 1 - 0.5 * ib : 0.5 * ib;
    }

    static double mean(double[] v) {
        double s = 0; for (double x : v) s += x; return s / v.length;
    }

    static double sd(double[] v, double m) {
        double s = 0; for (double x : v) s += (x - m) * (x - m); return Math.sqrt(s / (v.length - 1));
    }

    public static void main(String[] args) {
        int n = 50, trials = 100;
        SortingAlgotype[] algos = SortingAlgotype.values();
        int[] frozenCounts = {0, 2};
        // swaps[algo][frozenIdx][trial], sortedFlag likewise
        Map<String, double[][]> swaps = new HashMap<>();
        Map<String, boolean[][]> done = new HashMap<>();
        for (SortingAlgotype a : algos) {
            swaps.put(a.name(), new double[2][trials]);
            done.put(a.name(), new boolean[2][trials]);
        }
        System.out.println("algotype,frozen,trial,seed,swaps,sorted");
        for (int fi = 0; fi < frozenCounts.length; fi++) {
            int frozen = frozenCounts[fi];
            for (int trial = 0; trial < trials; trial++) {
                long seed = 20000L + trial;
                List<Integer> vals = new ArrayList<>();
                for (int i = 0; i < n; i++) vals.add(i);
                Collections.shuffle(vals, new Random(seed));
                int[] values = vals.stream().mapToInt(Integer::intValue).toArray();
                List<Integer> positions = new ArrayList<>();
                for (int i = 0; i < n; i++) positions.add(i);
                Collections.shuffle(positions, new Random(seed + 777000L));
                for (SortingAlgotype algo : algos) {
                    SortingCellFactory factory = new SortingCellFactory(seed);
                    List<AbstractSortingCell> cells = factory.createCells(Map.of(algo, 1.0), values.clone());
                    for (int k = 0; k < frozen; k++) {
                        cells.get(positions.get(k)).updateStatusTo(CellStatus.FREEZE);
                    }
                    CellBasedExecutionEngine engine = new CellBasedExecutionEngine();
                    long sw = 0;
                    int steps = 0, stagnant = 0;
                    while (monotonicityError(cells) > 0 && steps < 20000 && stagnant < 50) {
                        int s = engine.executeStep(cells);
                        sw += s; steps++;
                        stagnant = (s == 0) ? stagnant + 1 : 0;
                    }
                    boolean sorted = monotonicityError(cells) == 0;
                    swaps.get(algo.name())[fi][trial] = sw;
                    done.get(algo.name())[fi][trial] = sorted;
                    System.out.printf(Locale.US, "%s,%d,%d,%d,%d,%s%n", algo, frozen, trial, seed, sw, sorted);
                }
            }
        }
        // Summary to stderr
        for (int fi = 0; fi < frozenCounts.length; fi++) {
            System.err.printf("%n=== frozen=%d (movable) ===%n", frozenCounts[fi]);
            for (SortingAlgotype a : algos) {
                double[] v = swaps.get(a.name())[fi];
                int completed = 0; for (boolean b : done.get(a.name())[fi]) if (b) completed++;
                System.err.printf("%s: mean=%.1f sd=%.1f sorted=%d/%d%n", a, mean(v), sd(v, mean(v)), completed, trials);
            }
            double[] fib = swaps.get("FIBONACCI")[fi];
            for (SortingAlgotype other : algos) {
                if (other == SortingAlgotype.FIBONACCI) continue;
                double[] ov = swaps.get(other.name())[fi];
                // paired stats over trials where both sorted
                List<Double> diffs = new ArrayList<>();
                for (int t = 0; t < trials; t++) {
                    if (done.get("FIBONACCI")[fi][t] && done.get(other.name())[fi][t]) {
                        diffs.add(fib[t] - ov[t]);
                    }
                }
                double[] d = diffs.stream().mapToDouble(Double::doubleValue).toArray();
                double md = mean(d), sdd = sd(d, md);
                double tstat = md / (sdd / Math.sqrt(d.length));
                double p = 2 * (1 - tCdf(Math.abs(tstat), d.length - 1));
                double dz = md / sdd;
                double pooledSd = Math.sqrt((sd(fib, mean(fib)) * sd(fib, mean(fib))
                        + sd(ov, mean(ov)) * sd(ov, mean(ov))) / 2);
                double dPooled = (mean(fib) - mean(ov)) / pooledSd;
                double pct = 100.0 * (mean(fib) - mean(ov)) / mean(ov);
                System.err.printf("FIB vs %s: n_paired=%d meanDiff=%.1f (%.1f%%) t=%.2f p=%.3g dz=%.2f d_pooled=%.2f%n",
                        other, d.length, md, pct, tstat, p, dz, dPooled);
            }
        }
    }
}
