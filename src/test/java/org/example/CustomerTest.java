package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {
    private Customer customer(int age, int points) {
        return new Customer("C1", age, CustomerTier.REGULAR, points, false);
    }

    @Test
    void acceptsAge0() {
        assertEquals(0, customer(0, 0).getAge());
    }

    @Test
    void acceptsAge1() {
        assertEquals(1, customer(1, 0).getAge());
    }

    @Test
    void acceptsAge119() {
        assertEquals(119, customer(119, 0).getAge());
    }

    @Test
    void acceptsAge120() {
        assertEquals(120, customer(120, 0).getAge());
    }

    @Test
    void rejectsNegativeAge() {
        assertThrows(IllegalArgumentException.class, () -> customer(-1, 0));
    }

    @Test
    void rejectsAgeAboveMaximum() {
        assertThrows(IllegalArgumentException.class, () -> customer(121, 0));
    }

    @Test
    void clampsNegativeLoyaltyPoints() {
        assertEquals(0, customer(21, -5).getLoyaltyPoints());
    }

}
