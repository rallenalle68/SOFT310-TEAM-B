# Test Coverage Report (Issue #34)

Owner: Kieron Kankam
Measured: 4 December 2026, on `main` after all test PRs were merged (#36, #37, #38, #39, #40)

## 1. How coverage is measured

- **Tool:** JaCoCo 0.8.12 through the Gradle `jacoco` plugin, with JUnit 5.10.
- **Scope:** every class in `src/main/java/org/example` except `Main`, which only runs a demo and is not part of the system under test.
- **Run it locally:** `./gradlew test`, then open `build/reports/jacoco/test/html/index.html`.
- **Continuous integration:** `.github/workflows/coverage.yml` runs the suite on every pull request and every push to `main`. It posts the coverage table as a comment on the PR and keeps the HTML report as a downloadable build artifact. The numbers below come from that run.

JaCoCo counter to course term mapping:

| Course term | JaCoCo counter |
|---|---|
| Statement coverage | Line coverage (and instruction coverage, which is finer grained) |
| Branch coverage | Branch coverage (each outcome of every `if`, `else if`, `switch` case and `&&`/`||` operand) |
| Loop coverage | Not reported by JaCoCo; checked by hand against the test cases (section 4) |
| DU-path coverage | Not reported by JaCoCo; traced by hand in the data-flow section of the report |

## 2. Test results

| Test class | Tests | Failures | Errors |
|---|---|---|---|
| `DiscountServiceTest` | 30 | 0 | 0 |
| `OrderProcessorTest` | 8 | 0 | 0 |
| `OrderTest` | 9 | 0 | 0 |
| `CustomerTest` | 7 | 0 | 0 |
| `ItemTest` | 4 | 0 | 0 |
| `ShippingServiceTest` | 13 | 0 | 0 |
| `BoundaryValueAnalysisTest` | 7 | 0 | 0 |
| **Total** | **78** | **0** | **0** |

## 3. Coverage results

| Class | Lines | Branches | Instructions | Methods |
|---|---|---|---|---|
| `DiscountService` | 29/29 (100%) | 26/26 (100%) | 126/126 (100%) | 2/2 |
| `OrderProcessor` | 31/31 (100%) | 10/10 (100%) | 146/146 (100%) | 2/2 |
| `ShippingService` | 15/15 (100%) | 9/10 (90%) | 56/56 (100%) | 2/2 |
| `Order` | 19/20 (95%) | 4/4 (100%) | 73/76 (96%) | 9/10 |
| `Customer` | 14/16 (88%) | 4/4 (100%) | 46/53 (87%) | 6/8 |
| `Item` | 12/12 (100%) | 2/2 (100%) | 36/36 (100%) | 5/5 |
| `CustomerTier` | 5/5 (100%) | n/a | 27/27 (100%) | 1/1 |
| `OrderProcessingException` | 2/2 (100%) | n/a | 4/4 (100%) | 1/1 |
| **Total** | **127/130 (97.7%)** | **55/56 (98.2%)** | **514/524 (98.1%)** | **28/31 (90.3%)** |

### Against the targets from the progress presentation

| Target | Planned | Achieved |
|---|---|---|
| Statement coverage of core functions | 100% | **Met** for `calculateDiscountPercentage`, `processOrder` and `calculateShippingCost` |
| Branch coverage of core functions | 100% of feasible branches | **Met** for `calculateDiscountPercentage` and `processOrder`. `calculateShippingCost` is at 9 of 10 branches (section 5) |
| Loop coverage | Entry, iterations and exit | **Met** for every loop in the code (section 4) |
| All passing | — | 78/78 pass |

## 4. Loop coverage (checked by hand)

| Loop | 0 iterations | 1 iteration | 2 or more iterations |
|---|---|---|---|
| `DiscountService` bulk item count | `testEmptyOrderSkipsBulkLoop` | `testBulk20ItemsFivePercent` | `testBulkCountsAcrossMultipleItems` |
| `OrderProcessor` subtotal loop | Infeasible: an empty order throws before the loop (`testEmptyOrder`) | `testNormalOrder` | `testMixedOrder` |
| `OrderProcessor` taxable amount loop | Infeasible: same guard | `testNormalOrder` | `testMixedOrder` |

## 5. What is not covered yet

| Class | Missed code | Test that would cover it |
|---|---|---|
| `ShippingService` | Free-shipping check with a subtotal of $150 or more in a zone that is not `DOMESTIC` | A `REGIONAL` or `INTERNATIONAL` order of $150 or more (should pay normal shipping) |
| `Order` | `getOrderId` | Simple getter, not used by any business rule |
| `Customer` | `getId`, `setTier` | Simple getters and setters, not used by any business rule |

Restoring the shipping tests in #40 (closing #31) covered every shipping zone, the unknown zone exception, the $50 and $150 boundaries and the express fee. Only 1 of 56 branches is still missed in the whole system.

## 6. Observations

- The three main functions, `calculateDiscountPercentage` (26 branches), `processOrder` (10 branches) and `calculateShippingCost` (10 branches), have every line covered. Only one shipping branch is missed.
- The remaining gaps are one shipping case and three simple getters or setters.
- The zero-iteration case of the `OrderProcessor` loops cannot be reached because `processOrder` rejects an empty order first. That is a design guard, and the report should list it as infeasible rather than missing.
- No test has failed so far, so the suite has found no defects in the paths it covers.
