package justsmash;

import java.nio.file.Path;
import javax.swing.SwingUtilities;
import justsmash.ui.LoginWindow;
import justsmash.ui.Style;

/** Starts the program with the login window. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Style.install();
            new LoginWindow(new Account(Path.of("data", "account.properties"))).setVisible(true);
        });
    }
}
