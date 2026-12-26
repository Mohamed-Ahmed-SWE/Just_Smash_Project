package justsmash;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** The products a customer chose. The totals are always calculated from them, so they cannot go wrong. */
public class Order {
    public static final int MAX_QUANTITY = 20;
    private static final BigDecimal TAX_RATE = new BigDecimal("0.14");

    private final Map<Product, Integer> quantities = new LinkedHashMap<>();

    /** Sets how many of a product the customer wants. Zero removes the product. */
    public void setQuantity(Product product, int quantity) {
        if (quantity < 0 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("The quantity must be from 0 to " + MAX_QUANTITY);
        }
        if (quantity == 0) {
            quantities.remove(product);
        } else {
            quantities.put(product, quantity);
        }
    }

    public Map<Product, Integer> getQuantities() {
        return Collections.unmodifiableMap(quantities);
    }

    public boolean isEmpty() {
        return quantities.isEmpty();
    }

    public void clear() {
        quantities.clear();
    }

    public BigDecimal getSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Map.Entry<Product, Integer> line : quantities.entrySet()) {
            subtotal = subtotal.add(priceOf(line.getKey(), line.getValue()));
        }
        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTax() {
        return getSubtotal().multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotal() {
        return getSubtotal().add(getTax());
    }

    public static BigDecimal priceOf(Product product, int quantity) {
        return product.price().multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }
}
