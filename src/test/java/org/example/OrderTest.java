package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrderTest {
    private final Customer customer = new Customer("C1", 21, CustomerTier.REGULAR, 0, false);
    private final Order order = new Order("O1", customer, "DOMESTIC");
    private final Item item = new Item("P1", "GROCERY", 10.0, false);

    @Test
    void acceptsQuantity1() {
        order.addItem(item, 1);
        assertEquals(1, order.getItems().get(item).intValue());
    }

    @Test
    void acceptsQuantity2() {
        order.addItem(item, 2);
        assertEquals(2, order.getItems().get(item).intValue());
    }

    @Test
    void acceptsQuantity49() {
        order.addItem(item, 49);
        assertEquals(49, order.getItems().get(item).intValue());
    }

    @Test
    void acceptsQuantity50() {
        order.addItem(item, 50);
        assertEquals(50, order.getItems().get(item).intValue());
    }

    @Test
    void rejectsZeroQuantity() {
        assertThrows(IllegalArgumentException.class, () -> order.addItem(item, 0));
        assertTrue(order.getItems().isEmpty());
    }

    @Test
    void rejectsNegativeQuantity() {
        assertThrows(IllegalArgumentException.class, () -> order.addItem(item, -1));
        assertTrue(order.getItems().isEmpty());
    }

    @Test
    void rejectsQuantityAboveMaximum() {
        assertThrows(IllegalArgumentException.class, () -> order.addItem(item, 51));
        assertTrue(order.getItems().isEmpty());
    }

    @Test
    void accumulatesRepeatedItem() {
        order.addItem(item, 2);
        order.addItem(item, 3);
        assertEquals(5, order.getItems().get(item).intValue());
    }

    @Test
    void invalidAdditionPreservesExistingQuantity() {
        order.addItem(item, 2);
        assertThrows(IllegalArgumentException.class, () -> order.addItem(item, 51));
        assertEquals(2, order.getItems().get(item).intValue());
    }

}
