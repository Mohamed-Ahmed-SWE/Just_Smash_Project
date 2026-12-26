package justsmash.order;

import java.math.BigDecimal;

/** How the tax of an order is calculated. A new kind of tax is a new class, and the order stays the same. */
public interface TaxRule {
    BigDecimal taxOn(BigDecimal subtotal);

    /** The words before the amount, such as "Tax (14%)". */
    String label();
}
