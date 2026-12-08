# Control-Flow and Data-Flow Analysis

Owner: Kieron Kankam
Covers the three core functions: `OrderProcessor.processOrder`, `DiscountService.calculateDiscountPercentage` and `ShippingService.calculateShippingCost`.

Node numbers match the diagrams in `docs/cfg/` (`.png` for slides, `.dot` source to re-render with Graphviz: `dot -Tpng file.dot -o file.png`). Each node is labelled with the source lines it stands for (for example `L27`).

**Method.** Cyclomatic complexity V(G) = number of decisions + 1 (equivalently E − N + 2). Basis paths come from the baseline method: pick one ordinary path, then flip one decision at a time. Each basis path is either covered by a named JUnit test or marked infeasible with the reason.

---

## 1. `OrderProcessor.processOrder`

![processOrder CFG](docs/cfg/processOrder.png)

Decisions: node 1 (processed?), node 3 (empty?), node 6 (loop 1), node 9 (loop 2), node 10 (not grocery?).
**V(G) = 5 + 1 = 6** (13 nodes including Exit, 17 edges: 17 − 13 + 2 = 6).

| # | Basis path | Decision flipped | Test |
|---|---|---|---|
| P1 | 1-3-5-6-7-6-8-9-10-11-9-12 | baseline (1 non-grocery item) | `testNormalOrder` |
| P2 | 1-2 | node 1 → T | `testProcessedTwice` |
| P3 | 1-3-4 | node 3 → T | `testEmptyOrder` |
| P4 | 1-3-5-6-7-6-8-9-10-9-12 | node 10 → F (grocery) | `testGroceryIsTaxFree` |
| P5 | 1-3-5-6-8-9-10-11-9-12 | node 6 → F (loop 1 runs 0 times) | **Infeasible**: loop 1 can only run 0 times on an empty order, which node 3 rejects |
| P6 | 1-3-5-6-7-6-8-9-12 | node 9 → F (loop 2 runs 0 times) | **Infeasible**: both loops walk the same item map, so loop 2 cannot skip what loop 1 visited |

**Feasible basis paths: 4/4 covered.** 2 infeasible.

Loop coverage:

| Loop | 0 iterations | 1 iteration | 2 or more |
|---|---|---|---|
| Subtotal loop (node 6) | Infeasible (P5) | `testNormalOrder` | `testMixedOrder` |
| Tax loop (node 9) | Infeasible (P6) | `testNormalOrder` | `testMixedOrder` (also takes both node-10 branches in one run) |

---

## 2. `DiscountService.calculateDiscountPercentage`

![calculateDiscountPercentage CFG](docs/cfg/calculateDiscountPercentage.png)

Decisions: nodes 2, 4, 6 (points), 8, 10 (tier), 12, 14, 15 (age and student), 17, 19 (subtotal), 22 (loop), 23 (clearance), 25 (bulk).
**V(G) = 13 + 1 = 14.**

Baseline path (age 30, REGULAR, 0 points, not a student, subtotal $100, one non-clearance item):
1-2F-4F-6F-8F-10F-12F-14F-17F-19F-21-22T-23T-24-22F-25F-27

| # | Decision flipped | Resulting change to the path | Test |
|---|---|---|---|
| D0 | baseline | as above | `testNoDiscountForBaselineCustomer` |
| D1 | node 2 → T | 2T-3-8 | `testLoyalty1000PointsFifteenPercent` |
| D2 | node 4 → T | 2F-4T-5-8 | `testLoyalty500PointsTenPercent` |
| D3 | node 6 → T | 4F-6T-7-8 | `testLoyalty100PointsFivePercent` |
| D4 | node 8 → T | 8T-9-12 | `testPlatinumTierTenPercentBoost` |
| D5 | node 10 → T | 10T-11-12 | `testGoldTierFivePercentBoost` |
| D6 | node 12 → T | 12T-13-17 | `testAge65SeniorDiscount` |
| D7 | node 14 → T (node 15 F) | 14T-15F-17 | `testAge17NonStudentNoYouthDiscount` |
| D8 | node 15 → T | 14T-15T-16-17 | `testAge17StudentYouthDiscount` |
| D9 | node 17 → T | 17T-18-21 | `testSubtotal500SevenPercent` |
| D10 | node 19 → T | 19T-20-21 | `testSubtotal200ThreePercent` |
| D11 | node 22 → F at once | 21-22F-25 (loop runs 0 times) | `testEmptyOrderSkipsBulkLoop` |
| D12 | node 23 → F | 22T-23F-22 (clearance item skipped) | `testClearanceItemsDoNotCountTowardBulk` |
| D13 | node 25 → T | 25T-26-27 | `testBulk20ItemsFivePercent` |

**Basis paths: 14/14 feasible and covered.** The 40% cap is a `Math.min` call, not a branch; it is checked by `testDiscountCappedAt40Percent` (45% capped to 40%) and `testCombinedDiscountExactlyAtCap`.

Loop coverage (node 22): 0 iterations `testEmptyOrderSkipsBulkLoop`, 1 iteration `testBulk20ItemsFivePercent`, 2 or more `testBulkCountsAcrossMultipleItems`.

---

## 3. `ShippingService.calculateShippingCost`

