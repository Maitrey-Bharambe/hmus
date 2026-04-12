package hmus.ui;

import hmus.model.MemoryFrame;
import hmus.logic.MemoryManager;
import hmus.ui.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.Timer;

/**
 * RAM Visualization Panel using Premium Theme.
 */
public class RAMPanel extends JPanel {

    private static final int COLS = 8;
    private static final int ROWS = MemoryManager.FRAME_COUNT / COLS;
    private static final int CELL_W = 86;
    private static final int CELL_H = 48;
    private static final int GAP = 6;

    private MemoryFrame[] frames;

    private final Map<Integer, Long> faultFlash = new HashMap<>();
    private final Map<Integer, Long> loadAnim   = new HashMap<>();
    private final Map<Integer, String> pidTypeCache = new HashMap<>();

    public RAMPanel() {
        setPreferredSize(new Dimension(COLS * (CELL_W + GAP) + GAP,
                                       ROWS * (CELL_H + GAP) + GAP));
        setBackground(Theme.BG_DARK);
        setOpaque(true);

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int col = e.getX() / (CELL_W + GAP);
                int row = e.getY() / (CELL_H + GAP);
                int idx = row * COLS + col;
                if (frames != null && idx >= 0 && idx < frames.length) {
                    MemoryFrame f = frames[idx];
                    setToolTipText(f.occupied
                        ? String.format("<html><body style='padding:5px; color:#CCC;'>Frame %d<br>PID: %d<br>Page: %d<br>Tick: %d</body></html>",
                            f.frameNumber, f.processId, f.pageNumber, f.loadTime)
                        : "Frame " + idx + " - FREE");
                }
            }
        });

        new Timer(50, e -> {
            long now = System.currentTimeMillis();
            faultFlash.entrySet().removeIf(en -> now - en.getValue() > 600);
            loadAnim.entrySet().removeIf(en -> now - en.getValue() > 400);
            repaint();
        }).start();
    }

    public void update(MemoryFrame[] frames) {
        this.frames = frames;
        repaint();
    }

    public void setPidTypeCache(Map<Integer, String> cache) {
        pidTypeCache.clear();
        pidTypeCache.putAll(cache);
    }

    public void flashFault(int frameNum) {
        faultFlash.put(frameNum, System.currentTimeMillis());
    }

    public void animateLoad(int frameNum) {
        loadAnim.put(frameNum, System.currentTimeMillis());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (frames == null) return;

        long now = System.currentTimeMillis();

        int totalGridW = COLS * (CELL_W + GAP) - GAP;
        int offsetX = (getWidth() - totalGridW) / 2;
        int offsetY = GAP;

        for (int i = 0; i < frames.length; i++) {
            MemoryFrame f = frames[i];
            int col = i % COLS;
            int row = i / COLS;
            int x = offsetX + col * (CELL_W + GAP);
            int y = offsetY + row * (CELL_H + GAP);

            Color bg = Theme.BG_CARD;
            Color border = Theme.BORDER;
            Color fg = Theme.TEXT_DIM;
            String line1 = String.format("%02d", i);
            String line2 = "";

            if (faultFlash.containsKey(i)) {
                double progress = (now - faultFlash.get(i)) / 600.0;
                float alpha = (float) Math.abs(Math.sin(progress * Math.PI));
                bg = blend(Theme.DANGER, Theme.BG_CARD, alpha);
                border = Theme.DANGER;
                fg = Color.WHITE;
                line1 = "FAULT";
            } else if (f.occupied) {
                String type = pidTypeCache.getOrDefault(f.processId, "SYSTEM");
                bg = Theme.PROCESS_COLORS.getOrDefault(type, Theme.ACCENT);
                border = bg.darker();
                fg = Color.WHITE;
                line1 = "P" + f.processId;
                line2 = "pg" + f.pageNumber;
            }

            // Draw Cell
            g2.setColor(bg);
            g2.fillRoundRect(x, y, CELL_W, CELL_H, 6, 6);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, CELL_W, CELL_H, 6, 6);

            // Draw Text
            g2.setFont(Theme.FONT_MONO_MD);
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(fg);
            int tx1 = x + (CELL_W - fm.stringWidth(line1)) / 2;
            g2.drawString(line1, tx1, y + (line2.isEmpty() ? CELL_H / 2 + 5 : CELL_H / 2 - 2));

            if (!line2.isEmpty()) {
                g2.setFont(Theme.FONT_MONO_SM);
                fm = g2.getFontMetrics();
                int tx2 = x + (CELL_W - fm.stringWidth(line2)) / 2;
                g2.drawString(line2, tx2, y + CELL_H / 2 + 12);
            }
        }
    }

    private Color blend(Color a, Color b, float t) {
        return new Color(
            (int) (a.getRed() * t + b.getRed() * (1 - t)),
            (int) (a.getGreen() * t + b.getGreen() * (1 - t)),
            (int) (a.getBlue() * t + b.getBlue() * (1 - t))
        );
    }
}
