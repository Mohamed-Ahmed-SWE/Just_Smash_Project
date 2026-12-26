package justsmash;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/** Writes an order as text. Every line has the same width, so the prices stay under each other. */
public class Receipt {
    public static final int WIDTH = 40;
    private static final String STARS = "*".repeat(WIDTH) + "\n";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm:ss a", Locale.ENGLISH);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEEE, dd-MM-yyyy", Locale.ENGLISH);

    private final int purchaseId = ThreadLocalRandom.current().nextInt(15020, 95820);
    private final LocalDateTime createdAt;

    public Receipt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /** The items of the order, and the totals too when the cashier asked for them. */
    public String write(Order order, boolean withTotals) {
        StringBuilder text = new StringBuilder();
        text.append("*".repeat(14)).append(" Just Smash ").append("*".repeat(14)).append("\n");
        text.append("Time: ").append(TIME.format(createdAt)).append("\n");
        text.append("Date: ").append(DATE.format(createdAt)).append("\n");
        text.append("Purchase Id: ").append(purchaseId).append("\n").append(STARS);
        text.append(line("Item Name:", "Price$"));

        int number = 1;
        for (Map.Entry<Product, Integer> item : order.getQuantities().entrySet()) {
            Product product = item.getKey();
            int quantity = item.getValue();
            text.append(line(number + ". " + product.name() + " x" + quantity,
                    Order.priceOf(product, quantity).toPlainString()));
            number++;
        }
        if (withTotals) {
            text.append("\n").append(STARS);
            text.append(line("Sub Total:", order.getSubtotal()));
            text.append(line("Tax (14%):", order.getTax()));
            text.append(line("Total:", order.getTotal()));
            text.append(STARS);
        }
        return text.toString();
    }

    private static String line(String label, BigDecimal amount) {
        return line(label, amount.toPlainString());
    }

    private static String line(String label, String value) {
        int spaces = Math.max(1, WIDTH - label.length() - value.length());
        return label + " ".repeat(spaces) + value + "\n";
    }
}
