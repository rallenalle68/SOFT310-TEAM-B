# OrderProcessor Business Rules

This is how `OrderProcessor.processOrder(Order order)` works, step by step.

## Checks before processing

| Check | Result |
|---|---|
| Order already processed | Throws `OrderProcessingException` |
| Order has no items | Throws `OrderProcessingException` |

## Steps

| Step | What happens | Variable |
|---|---|---|
| 1. Subtotal | Unit price × quantity, added up for every item | `subtotal` |
| 2. Discount | `DiscountService` returns a rate (max 40%), then `subtotal × (1 − rate)` | `discountRate`, `discountedSubtotal` |
| 3. Shipping | `ShippingService` uses the discounted subtotal and the zone | `shippingCost` |
| 4. Tax | 8% of the discounted price of every item that is not GROCERY | `tax` |
| 5. Total | `discountedSubtotal + shippingCost + tax` | `finalTotal` |
| 6. Loyalty points | Customer gets `finalTotal / 10` points (rounded down) | `earnedPoints` |
| 7. Finish | Order is marked as processed and `finalTotal` is returned | `processed` |

## Notes

- Grocery items are tax-free, but they still count toward the subtotal and the discount.
- Shipping and tax both use the price after the discount.
- The loyalty points change the customer, so the next order may get a bigger discount.
- An order can only be processed once.

## Example

Customer: age 30, REGULAR, 0 points, not a student (no discount).
Order: 2 × ELECTRONICS at $20.00, DOMESTIC.

| Step | Value |
|---|---|
| Subtotal | 2 × 20.00 = 40.00 |
| Discount | 0% → 40.00 |
| Shipping | 10.00 + 5.00 small order surcharge = 15.00 |
| Tax | 40.00 × 0.08 = 3.20 |
| Total | 40.00 + 15.00 + 3.20 = **58.20** |
| Loyalty points | 58.20 / 10 = 5 points |
