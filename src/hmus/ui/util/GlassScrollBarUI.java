package hmus.ui.util;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

/**
 * Custom ScrollBar UI — Implements a minimal, semi-transparent glass effect.
 */
public class GlassScrollBarUI extends BasicScrollBarUI {
    

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return createZeroButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return createZeroButton();
    }

    private JButton createZeroButton() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        return b;
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
        // Transparent track
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
        if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Glass effect: semi-transparent blue accent
        g2.setColor(new Color(55, 138, 221, 160));
        g2.fillRoundRect(thumbBounds.x + 3, thumbBounds.y + 3, 
                         thumbBounds.width - 6, thumbBounds.height - 6, 8, 8);
        
        // Edge highlighting
        g2.setColor(new Color(255, 255, 255, 25));
        g2.drawRoundRect(thumbBounds.x + 3, thumbBounds.y + 3, 
                         thumbBounds.width - 6, thumbBounds.height - 6, 8, 8);

        g2.dispose();
    }

    @Override
    protected void setThumbBounds(int x, int y, int width, int height) {
        super.setThumbBounds(x, y, width, height);
        scrollbar.repaint();
    }
}
