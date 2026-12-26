package justsmash.order;

/** The receipt while the cashier is still choosing. It has no totals yet. */
public class DraftReceipt extends Receipt {

    public DraftReceipt(Purchase purchase) {
        super(purchase);
    }

    @Override
    protected String ending(Order order) {
        return "";
    }
}
