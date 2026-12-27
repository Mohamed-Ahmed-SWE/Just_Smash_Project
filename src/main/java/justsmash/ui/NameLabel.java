package justsmash.ui;

import java.awt.Dimension;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/** The name of a product. The letters get smaller when a long name does not fit. */
class NameLabel extends JLabel {
    private static final int BIGGEST = 15;
    private static final int SMALLEST = 11;
    private static final int SPARE = 8; // on a screen with zoom, letters can be a little wider

    NameLabel(String text) {
        super(text, SwingConstants.CENTER);
        setFont(Style.bold(BIGGEST));
        setPreferredSize(new Dimension(0, getPreferredSize().height));
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        super.setBounds(x, y, width, height);
        int size = BIGGEST;
        while (size > SMALLEST && getFontMetrics(Style.bold(size)).stringWidth(getText()) > width - SPARE) {
            size--;
        }
        if (getFont().getSize() != size) {
            setFont(Style.bold(size));
        }
    }
}
