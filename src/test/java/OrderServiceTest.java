import static org.junit.jupiter.api.Assertions.*;

import net.jqwik.api.*;
import net.jqwik.api.constraints.Positive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {
    OrderService service = new OrderService();

    @ParameterizedTest
    @CsvSource({"99.99, 0", "100.00, 10", "500.00, 50", "500.01, 100"})
    void testLoyaltyPoints(double amount, int expected) {
        assertEquals(expected, service.calculateLoyaltyPoints(amount));
    }

    @Test
    void testNegativeAmountException() {
        assertThrows(IllegalArgumentException.class, () -> {service.applyDiscount(-10.0, "GOLD");
        });
    }

    @Property
    void discountNeverIncreasesPrice(@ForAll @Positive double amount) {
        assertTrue(service.applyDiscount(amount, "GOLD") <= amount);
    }
}