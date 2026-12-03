# Test Coverage Report (Issue #34)

Owner: Kieron Kankam
Measured: 3 December 2026, on branch `kieron-coverage-report` (main + this PR)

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
| **Total** | **38** | **0** | **0** |

## 3. Coverage results

| Class | Lines | Branches | Instructions | Methods |
|---|---|---|---|---|
| `DiscountService` | 29/29 (100%) | 26/26 (100%) | 126/126 (100%) | 2/2 |
| `OrderProcessor` | 31/31 (100%) | 10/10 (100%) | 146/146 (100%) | 2/2 |
| `ShippingService` | 10/15 (67%) | 6/10 (60%) | 44/56 (79%) | 2/2 |
| `Order` | 17/20 (85%) | 2/4 (50%) | 64/76 (84%) | 8/10 |
| `Customer` | 13/16 (81%) | 2/4 (50%) | 41/53 (77%) | 6/8 |
| `Item` | 10/12 (83%) | 1/2 (50%) | 28/36 (78%) | 4/5 |
| `CustomerTier` | 5/5 (100%) | n/a | 27/27 (100%) | 1/1 |
| `OrderProcessingException` | 2/2 (100%) | n/a | 4/4 (100%) | 1/1 |
| **Total** | **117/130 (90.0%)** | **47/56 (83.9%)** | **480/524 (91.6%)** | **26/31 (83.9%)** |

### Against the targets from the progress presentation

| Target | Planned | Achieved |
|---|---|---|
| Statement coverage of core functions | 100% | **Met** for `calculateDiscountPercentage` and `processOrder`. `calculateShippingCost` is at 67% |
| Branch coverage of core functions | 100% of feasible branches | **Met** for `calculateDiscountPercentage` and `processOrder`. `calculateShippingCost` is at 60% |
| Loop coverage | Entry, iterations and exit | **Met** for every loop in the code (section 4) |
| All passing | — | 38/38 pass |

## 4. Loop coverage (checked by hand)

| Loop | 0 iterations | 1 iteration | 2 or more iterations |
|---|---|---|---|
| `DiscountService` bulk item count | `testEmptyOrderSkipsBulkLoop` | `testBulk20ItemsFivePercent` | `testBulkCountsAcrossMultipleItems` |
| `OrderProcessor` subtotal loop | Infeasible: an empty order throws before the loop (`testEmptyOrder`) | `testNormalOrder` | `testMixedOrder` |
| `OrderProcessor` taxable amount loop | Infeasible: same guard | `testNormalOrder` | `testMixedOrder` |

## 5. What is not covered yet, and who owns it

| Class | Missed code | Test that would cover it | Issue |
|---|---|---|---|
| `ShippingService` | `REGIONAL` case, `INTERNATIONAL` case, unknown zone exception, free-shipping check for a non-domestic order over $150 | Shipping tests: each zone, unknown zone, $49.99 / $50 / $149.99 / $150 boundaries | #31 (Justice) |
| `Order` | `addItem` with quantity 0 or 51 (exception), `getOrderId`, `setExpressFee` | Quantity boundaries 0, 1, 50, 51; express fee added to shipping | #32 (Omar), #31 |
| `Customer` | Age below 0 or above 120 (exception), `getId`, `setTier` | Age boundaries -1, 0, 120, 121 | #32 (Omar) |
| `Item` | Price of 0 or less (exception), `getSku` | Price boundaries 0, 0.01 | #32 (Omar) |

Once #31 and #32 are merged, all four classes should reach full line and branch coverage. `ShippingService` is the only core function still below target, so #31 is the priority before the final presentation.

## 6. Observations

- The two most complex functions, `calculateDiscountPercentage` (13 decision points, 26 branches) and `processOrder` (5 decision points including its 2 loops, 10 branches), are fully covered.
- All of the uncovered code is input validation or a shipping zone other than `DOMESTIC`. Every current test ships domestically, so the shipping tests are the gap, not a weakness in the tests that exist.
- The zero-iteration case of the `OrderProcessor` loops cannot be reached because `processOrder` rejects an empty order first. That is a design guard, and the report should list it as infeasible rather than missing.
- No test has failed so far, so the suite has found no defects in the paths it covers.
