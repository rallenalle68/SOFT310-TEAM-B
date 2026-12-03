package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class OrderProcessorTest {

    private final OrderProcessor processor =
            new OrderProcessor(new DiscountService(), new ShippingService());

    private Customer normalCustomer() {
        return new Customer("C1", 30, CustomerTier.REGULAR, 0, false);
    }

    /**
     * Inputs: 2 x ELECTRONICS $20.00, DOMESTIC, no discount
     * Output: 58.20
     */
    @Test
    public void testNormalOrder() throws OrderProcessingException {
        Order order = new Order("O1", normalCustomer(), "DOMESTIC");
        order.addItem(new Item("A", "ELECTRONICS", 20.00, false), 2);
        assertEquals(58.20, processor.processOrder(order), 0.001);
    }

    /**
     * Inputs: 2 x GROCERY $20.00, DOMESTIC, no discount
     * Output: 55.00
     */
    @Test
    public void testGroceryIsTaxFree() throws OrderProcessingException {
        Order order = new Order("O2", normalCustomer(), "DOMESTIC");
        order.addItem(new Item("G", "GROCERY", 20.00, false), 2);
        assertEquals(55.00, processor.processOrder(order), 0.001);
    }

    /**
     * Inputs: 1 x ELECTRONICS $100.00 + 1 x GROCERY $50.00, DOMESTIC, no discount
     * Output: 158.00
     */
    @Test
    public void testMixedOrder() throws OrderProcessingException {
        Order order = new Order("O3", normalCustomer(), "DOMESTIC");
        order.addItem(new Item("A", "ELECTRONICS", 100.00, false), 1);
        order.addItem(new Item("G", "GROCERY", 50.00, false), 1);
        assertEquals(158.00, processor.processOrder(order), 0.001);
    }

    /**
     * Inputs: 1 x ELECTRONICS $100.00, DOMESTIC, 100 loyalty points (5% discount)
     * Output: 112.60
     */
    @Test
    public void testDiscountedOrder() throws OrderProcessingException {
        Customer customer = new Customer("C2", 30, CustomerTier.REGULAR, 100, false);
        Order order = new Order("O4", customer, "DOMESTIC");
        order.addItem(new Item("A", "ELECTRONICS", 100.00, false), 1);
        assertEquals(112.60, processor.processOrder(order), 0.001);
    }

    /**
     * Inputs: 2 x ELECTRONICS $20.00, DOMESTIC, 0 loyalty points
     * Output: customer has 5 loyalty points
     */
    @Test
    public void testLoyaltyPoints() throws OrderProcessingException {
        Customer customer = normalCustomer();
        Order order = new Order("O5", customer, "DOMESTIC");
        order.addItem(new Item("A", "ELECTRONICS", 20.00, false), 2);
        processor.processOrder(order);
        assertEquals(5, customer.getLoyaltyPoints());
    }

    /**
     * Inputs: 1 x ELECTRONICS $20.00, DOMESTIC
     * Output: order is processed
     */
    @Test
    public void testOrderMarkedProcessed() throws OrderProcessingException {
        Order order = new Order("O6", normalCustomer(), "DOMESTIC");
        order.addItem(new Item("A", "ELECTRONICS", 20.00, false), 1);
        processor.processOrder(order);
        assertTrue(order.isProcessed());
    }

    /**
     * Inputs: order with no items
     * Output: OrderProcessingException
     */
    @Test
    public void testEmptyOrder() {
        Order order = new Order("O7", normalCustomer(), "DOMESTIC");
        assertThrows(OrderProcessingException.class, () -> processor.processOrder(order));
    }

    /**
     * Inputs: same order processed twice
     * Output: OrderProcessingException
     */
    @Test
    public void testProcessedTwice() throws OrderProcessingException {
        Order order = new Order("O8", normalCustomer(), "DOMESTIC");
        order.addItem(new Item("A", "ELECTRONICS", 20.00, false), 1);
        processor.processOrder(order);
        assertThrows(OrderProcessingException.class, () -> processor.processOrder(order));
    }
}
