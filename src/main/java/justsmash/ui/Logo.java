package justsmash.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Icon;

/** The burger logo. It is drawn, not a file, so it is sharp in every size. */
class Logo implements Icon {
    private static final Color BUN = new Color(0xF2A541);
    private static final Color LETTUCE = new Color(0x6DB33F);
    private static final Color CHEESE = new Color(0xFFD23F);
    private static final Color MEAT = new Color(0x8A4B2A);

    private final int size;

    Logo(int size) {
        this.size = size;
    }

    /** The same logo for the title bar and the taskbar. */
    static List<Image> windowIcons() {
        List<Image> icons = new ArrayList<>();
        for (int size : new int[] {16, 24, 32, 48, 64, 128}) {
            BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics graphics = image.getGraphics();
            new Logo(size).paintIcon(null, graphics, 0, 0);
            graphics.dispose();
            icons.add(image);
        }
        return icons;
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.translate(x, y);
        g.scale(size / 100.0, size / 100.0);
        g.setColor(BUN);
        g.fill(new Arc2D.Double(8, 12, 84, 68, 0, 180, Arc2D.PIE));
        layer(g, LETTUCE, 4, 48, 92, 10);
        layer(g, CHEESE, 9, 57, 82, 8);
        layer(g, MEAT, 7, 64, 86, 13);
        layer(g, BUN, 10, 77, 80, 14);
        g.dispose();
    }

    private static void layer(Graphics2D g, Color color, int x, int y, int width, int height) {
        g.setColor(color);
        g.fill(new RoundRectangle2D.Double(x, y, width, height, 10, 10));
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}
