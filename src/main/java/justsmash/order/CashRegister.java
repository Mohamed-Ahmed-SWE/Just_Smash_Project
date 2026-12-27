package justsmash.order;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import justsmash.menu.Product;

/** Runs one order at a time, and tells its listeners after every change. It knows nothing about the windows. */
public class CashRegister {
    private final Order order;
    private final Clock clock;
    private final List<OrderListener> listeners = new ArrayList<>();
    private Purchase purchase;  // null until the first item is chosen
    private boolean totalReady; // the receipt is printed only after the total

    public CashRegister(TaxRule taxRule, Clock clock) {
        this.order = new Order(taxRule);
        this.clock = clock;
    }

    public void addListener(OrderListener listener) {
        listeners.add(listener);
    }

    public Order getOrder() {
        return order;
    }

    public boolean isTotalReady() {
        return totalReady;
    }

    public void changeQuantity(Product product, int quantity) {
        order.setQuantity(product, quantity);
        totalReady = false;
        if (purchase == null) {
            purchase = Purchase.startedAt(LocalDateTime.now(clock));
        }
        tellListeners();
    }

    public void calculateTotal() {
        if (order.isEmpty()) {
            throw new IllegalStateException("You haven't selected any item");
        }
        totalReady = true;
        tellListeners();
    }

    public void startNewOrder() {
        order.clear();
        purchase = null;
        totalReady = false;
        listeners.forEach(OrderListener::orderCleared);
        tellListeners();
    }

    public String writeReceipt() {
        if (order.isEmpty()) {
            return "";
        }
        Receipt receipt = totalReady ? new FinalReceipt(purchase) : new DraftReceipt(purchase);
        return receipt.write(order);
    }

    private void tellListeners() {
        listeners.forEach(OrderListener::orderChanged);
    }
}
