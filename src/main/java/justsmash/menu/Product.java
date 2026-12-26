package justsmash.menu;

import java.math.BigDecimal;

/** One thing on the menu. The picture is a file in the "pictures" resources folder. */
public record Product(String name, BigDecimal price, String picture) {

    public Product(String name, String price, String picture) {
        this(name, new BigDecimal(price), picture);
    }
}
