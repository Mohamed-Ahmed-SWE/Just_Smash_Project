package justsmash.order;

/** Anything that follows the current order, such as a part of the window. */
public interface OrderListener {
    void orderChanged();

    /** The cashier started a new order. */
    default void orderCleared() {
    }
}
