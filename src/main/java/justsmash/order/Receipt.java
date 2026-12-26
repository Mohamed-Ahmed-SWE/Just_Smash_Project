package justsmash.order;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import justsmash.menu.Product;

/**
 * Writes an order as text. Every receipt has the same top and items, and each kind of receipt decides how it
 * ends. Every line has the same width, so the prices stay under each other.
 */
public abstract class Receipt {
    public static final int WIDTH = 40;
    protected static final String STARS = "*".repeat(WIDTH) + "\n";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm:ss a", Locale.ENGLISH);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEEE, dd-MM-yyyy", Locale.ENGLISH);

    private final Purchase purchase;

    protected Receipt(Purchase purchase) {
        this.purchase = purchase;
    }

    public final String write(Order order) {
        return top() + items(order) + ending(order);
    }

    protected abstract String ending(Order order);

    protected static String line(String label, BigDecimal amount) {
        return line(label, amount.toPlainString());
    }

    private String top() {
        return "*".repeat(14) + " Just Smash " + "*".repeat(14) + "\n"
                + "Time: " + TIME.format(purchase.createdAt()) + "\n"
                + "Date: " + DATE.format(purchase.createdAt()) + "\n"
                + "Purchase Id: " + purchase.id() + "\n"
                + STARS;
    }

    private static String items(Order order) {
        StringBuilder text = new StringBuilder(line("Item Name:", "Price$"));
        int number = 1;
        for (Map.Entry<Product, Integer> item : order.getQuantities().entrySet()) {
            Product product = item.getKey();
            int quantity = item.getValue();
            text.append(line(number + ". " + product.name() + " x" + quantity, Order.priceOf(product, quantity)));
            number++;
        }
        return text.toString();
    }

    private static String line(String label, String value) {
        int spaces = Math.max(1, WIDTH - label.length() - value.length());
        return label + " ".repeat(spaces) + value + "\n";
    }
}
