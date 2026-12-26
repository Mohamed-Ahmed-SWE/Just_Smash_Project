package justsmash;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Arrays;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import justsmash.account.Account;
import justsmash.account.DemoAccount;
import justsmash.account.FileAccount;
import justsmash.account.ProtectedAccount;
import justsmash.menu.BurgerMenu;
import justsmash.order.CashRegister;
import justsmash.order.PercentTax;
import justsmash.ui.DashboardWindow;
import justsmash.ui.LoginWindow;
import justsmash.ui.Style;

/** Builds the parts of the program, connects them, and opens the login window. */
public class Main {
    private static final int TAX_PERCENT = 14;

    public static void main(String[] args) {
        boolean ownAccount = Arrays.asList(args).contains("--own-account");
        SwingUtilities.invokeLater(() -> {
            Style.install();
            openLogin(new FileAccount(Path.of("data", "account.properties")), ownAccount);
        });
    }

    private static void openLogin(Account account, boolean ownAccount) {
        boolean demo = false;
        try {
            if (!account.exists() && !ownAccount) {
                DemoAccount.createIn(account);
            }
            demo = DemoAccount.isIn(account);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "The account could not be opened: " + ex.getMessage());
        }
        String hint = demo ? "Demo: " + DemoAccount.USERNAME + " / " + DemoAccount.PASSWORD : "Log in to start";
        new LoginWindow(new ProtectedAccount(account, Clock.systemUTC()), hint, Main::openDashboard).setVisible(true);
    }

    private static void openDashboard() {
        CashRegister register = new CashRegister(new PercentTax(TAX_PERCENT), Clock.systemDefaultZone());
        new DashboardWindow(new BurgerMenu(), register).setVisible(true);
    }
}
