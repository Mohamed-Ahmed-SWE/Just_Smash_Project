package justsmash.ui;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.nio.file.Path;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import justsmash.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Uses the real windows without showing them. */
class WindowTest {

    @BeforeEach
    void needsAScreen() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "There is no screen");
        SwingUtilities.invokeAndWait(Style::install);
    }

    @Test
    void theTotalsFollowEveryChange() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DashboardWindow window = new DashboardWindow();
            JSpinner quantity = find(window, JSpinner.class, "Single Smash Classic quantity");
            JCheckBox burger = find(window, JCheckBox.class, "Single Smash Classic");
            JLabel total = find(window, JLabel.class, "total");

            quantity.setValue(2);
            burger.doClick();
            assertEquals("$273.60", total.getText());
            quantity.setValue(5);
            assertEquals("$684.00", total.getText());
            burger.doClick();
            assertEquals("$0.00", total.getText());
            burger.doClick();
            quantity.setValue(0);
            assertFalse(burger.isSelected());
            assertEquals("$0.00", total.getText());
            window.dispose();
        });
    }

    @Test
    void theTotalButtonWorksForEveryOrder() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DashboardWindow window = new DashboardWindow();
            JTextArea receipt = find(window, JTextArea.class, "receipt");
            for (int order = 0; order < 2; order++) {
                find(window, JSpinner.class, "Water quantity").setValue(1);
                find(window, JCheckBox.class, "Water").doClick();
                assertFalse(receipt.getText().contains("Sub Total"));
                find(window, JButton.class, "Total").doClick();
                assertTrue(receipt.getText().contains("Sub Total"));
                find(window, JButton.class, "Reset").doClick();
                assertEquals("", receipt.getText());
                assertFalse(find(window, JCheckBox.class, "Water").isSelected());
            }
            window.dispose();
        });
    }

    @Test
    void theWindowCanChangeItsSizeAndTheMenuFollows() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DashboardWindow window = new DashboardWindow();
            assertTrue(window.isResizable());
            assertFalse(window.isUndecorated());
            window.pack();
            MenuGrid menu = find(window, MenuGrid.class, null);
            for (int[] size : new int[][] {{960, 3}, {1500, 5}}) {
                window.setSize(size[0], 800);
                window.validate();
                assertEquals(size[1], ((GridLayout) menu.getLayout()).getColumns());
                for (Component card : menu.getComponents()) {
                    assertEquals(menu.getComponent(0).getSize(), card.getSize());
                }
            }
            window.dispose();
        });
    }

    @Test
    void bothLoginButtonsWorkAndThePasswordIsHidden(@TempDir Path folder) throws Exception {
        Account account = new Account(folder.resolve("account.properties"));
        account.create("cashier", "for-tests-only".toCharArray());
        SwingUtilities.invokeAndWait(() -> {
            LoginWindow window = new LoginWindow(account);
            assertNotNull(find(window, JPasswordField.class, null));
            assertEquals(1, find(window, JButton.class, "Cashier").getActionListeners().length);
            assertEquals(1, find(window, JButton.class, "Admin").getActionListeners().length);
            window.dispose();
        });
    }

    private static <T extends Component> T find(Container parent, Class<T> type, String name) {
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child) && (name == null || name.equals(child.getName()))) {
                return type.cast(child);
            }
            if (child instanceof Container inner) {
                T found = find(inner, type, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
