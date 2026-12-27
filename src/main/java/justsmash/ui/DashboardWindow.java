package justsmash.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Timer;
import justsmash.menu.Menu;
import justsmash.menu.Product;
import justsmash.order.CashRegister;

/** The cashier's window: the menu on the left and the current order on the right. */
public class DashboardWindow extends JFrame {
    private static final Dimension START_SIZE = new Dimension(1360, 820);
    private static final Dimension SMALLEST_SIZE = new Dimension(960, 600);
    private static final DateTimeFormatter CLOCK =
            DateTimeFormatter.ofPattern("EEEE, dd-MM-yyyy     h:mm:ss a", Locale.ENGLISH);

    private final JLabel clock = Style.label("", Style.plain(16), Color.WHITE);
    private final Timer clockTimer = new Timer(1000, event -> updateClock());

    public DashboardWindow(Menu menu, CashRegister register) {
        super("Just Smash");
        setIconImages(Logo.windowIcons());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        OrderPanel orderPanel = new OrderPanel(register);
        register.addListener(orderPanel);
        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        body.add(createMenu(menu, register), BorderLayout.CENTER);
        body.add(orderPanel, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout());
        content.add(createHeader(), BorderLayout.NORTH);
        content.add(body, BorderLayout.CENTER);
        setContentPane(content);

        updateClock();
        clockTimer.start();
        fitScreen();
    }

    @Override
    public void dispose() {
        clockTimer.stop();
        super.dispose();
    }

    /** Starts in the middle of the screen, and never bigger than the screen without the taskbar. */
    private void fitScreen() {
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int width = Math.min(START_SIZE.width, screen.width);
        int height = Math.min(START_SIZE.height, screen.height);
        setMinimumSize(new Dimension(Math.min(SMALLEST_SIZE.width, width), Math.min(SMALLEST_SIZE.height, height)));
        setBounds(screen.x + (screen.width - width) / 2, screen.y + (screen.height - height) / 2, width, height);
    }

    private JPanel createHeader() {
        JLabel name = Style.label("Just Smash", Style.bold(24), Color.WHITE);
        name.setIcon(new Logo(38));
        name.setIconTextGap(12);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Style.DARK);
        header.setBorder(BorderFactory.createEmptyBorder(8, 18, 12, 18));
        header.add(name, BorderLayout.WEST);
        header.add(clock, BorderLayout.EAST);
        return header;
    }

    private static JScrollPane createMenu(Menu menu, CashRegister register) {
        MenuGrid grid = new MenuGrid();
        for (Product product : menu.products()) {
            ProductCard card = new ProductCard(product, register);
            register.addListener(card);
            grid.add(card);
        }
        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Style.BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        return scroll;
    }

    private void updateClock() {
        clock.setText(CLOCK.format(LocalDateTime.now()));
    }
}
