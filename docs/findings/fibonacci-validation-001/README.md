# Fibonacci validation reproduction (issue #183)

Engine rerun of the Fibonacci spec §5 protocol, 2026-12-17, against the
Fibonacci integration branch (PR #187). Results and reconciliation are in
§5.4 of `docs/algotypes/fibonacci_jump_sort_spec.md`.

- `FibValidation.java` — standalone harness (compile against the built
  engine classes; prints the CSV to stdout and the statistics summary to
  stderr). Paired seeds 20000+trial, N = 50, 100 trials, 0 and 2 movable
  frozen cells, all four algotypes.
- `fib-validation.csv` — per-trial swap counts and completion flags
  (800 rows).
