# Frozen-cell delayed-gratification sweep — first run (issue #181)

Run 2026-12-17 against branch `hazard/fibonacci-algotype-integration`
(PR #187), so FIBONACCI is included. Harness: `FrozenSweep.java` in this
folder. Raw data: `sweep-n50-part1..4.csv` and `sweep-n100-part1..4.csv`
(one logical CSV each, split into parts for upload size limits; every
part carries the header row, so concatenate the data rows of parts 1–4
to reconstruct a full file).

## Design
- Paired seeds: same shuffled values and same (nested) frozen positions
  across every condition. 100 trials per condition.
- Algotypes: BUBBLE, INSERTION, SELECTION, FIBONACCI (pure populations).
- Frozen: movable (FREEZE: cannot initiate, can be swapped) and immovable
  (SLEEP: cannot initiate or accept), counts 0–3 (paper's range).
- N = 50 and N = 100. Sortedness = 100·(1 − monotonicityError/(N−1)),
  monotonicity error = adjacent inversions, recorded after each engine
  step (one full sweep). DG via the repo's DelayedGratificationCalculator.

## Headlines (N=50; N=100 agrees in direction)
1. **FIBONACCI is the most frozen-robust algotype in the engine.**
   Movable frozen: sorts fully in 100%/100%/97% of trials at 1/2/3 frozen
   (mean final error 0.00/0.00/0.03), vs BUBBLE 100%/55%/19% (error up to
   1.03) and SELECTION 6%/0%/0% (error up to 2.68). Immovable: FIBONACCI
   also has the lowest final error at every count (1.14/2.20/3.27 vs
   BUBBLE 1.81/3.46/4.93, SELECTION 6.08/11.07/13.81).
2. **INSERTION has a catastrophic single-point failure.** One movable
   frozen cell drops full-sort rate to 8% with mean final error 11.13
   (N=100: 6%, error 25.05). Mechanism: InsertionSortingCell only moves
   when its entire left prefix is sorted, so one frozen cell blocks every
   cell to its right. The paper reports insertion movable-1 error of 0.5;
   this implementation does not reproduce that.
3. **The disorder hump is real, but DG does not scale with frozen count
   here.** Mean max sortedness drop from peak: BUBBLE ~9.5 pts, FIBONACCI
   ~5.5, SELECTION ~2.5, INSERTION ~0.3. But mean DG total is flat-to-
   falling as frozen count rises for BUBBLE (23.2 → 22.1 movable) and
   SELECTION (24.0 → 20.9); only FIBONACCI movable rises slightly
   (16.6 → 18.2, events 2.94 → 3.36). The paper's context-sensitive DG
   increase for bubble/insertion is not reproduced at this granularity.
4. **DG scale mismatch:** repo calculator sums per-event ratios over a
   per-sweep trajectory, yielding totals of ~16–24 (N=50) vs the paper's
   0.24–1.19. Absolute values are not comparable to the paper; only
   within-engine comparisons are meaningful until the metric is reconciled
   (related to issue #183).

## Caveats
- Trajectory recorded per engine sweep, not per swap; intra-sweep dips are
  invisible, which likely suppresses DG events vs the paper's per-step probe.
- Sequential engine execution (spec validation used a parallel model).
- Pure populations only; chimeric mixes not yet swept.

## Reproducing
Compile the engine (PR #187 branch or later), then compile and run
`FrozenSweep.java` against the built classes. It writes `sweep-n50.csv`
and `sweep-n100.csv` (unsplit) to the working directory. Runtime is a
few minutes on one core.
