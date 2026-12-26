package justsmash.order;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** A tax that is a percentage of the subtotal. */
public record PercentTax(int percent) implements TaxRule {

    @Override
    public BigDecimal taxOn(BigDecimal subtotal) {
        return subtotal.multiply(BigDecimal.valueOf(percent, 2)).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String label() {
        return "Tax (" + percent + "%)";
    }
}
