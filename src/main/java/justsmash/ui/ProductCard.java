package justsmash.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import justsmash.menu.Product;
import justsmash.order.CashRegister;
import justsmash.order.Order;
import justsmash.order.OrderListener;

/** One product on the screen: its picture, name, price, quantity and check box. */
class ProductCard extends RoundPanel implements OrderListener {
    private final Product product;
    private final CashRegister register;
    private final JSpinner quantity = new JSpinner(new SpinnerNumberModel(0, 0, Order.MAX_QUANTITY, 1));
    private final JCheckBox chosen = new JCheckBox("Purchase");

    ProductCard(Product product, CashRegister register) {
        super(new BorderLayout());
        this.product = product;
        this.register = register;

        quantity.setName(product.name() + " quantity");
        quantity.setFont(Style.bold(15));
        quantity.setPreferredSize(new Dimension(62, 32));
        quantity.setToolTipText("Quantity, from 0 to " + Order.MAX_QUANTITY);
        chosen.setName(product.name());
        chosen.setFont(Style.plain(13));
        chosen.setOpaque(false);

        JPanel choice = new JPanel(new BorderLayout(4, 0));
        choice.setOpaque(false);
        choice.add(quantity, BorderLayout.WEST);
        choice.add(chosen, BorderLayout.EAST);

        JPanel details = new JPanel(new BorderLayout(0, 8));
        details.setOpaque(false);
        details.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
        details.add(createTitle(), BorderLayout.CENTER);
        details.add(choice, BorderLayout.SOUTH);
        add(new Picture(product.picture()), BorderLayout.CENTER);
        add(details, BorderLayout.SOUTH);

        chosen.addActionListener(event -> choose());
        quantity.addChangeListener(event -> changeQuantity());
    }

    @Override
    public void orderChanged() {
        // The card changes the order itself, so it already shows the right quantity.
    }

    @Override
    public void orderCleared() {
        chosen.setSelected(false);
        quantity.setValue(0);
        showChoice();
    }

    private Component createTitle() {
        JLabel name = new NameLabel(product.name());
        JLabel price = Style.label(Money.format(product.price()), Style.bold(17), Style.RED);
        price.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel title = new JPanel(new GridLayout(2, 1, 0, 0));
        title.setOpaque(false);
        title.add(name);
        title.add(price);
        return title;
    }

    private void choose() {
        if (chosen.isSelected() && getQuantity() == 0) {
            chosen.setSelected(false);
            JOptionPane.showMessageDialog(getTopLevelAncestor(), "Please increase the item quantity");
            return;
        }
        updateOrder();
    }

    private void changeQuantity() {
        if (chosen.isSelected()) {
            chosen.setSelected(getQuantity() > 0);
            updateOrder();
        }
    }

    private void updateOrder() {
        showChoice();
        register.changeQuantity(product, chosen.isSelected() ? getQuantity() : 0);
    }

    private void showChoice() {
        setLine(chosen.isSelected() ? Style.RED : Style.LINE, chosen.isSelected() ? 2.5f : 1f);
    }

    private int getQuantity() {
        return (Integer) quantity.getValue();
    }
}
