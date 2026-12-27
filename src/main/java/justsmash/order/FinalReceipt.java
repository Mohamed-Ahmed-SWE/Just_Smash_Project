package justsmash.order;

/** The receipt the customer takes. It ends with the totals. */
public class FinalReceipt extends Receipt {

    public FinalReceipt(Purchase purchase) {
        super(purchase);
    }

    @Override
    protected String ending(Order order) {
        return "\n" + STARS
                + line("Sub Total:", order.getSubtotal())
                + line(order.getTaxLabel() + ":", order.getTax())
                + line("Total:", order.getTotal())
                + STARS;
    }
}
