package justsmash.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Locale;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.UIManager;

/** The colors, fonts and buttons that the windows share. */
public final class Style {
    static final Color DARK = new Color(0x2B1D1A);
    static final Color RED = new Color(0xC62A1F);
    static final Color MUSTARD = new Color(0xFFB627);
    static final Color BACKGROUND = new Color(0xF1F1F3);
    static final Color CARD = Color.WHITE;
    static final Color LINE = new Color(0xDDDDE2);
    static final Color TEXT = new Color(0x231F20);
    static final Color MUTED = new Color(0x63636B);

    private Style() {
    }

    /** Sets the look of every window. Call it once, before the first window. */
    public static void install() {
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", hex(RED)));
        FlatLightLaf.setup();
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("CheckBox.arc", 6);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("TitlePane.unifiedBackground", false);
        UIManager.put("TitlePane.background", DARK);
        UIManager.put("TitlePane.foreground", Color.WHITE);
        UIManager.put("TitlePane.inactiveBackground", DARK);
        UIManager.put("TitlePane.inactiveForeground", LINE);
        UIManager.put("TitlePane.buttonHoverBackground", new Color(0x4A3531));
        UIManager.put("TitlePane.buttonPressedBackground", new Color(0x5C433E));
    }

    static Font plain(int size) {
        return UIManager.getFont("Label.font").deriveFont(Font.PLAIN, size);
    }

    static Font bold(int size) {
        return UIManager.getFont("Label.font").deriveFont(Font.BOLD, size);
    }

    static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    static JButton button(String text, Color background, Color foreground, Runnable action) {
        JButton button = new JButton(text);
        button.setName(text);
        button.setFont(bold(16));
        button.setPreferredSize(new Dimension(110, 46));
        button.putClientProperty(FlatClientProperties.STYLE, String.format(Locale.ENGLISH,
                "background: %s; foreground: %s; borderColor: %s; focusedBackground: %s; borderWidth: 1;"
                        + " default.background: %s; default.foreground: %s; default.borderColor: %s;"
                        + " default.focusedBackground: %s",
                hex(background), hex(foreground), hex(background == CARD ? LINE : background), hex(background),
                hex(background), hex(foreground), hex(background), hex(background)));
        button.addActionListener(event -> action.run());
        return button;
    }

    private static String hex(Color color) {
        return String.format("#%06x", color.getRGB() & 0xFFFFFF);
    }
}
