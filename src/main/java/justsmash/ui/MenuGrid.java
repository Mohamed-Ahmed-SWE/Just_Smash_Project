package justsmash.ui;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.Scrollable;

/** Cards of the same size. The columns follow the width of the window, and no row is left half empty. */
class MenuGrid extends JPanel implements Scrollable {
    private static final int MIN_CARD_WIDTH = 164;
    private static final int GAP = 12;

    MenuGrid() {
        super(new GridLayout(0, 5, GAP, GAP));
        setOpaque(false);
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        // 15 items fill 5 columns or 3 columns exactly.
        int columns = width >= 5 * (MIN_CARD_WIDTH + GAP) - GAP ? 5 : 3;
        ((GridLayout) getLayout()).setColumns(columns);
        super.setBounds(x, y, width, height);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent().getHeight() >= getPreferredSize().height;
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return 20;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return visible.height;
    }
}
