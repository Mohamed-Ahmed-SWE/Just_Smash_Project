package justsmash;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class OrderTest {
    private static final Product BURGER = Menu.PRODUCTS.get(0);
    private static final Product FRIES = Menu.PRODUCTS.get(8);
    private final Order order = new Order();

    private static BigDecimal money(String amount) {
        return new BigDecimal(amount);
    }

    @Test
    void addsTheTaxToTheTotal() {
        order.setQuantity(BURGER, 2);
        assertEquals(money("240.00"), order.getSubtotal());
        assertEquals(money("33.60"), order.getTax());
        assertEquals(money("273.60"), order.getTotal());
    }

    @Test
    void anEmptyOrderIsZero() {
        assertTrue(order.isEmpty());
        assertEquals(money("0.00"), order.getTotal());
    }

    @Test
    void changingTheQuantityReplacesTheOldOne() {
        order.setQuantity(BURGER, 2);
        order.setQuantity(BURGER, 5);
        assertEquals(money("600.00"), order.getSubtotal());
    }

    @Test
    void removingAProductRemovesItsPrice() {
        order.setQuantity(BURGER, 2);
        order.setQuantity(FRIES, 1);
        order.setQuantity(BURGER, 0);
        assertEquals(money("35.00"), order.getSubtotal());
    }

    @Test
    void refusesQuantitiesOutsideTheLimits() {
        assertThrows(IllegalArgumentException.class, () -> order.setQuantity(BURGER, -1));
        assertThrows(IllegalArgumentException.class, () -> order.setQuantity(BURGER, 21));
        assertTrue(order.isEmpty());
    }

    @Test
    void theReceiptShowsTheTotalsOnlyWhenAsked() {
        order.setQuantity(BURGER, 2);
        Receipt receipt = new Receipt(LocalDateTime.of(2026, 1, 2, 15, 4, 5));
        String items = receipt.write(order, false);
        assertTrue(items.contains("Time: 3:04:05 PM"));
        assertTrue(items.contains("1. Single Smash Classic x2"));
        assertFalse(items.contains("Sub Total"));
        assertTrue(receipt.write(order, true).contains("273.60"));
    }

    @Test
    void everyReceiptLineFitsTheWidth() {
        for (Product product : Menu.PRODUCTS) {
            order.setQuantity(product, Order.MAX_QUANTITY);
        }
        new Receipt(LocalDateTime.now()).write(order, true).lines()
                .forEach(line -> assertTrue(line.length() <= Receipt.WIDTH, line));
    }

    @Test
    void everyProductHasItsOwnNameAndAPicture() {
        Set<String> names = new HashSet<>();
        for (Product product : Menu.PRODUCTS) {
            assertTrue(names.add(product.name()));
            assertTrue(product.price().signum() > 0);
            assertNotNull(getClass().getResource("/pictures/" + product.picture()), product.picture());
        }
        assertEquals(15, names.size());
    }
}