![calculateShippingCost CFG](docs/cfg/calculateShippingCost.png)

Decisions: node 1 (≥ $150?), node 2 (DOMESTIC?), nodes 4, 6, 8 (switch cases), node 11 (< $50?).
**V(G) = 6 + 1 = 7.**

| # | Basis path | Decision flipped | Test |
|---|---|---|---|
| S1 | 1F-4T-5-11F-13 | baseline (DOMESTIC, $100) | `testDomesticShipping` |
| S2 | 1T-2T-3 | node 1 → T | `testFreeDomesticShippingAt150` |
| S3 | 1T-2F-4F-6T-7-11F-13 | node 2 → F | `testNoFreeShippingForRegionalAt150` |
| S4 | 1F-4F-6T-7-11F-13 | node 4 → F | `testRegionalShipping` |
| S5 | 1F-4F-6F-8T-9-11F-13 | node 6 → F | `testInternationalShipping` |
| S6 | 1F-4F-6F-8F-10 | node 8 → F | `testUnknownShippingZoneThrowsException` |
| S7 | 1F-4T-5-11T-12-13 | node 11 → T | `testSurchargeBelow50` |

**Basis paths: 7/7 feasible and covered.**

Infeasible edge combination: 2F → 4T. Node 2 and node 4 both test "is the zone DOMESTIC" (case-insensitive), so a zone that fails node 2 can never match the DOMESTIC case at node 4.

---

## 4. Data flow: all DU paths

One variable per core function. A DU path runs from a definition (def) to a use with no redefinition in between. c-use = used in a computation, p-use = used in a decision.

### 4.1 `subtotal` in `processOrder`

Defs: L26 (`= 0.0`, node 5), L30 (`+=`, node 7). Uses: L30 c-use (node 7), L34 c-use and L35 c-use (node 8).

| # | DU pair | Path (nodes) | Test |
|---|---|---|---|
| 1 | L26 → L30 | 5-6-7 | `testNormalOrder` |
| 2 | L30 → L30 | 7-6-7 | `testMixedOrder` |
| 3 | L30 → L34 | 7-6-8 | `testNormalOrder` |
| 4 | L30 → L35 | 7-6-8 | `testNormalOrder` |
| 5 | L26 → L34 | 5-6-8 | **Infeasible** (needs 0 loop iterations, see P5) |
| 6 | L26 → L35 | 5-6-8 | **Infeasible** (same reason) |

### 4.2 `totalItemCount` in `calculateDiscountPercentage`

Defs: L46 (`= 0`, node 21), L49 (`+=`, node 24). Uses: L49 c-use (node 24), L53 p-use (node 25, both outcomes).

| # | DU pair | Path (nodes) | Test |
|---|---|---|---|
| 1 | L46 → L49 | 21-22-23-24 | `testBulk20ItemsFivePercent` |
| 2 | L49 → L49 | 24-22-23-24 | `testBulkCountsAcrossMultipleItems` |
| 3 | L49 → L53 (T) | 24-22-25T | `testBulk20ItemsFivePercent` |
| 4 | L49 → L53 (F) | 24-22-25F | `testBulk19ItemsNoDiscount` |
| 5 | L46 → L53 (F) | 21-22-25F | `testEmptyOrderSkipsBulkLoop` (also `testClearanceItemsDoNotCountTowardBulk` via 23F) |
| 6 | L46 → L53 (T) | 21-22-25T | **Infeasible**: the value is still 0, and 0 ≥ 20 is false |

### 4.3 `baseShipping` in `calculateShippingCost`

Defs: L19 (node 5), L22 (node 7), L25 (node 9), L33 (`+=`, node 12). Uses: L33 c-use (node 12), L36 c-use (node 13).

| # | DU pair | Path (nodes) | Test |
|---|---|---|---|
| 1 | L19 → L33 | 5-11T-12 | `testSurchargeBelow50` |
| 2 | L19 → L36 | 5-11F-13 | `testDomesticShipping` |
| 3 | L22 → L33 | 7-11T-12 | `testSurchargeAppliesToRegionalShipping` |
| 4 | L22 → L36 | 7-11F-13 | `testRegionalShipping` |
| 5 | L25 → L33 | 9-11T-12 | `testSurchargeAppliesToInternationalShipping` |
| 6 | L25 → L36 | 9-11F-13 | `testInternationalShipping` |
| 7 | L33 → L36 | 12-13 | `testSurchargeBelow50` |

The free-shipping path (node 3) and the unknown-zone path (node 10) never define `baseShipping`, so they have no DU pairs for it.

---

## 5. Summary

| Function | V(G) | Basis paths covered | Infeasible | DU pairs covered | Infeasible DU |
|---|---|---|---|---|---|
| `processOrder` | 6 | 4/4 | 2 | 4/4 (`subtotal`) | 2 |
| `calculateDiscountPercentage` | 14 | 14/14 | 0 | 5/5 (`totalItemCount`) | 1 |
| `calculateShippingCost` | 7 | 7/7 | 0 | 7/7 (`baseShipping`) | 0 |
| **Total** | 27 | **25/25 feasible (100%)** | 2 | **16/16 feasible (100%)** | 3 |

Every feasible basis path and every feasible DU path is covered by a passing JUnit test. Each infeasible path is listed with the reason it cannot run.
