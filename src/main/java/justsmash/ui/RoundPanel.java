package justsmash.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

/** A white panel with round corners and a thin line around it. */
class RoundPanel extends JPanel {
    static final int ARC = 18;

    private Color line = Style.LINE;
    private float lineWidth = 1f;

    RoundPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBackground(Style.CARD);
    }

    void setLine(Color line, float width) {
        this.line = line;
        this.lineWidth = width;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = smooth(graphics);
        g.setColor(getBackground());
        g.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), ARC, ARC));
        g.dispose();
    }

    /** The line is painted last, so it stays on top of the picture. */
    @Override
    protected void paintChildren(Graphics graphics) {
        super.paintChildren(graphics);
        Graphics2D g = smooth(graphics);
        g.setColor(line);
        g.setStroke(new BasicStroke(lineWidth));
        float half = lineWidth / 2;
        g.draw(new RoundRectangle2D.Float(half, half, getWidth() - lineWidth, getHeight() - lineWidth, ARC, ARC));
        g.dispose();
    }

    private static Graphics2D smooth(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g;
    }
}
