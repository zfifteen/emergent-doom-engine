# Documentation Index

This directory contains the comprehensive documentation for the Emergent Doom Engine (EDE), including research findings, implementation details, experimental lab notes, and theoretical background.

## Table of Contents

- [Core Documentation](#core-documentation)
- [Directory Overview](#directory-overview)
  - [archive/](archive/) - Historical reviews and fix summaries
  - [findings/](findings/) - Experimental results and scaling analysis
  - [implementation/](implementation/) - Technical debt and gap analysis
  - [lab/](lab/) - Active research and exploratory scripts
  - [requirements/](requirements/) - System specifications and test requirements
  - [theory/](theory/) - Academic foundation and reference papers

---

## Core Documentation

The following documents provide high-level context for the current state of the project:

- **[MIGRATION_CELL_ARCHITECTURE.md](MIGRATION_CELL_ARCHITECTURE.md)**: **NEW** - Comprehensive guide for migrating from position-based to cell-based algotype architecture (PR #113). Essential reading for understanding the current codebase.
- **[MIGRATION_v2.0.md](MIGRATION_v2.0.md)**: Guidance for upgrading from per-cell threading to batch-level parallelism.
- **[CLUSTERING_VS_FITNESS_EXPERIMENT.md](CLUSTERING_VS_FITNESS_EXPERIMENT.md)**: The flagship factorization experiment (clustering vs fitness), run by the jar's main class.
- **[FACTOR-LOCALIZATION-EXPLAINED.md](FACTOR-LOCALIZATION-EXPLAINED.md)**: Accessible explanation of factor localization; the companion investigation is **[FACTOR-LOCALIZATION-INVESTIGATION.md](FACTOR-LOCALIZATION-INVESTIGATION.md)**.
- **[algotypes/fibonacci_jump_sort_spec.md](algotypes/fibonacci_jump_sort_spec.md)**: The Fibonacci Jump Sort algotype specification. §5.4 carries the engine reproduction of its validation (issue #183); the frozen-cell sweep findings land with PR #188 in findings/frozen-cell-sweep-001/.
- **[REQUIREMENTS_GAP_ANALYSIS.md](requirements/REQUIREMENTS_GAP_ANALYSIS.md)**: An audit of the current Java implementation against the core requirements, identifying blockers for upcoming features.
- **[CLUSTERING_PRIMITIVE_SPEC.md](requirements/CLUSTERING_PRIMITIVE_SPEC.md)**: Specification for using clustering as a computational primitive in non-sorting applications.
- **[METRIC_DASHBOARD_BASELINE.md](findings/METRIC_DASHBOARD_BASELINE.md)**: Baseline definitions for performance and emergence metrics.
- **[factorization_ui_requirements.md](requirements/factorization_ui_requirements.md)**: Requirements for the experimental factorization visualization interface.

## Directory Overview

### [archive/](archive/)
Contains historical documentation, pull request reviews, and summaries of past critical fixes.
- **CODE_REVIEW_PR50.md**: Detailed review of the threading model refactor.
- **CRITICAL_FIXES_SUMMARY.md**: Overview of essential bug fixes applied during early development.

### [findings/](findings/)
The primary repository for experimental data and analysis reports.
- **[README.md](findings/README.md)**: Main index of all conducted experiments.
- **factorization-exp-001/ to factorization-exp-004/**: Individual folders containing artifacts for each major factorization experiment.

### [algotypes/](algotypes/)
Specifications for individual algotypes.
- **fibonacci_jump_sort_spec.md**: Fibonacci Jump Sort (see Core Documentation above).

### [hypotheses/](hypotheses/)
Validation protocols for the project's working hypotheses.
- **hypothesis1_validation_protocol.md**: Protocol for the H1 clustering hypothesis.

### [primitives/](primitives/)
Primitive-level specifications that build on the requirements documents.
- **clustering_primitive_spec.md**: Extends [requirements/CLUSTERING_PRIMITIVE_SPEC.md](requirements/CLUSTERING_PRIMITIVE_SPEC.md) with a non-sorting proxy validation harness.

### [implementation/](implementation/)
Technical implementation details and roadmap tracking.
- **REFACTOR_PLAN_FACTORIZATION.md**: Refactor plan for the factorization subsystem. (The older GAPS-CLAUDE.md gap tracking lives in [archive/](archive/).)

### [lab/](lab/)
Exploratory research, draft algorithms, and "work-in-progress" experiments that haven't yet been formalized into the findings directory.
- **distributed_euclidean_remaindercell.md**: Early drafts of the distributed factorization algorithm.
- **experiment-095/**: Wave-CRISPR-Signal PAM detection experiment applying emergent sorting to wavelet-leader features for bioinformatics domain validation.

### [requirements/](requirements/)
Formal specifications that define how the engine should behave.
- **[REQUIREMENTS.md](requirements/REQUIREMENTS.md)**: The "ground truth" specification for the Emergent Doom Engine.
- **SwapEngineTestSpec.md**: Detailed requirements for verifying the swap mechanics.

### [theory/](theory/)
The academic and theoretical foundation for the project.
- **[2401.05375v1.md](theory/2401.05375v1.md)**: Markdown summary of the core research paper "Sorting as a Model of Morphogenesis".
- **2401.05375v1.pdf**: The original research paper by Zhang, Goldstein, and Levin.

## Recent Changes

### December 2026
- **Fibonacci algotype integrated into the engine** (PR #187): the FIBONACCI case previously ran bubble behavior in disguise; it now has a real cell and Fibonacci-distance neighborhood views. Frozen-cell delayed-gratification sweep in findings/frozen-cell-sweep-001/ (PR #188, issue #181); validation reproduction in the spec's §5.4 (PR #191, issue #183).
- **Real comparison counting** (PR #189): trajectory exports now carry measured comparison counts instead of the retired heuristic and its warning line (issue #182).
- **Build modernization** (PR #190): Java 21, JUnit 5.11.3, commons-math3 replaced by in-repo statistics, one runnable main class, lab experiment out of the shipped jar (issues #184, #185).
- **Documentation consolidation** (issue #186): this index completed (factorization, factor-localization, algotypes, hypotheses, primitives entries), the January 2026 findings-organization reports moved to [archive/](archive/), and the archived Fibonacci implementation write-up banner-marked as superseded.

### Cell Architecture Refactor (January 2026)
PR [#113](https://github.com/zfifteen/emergent-doom-engine/pull/113) implemented a clean break refactoring from position-based to cell-based algotype binding. This fundamental architectural change achieves Levin-aligned morphogenetic clustering semantics. See [MIGRATION_CELL_ARCHITECTURE.md](MIGRATION_CELL_ARCHITECTURE.md) for migration guidance.

**Key Changes:**
- Algotypes are now intrinsic cell properties that travel WITH cells during swaps
- New cell hierarchy: `AbstractCell` → `AbstractSortingCell` → concrete implementations
- Replaced `PercentageAlgotypeProvider` with `SortingCellFactory`
- Replaced `SynchronousExecutionEngine` with `CellBasedExecutionEngine`
- Produces characteristic 18.30% aggregation variance signature matching Levin research

### Snapshot Metadata Guardrails (January 2026)
- Skip invalid algotype labels when computing snapshot type distributions to avoid export-time crashes when metadata is unavailable.

---
*Last updated: December 17, 2026*
