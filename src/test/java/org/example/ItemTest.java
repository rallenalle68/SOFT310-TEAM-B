package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ItemTest {
    private Item item(double price) {
        return new Item("P1", "GROCERY", price, false);
    }

    @Test
    void rejectsNegativePrice() {
        assertThrows(IllegalArgumentException.class, () -> item(-0.01));
    }

    @Test
    void rejectsZeroPrice() {
        assertThrows(IllegalArgumentException.class, () -> item(0.0));
    }

    @Test
    void acceptsPositiveBoundaryPrice() {
        assertEquals(0.01, item(0.01).getUnitPrice(), 1e-9);
    }

    @Test
    void storesValidItemAttributes() {
        Item product = item(100.0);
        assertEquals(100.0, product.getUnitPrice(), 1e-9);
        assertEquals("P1", product.getSku());
        assertEquals("GROCERY", product.getCategory());
        assertFalse(product.isClearance());
    }

}
