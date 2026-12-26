package justsmash.ui;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import justsmash.account.Account;
import justsmash.account.TooManyTriesException;

/** The first window. When there is no account yet, it asks for a new username and password. */
public class LoginWindow extends JFrame {
    private final Account account;
    private final String loginHint;
    private final Runnable openProgram;
    private final JLabel hint = Style.label("", Style.plain(14), Style.MUTED);
    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JPanel buttons = new JPanel(new GridLayout(1, 0, 12, 0));

    /** Shows loginHint above the fields, and calls openProgram after a correct login. */
    public LoginWindow(Account account, String loginHint, Runnable openProgram) {
        super("Just Smash");
        this.account = account;
        this.loginHint = loginHint;
        this.openProgram = openProgram;
        setIconImages(Logo.windowIcons());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout());
        content.add(createHeader(), BorderLayout.NORTH);
        content.add(createForm(), BorderLayout.CENTER);
        setContentPane(content);

        showButtons();
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    private static JPanel createHeader() {
        JLabel name = Style.label("Just Smash", Style.bold(26), Color.WHITE);
        name.setIcon(new Logo(72));
        name.setHorizontalAlignment(SwingConstants.CENTER);
        name.setHorizontalTextPosition(SwingConstants.CENTER);
        name.setVerticalTextPosition(SwingConstants.BOTTOM);
        name.setIconTextGap(8);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Style.DARK);
        header.setBorder(BorderFactory.createEmptyBorder(14, 0, 22, 0));
        header.add(name);
        return header;
    }

    private JPanel createForm() {
        username.setName("username");
        password.setName("password");
        password.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        buttons.setOpaque(false);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 10));
        form.setBorder(BorderFactory.createEmptyBorder(12, 32, 28, 32));
        form.add(hint);
        for (JTextField field : new JTextField[] {username, password}) {
            field.setFont(Style.plain(16));
            field.setPreferredSize(new Dimension(300, 42));
            String text = field == username ? "Username" : "Password";
            field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, text);
            field.getAccessibleContext().setAccessibleName(text);
            form.add(field);
        }
        form.add(buttons);
        return form;
    }

    private void showButtons() {
        buttons.removeAll();
        if (account.exists()) {
            hint.setText(loginHint);
            // The two roles open the same dashboard.
            addButton("Admin", Style.CARD, Style.TEXT, this::logIn);
            getRootPane().setDefaultButton(addButton("Cashier", Style.RED, Color.WHITE, this::logIn));
        } else {
            hint.setText("Choose a username and password");
            getRootPane().setDefaultButton(
                    addButton("Create account", Style.RED, Color.WHITE, this::createAccount));
        }
        buttons.revalidate();
        buttons.repaint();
    }

    private JButton addButton(String text, Color background, Color foreground, Runnable action) {
        JButton button = Style.button(text, background, foreground, action);
        buttons.add(button);
        return button;
    }

    private void createAccount() {
        char[] typed = password.getPassword();
        try {
            account.create(username.getText(), typed);
            password.setText("");
            showButtons();
            JOptionPane.showMessageDialog(this, "The account is ready. Now log in with it.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        } catch (IOException ex) {
            showError("The account could not be saved: " + ex.getMessage());
        } finally {
            Arrays.fill(typed, '\0');
        }
    }

    private void logIn() {
        char[] typed = password.getPassword();
        try {
            if (username.getText().isBlank()) {
                showError("Please enter username");
            } else if (typed.length == 0) {
                showError("Please enter password");
            } else if (account.matches(username.getText(), typed)) {
                openProgram.run();
                dispose();
            } else {
                showError("Wrong username or password");
            }
        } catch (TooManyTriesException ex) {
            showError(ex.getMessage());
        } catch (IOException ex) {
            showError("The account could not be read: " + ex.getMessage());
        } finally {
            Arrays.fill(typed, '\0');
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
