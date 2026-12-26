package justsmash.order;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import justsmash.menu.BurgerMenu;
import justsmash.menu.Product;
import org.junit.jupiter.api.Test;

class CashRegisterTest {
    private static final Product BURGER = new BurgerMenu().products().get(0);
    private final CashRegister register = new CashRegister(new PercentTax(14), Clock.systemUTC());

    @Test
    void tellsItsListenersAboutEveryChange() {
        List<String> news = new ArrayList<>();
        register.addListener(new OrderListener() {
            @Override
            public void orderChanged() {
                news.add("changed");
            }

            @Override
            public void orderCleared() {
                news.add("cleared");
            }
        });
        register.changeQuantity(BURGER, 1);
        register.startNewOrder();
        assertEquals(List.of("changed", "cleared", "changed"), news);
    }

    @Test
    void aChangeAfterTheTotalNeedsANewTotal() {
        assertThrows(IllegalStateException.class, register::calculateTotal);
        register.changeQuantity(BURGER, 1);
        register.calculateTotal();
        assertTrue(register.writeReceipt().contains("Sub Total"));
        register.changeQuantity(BURGER, 2);
        assertFalse(register.isTotalReady());
        assertFalse(register.writeReceipt().contains("Sub Total"));
    }
}
