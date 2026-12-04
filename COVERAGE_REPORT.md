# Test Coverage Report (Issue #34)

Owner: Kieron Kankam
Measured: 4 December 2026, on branch `kieron-coverage-report` (main, including #39, plus this PR)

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
| **Total** | **58** | **0** | **0** |

## 3. Coverage results

| Class | Lines | Branches | Instructions | Methods |
|---|---|---|---|---|
| `DiscountService` | 29/29 (100%) | 26/26 (100%) | 126/126 (100%) | 2/2 |
| `OrderProcessor` | 31/31 (100%) | 10/10 (100%) | 146/146 (100%) | 2/2 |
| `ShippingService` | 10/15 (67%) | 6/10 (60%) | 44/56 (79%) | 2/2 |
| `Order` | 18/20 (90%) | 4/4 (100%) | 69/76 (91%) | 8/10 |
| `Customer` | 14/16 (88%) | 4/4 (100%) | 46/53 (87%) | 6/8 |
| `Item` | 12/12 (100%) | 2/2 (100%) | 36/36 (100%) | 5/5 |
| `CustomerTier` | 5/5 (100%) | n/a | 27/27 (100%) | 1/1 |
| `OrderProcessingException` | 2/2 (100%) | n/a | 4/4 (100%) | 1/1 |
| **Total** | **121/130 (93.1%)** | **52/56 (92.9%)** | **498/524 (95.0%)** | **27/31 (87.1%)** |

### Against the targets from the progress presentation

| Target | Planned | Achieved |
|---|---|---|
| Statement coverage of core functions | 100% | **Met** for `calculateDiscountPercentage` and `processOrder`. `calculateShippingCost` is at 67% |
| Branch coverage of core functions | 100% of feasible branches | **Met** for `calculateDiscountPercentage` and `processOrder`. `calculateShippingCost` is at 60% |
| Loop coverage | Entry, iterations and exit | **Met** for every loop in the code (section 4) |
| All passing | — | 58/58 pass |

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
| `Order` | `getOrderId`, `setExpressFee` | An express-fee shipping test would cover `setExpressFee` | #31 (Justice) |
| `Customer` | `getId`, `setTier` | Simple getters and setters, not used by any business rule | none needed |

The validation tests from #32 brought every branch in `Order`, `Customer` and `Item` to 100%, including the out-of-range quantity, age and price exceptions. The only branches still missed in the whole system (4 of 56) are all in `ShippingService`, so #31 is the last thing needed to hit the 100% branch target before the final presentation.

## 6. Observations

- The two most complex functions, `calculateDiscountPercentage` (13 decision points, 26 branches) and `processOrder` (5 decision points including its 2 loops, 10 branches), are fully covered.
- Every remaining gap is a shipping zone other than `DOMESTIC` or a trivial getter or setter. Every current test ships domestically, so the shipping tests are the gap, not a weakness in the tests that exist.
- The zero-iteration case of the `OrderProcessor` loops cannot be reached because `processOrder` rejects an empty order first. That is a design guard, and the report should list it as infeasible rather than missing.
- No test has failed so far, so the suite has found no defects in the paths it covers.
