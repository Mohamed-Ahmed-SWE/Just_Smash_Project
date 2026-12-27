package justsmash.menu;

import java.util.List;

/** The menu of Just Smash. To change a price or add an item, change this list. */
public class BurgerMenu implements Menu {
    private static final List<Product> PRODUCTS = List.of(
            new Product("Single Smash Classic", "120.0", "single-smash-classic.jpg"),
            new Product("Double Smash Classic", "150.0", "double-smash-classic.jpg"),
            new Product("Triple Smash Classic", "185.0", "triple-smash-classic.jpg"),
            new Product("Quatro Smash Classic", "220.0", "quatro-smash-classic.jpg"),
            new Product("Single Mushroom", "125.0", "single-mushroom.jpg"),
            new Product("Double Mushroom", "160.0", "double-mushroom.jpg"),
            new Product("Triple Mushroom", "200.0", "triple-mushroom.jpg"),
            new Product("Quatro Mushroom", "240.0", "quatro-mushroom.jpg"),
            new Product("Fries", "35.0", "fries.jpg"),
            new Product("Loaded Fries", "70.0", "loaded-fries.jpg"),
            new Product("Single Smash Fries", "110.0", "single-smash-fries.jpg"),
            new Product("Double Smash Fries", "140.0", "double-smash-fries.jpg"),
            new Product("Tasty Sauce", "12.0", "tasty-sauce.jpg"),
            new Product("V7 Cola", "20.0", "v7-cola.jpg"),
            new Product("Water", "10.0", "water.jpg"));

    @Override
    public List<Product> products() {
        return PRODUCTS;
    }
}
