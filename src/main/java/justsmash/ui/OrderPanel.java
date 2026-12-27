package justsmash.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.print.PrinterException;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import justsmash.order.CashRegister;
import justsmash.order.Order;
import justsmash.order.OrderListener;

/** The current order: its receipt, its totals and the buttons for them. */
class OrderPanel extends RoundPanel implements OrderListener {
    private final CashRegister register;

    private final JTextArea receiptText = new JTextArea();
    private final JLabel subtotal = amount("subtotal", Style.bold(16), Style.TEXT);
    private final JLabel tax = amount("tax", Style.bold(16), Style.TEXT);
    private final JLabel total = amount("total", Style.bold(26), Style.RED);

    OrderPanel(CashRegister register) {
        super(new BorderLayout(0, 12));
        this.register = register;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setPreferredSize(new Dimension(348, 0));

        JPanel bottom = new JPanel(new BorderLayout(0, 14));
        bottom.setOpaque(false);
        bottom.add(createTotals(), BorderLayout.CENTER);
        bottom.add(createButtons(), BorderLayout.SOUTH);

        add(Style.label("Current order", Style.bold(18), Style.TEXT), BorderLayout.NORTH);
        add(createReceipt(), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        orderChanged();
    }

    @Override
    public void orderChanged() {
        Order order = register.getOrder();
        receiptText.setText(register.writeReceipt());
        show(subtotal, order.getSubtotal());
        show(tax, order.getTax());
        show(total, order.getTotal());
    }

    private JScrollPane createReceipt() {
        receiptText.setName("receipt");
        receiptText.setEditable(false);
        receiptText.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        receiptText.setBackground(Style.CARD);
        receiptText.setBorder(BorderFactory.createEmptyBorder(8, 6, 8, 6));
        JScrollPane scroll = new JScrollPane(receiptText);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, Style.LINE));
        return scroll;
    }

    private JPanel createTotals() {
        JPanel small = new JPanel(new GridLayout(2, 2, 0, 6));
        small.setOpaque(false);
        small.add(Style.label("Sub Total", Style.plain(15), Style.MUTED));
        small.add(subtotal);
        small.add(Style.label(register.getOrder().getTaxLabel(), Style.plain(15), Style.MUTED));
        small.add(tax);

        JPanel big = new JPanel(new BorderLayout());
        big.setOpaque(false);
        big.add(Style.label("Total", Style.bold(18), Style.TEXT), BorderLayout.WEST);
        big.add(total, BorderLayout.EAST);

        JPanel totals = new JPanel(new BorderLayout(0, 8));
        totals.setOpaque(false);
        totals.add(small, BorderLayout.CENTER);
        totals.add(big, BorderLayout.SOUTH);
        return totals;
    }

    private JPanel createButtons() {
        JPanel buttons = new JPanel(new GridLayout(2, 2, 10, 10));
        buttons.setOpaque(false);
        buttons.add(Style.button("Total", Style.RED, Color.WHITE, this::showTotal));
        buttons.add(Style.button("Receipt", Style.MUSTARD, Style.DARK, this::printReceipt));
        buttons.add(Style.button("Reset", Style.CARD, Style.TEXT, register::startNewOrder));
        buttons.add(Style.button("Exit", Style.CARD, Style.TEXT, () -> System.exit(0)));
        return buttons;
    }

    private static JLabel amount(String name, Font font, Color color) {
        JLabel label = Style.label("", font, color);
        label.setName(name);
        label.setHorizontalAlignment(SwingConstants.RIGHT);
        return label;
    }

    private void showTotal() {
        try {
            register.calculateTotal();
        } catch (IllegalStateException ex) {
            tell(ex.getMessage());
        }
    }

    private void printReceipt() {
        if (register.getOrder().isEmpty()) {
            tell("You haven't purchased any product");
        } else if (!register.isTotalReady()) {
            tell("First, you should calculate the total price");
        } else {
            try {
                receiptText.print();
            } catch (PrinterException ex) {
                tell("The receipt was not printed: " + ex.getMessage());
            }
        }
    }

    private static void show(JLabel label, BigDecimal amount) {
        label.setText(Money.format(amount));
    }

    private void tell(String message) {
        JOptionPane.showMessageDialog(getTopLevelAncestor(), message);
    }
}
