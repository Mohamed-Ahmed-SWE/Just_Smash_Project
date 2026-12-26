package justsmash.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.TexturePaint;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JComponent;

/** Fills its place with a picture and rounds the top corners. It cuts the edges instead of stretching. */
class Picture extends JComponent {
    private final BufferedImage original;
    private BufferedImage scaled;

    Picture(String fileName) {
        original = load(fileName);
        setMinimumSize(new Dimension(80, 80));
        setPreferredSize(new Dimension(160, 96));
    }

    private static BufferedImage load(String fileName) {
        try (InputStream file = Picture.class.getResourceAsStream("/pictures/" + fileName)) {
            if (file == null) {
                throw new IllegalStateException("The picture is missing: " + fileName);
            }
            return ImageIO.read(file);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        // On a screen with zoom, one unit is more than one pixel. Using the real pixels keeps it sharp.
        double zoom = ((Graphics2D) graphics).getTransform().getScaleX();
        int width = (int) Math.ceil(getWidth() * zoom);
        int height = (int) Math.ceil(getHeight() * zoom);
        if (width <= 0 || height <= 0) {
            return;
        }
        if (scaled == null || scaled.getWidth() != width || scaled.getHeight() != height) {
            scaled = fill(width, height);
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.scale(1 / zoom, 1 / zoom);
        g.setPaint(new TexturePaint(scaled, new Rectangle(0, 0, width, height)));
        double arc = RoundPanel.ARC * zoom;
        g.fill(new RoundRectangle2D.Double(0, 0, width, height + arc, arc, arc));
        g.dispose();
    }

    private BufferedImage fill(int width, int height) {
        double scale = Math.max((double) width / original.getWidth(), (double) height / original.getHeight());
        int fullWidth = (int) Math.ceil(original.getWidth() * scale);
        int fullHeight = (int) Math.ceil(original.getHeight() * scale);
        Image full = new ImageIcon(
                original.getScaledInstance(fullWidth, fullHeight, Image.SCALE_SMOOTH)).getImage();

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics graphics = result.getGraphics();
        graphics.drawImage(full, (width - fullWidth) / 2, (height - fullHeight) / 2, null);
        graphics.dispose();
        return result;
    }
}
