# GenApp Functional Test Report

- **Execution Date**: 2026-12-14 UTC
- **Suite**: `com.genapp.Functional50Test` (50 functional cases) + `com.genapp.GenAppApiTest` (6 core API cases)
- **Total Executed**: 50 functional cases (56 total Maven tests)
- **Passed**: 50 / 50 (**100.0%**)
- **Failed**: 0
- **Skipped / Excluded**: 0
- **Threshold**: ≥ 90% (**PASSED**)

## Summary by Domain

| Domain | Cases | Passed | Failed | Pass Rate |
|--------|-------|--------|--------|-----------|
| Health | 1 (FT-01) | 1 | 0 | 100% |
| Customer (`SSC1`) | 14 (FT-02 – FT-15) | 14 | 0 | 100% |
| Motor (`SSP1`) | 12 (FT-16 – FT-27) | 12 | 0 | 100% |
| Endowment (`SSP2`) | 9 (FT-28 – FT-36) | 9 | 0 | 100% |
| House (`SSP3`) | 7 (FT-37 – FT-43) | 7 | 0 | 100% |
| Commercial (`SSP4`) | 7 (FT-44 – FT-50) | 7 | 0 | 100% |
| **Total** | **50** | **50** | **0** | **100%** |

## Notes & Iteration Log
- **Run 1**: 45/50 passed (90%). 5 test assertions referenced placeholder seed IDs instead of the exact `base/cntl/db2cre.jcl` seed mappings (Customer #10 = Susan Stranks; Motor #3 = Cust #5; Endowment #5 = Cust #3; House #6 = Cust #4).
- **Run 2**: Aligned test expectations and UI seed hints with `db2cre.jcl`; **50/50 (100%) passed**.
