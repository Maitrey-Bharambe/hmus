package hmus.ui;

import hmus.model.SimProcess;
import hmus.model.MemorySegment;
import hmus.ui.util.Theme;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.List;

/**
 * Process View Panel with modernized card design.
 */
public class ProcessPanel extends JPanel {

    private JPanel listPanel;

    public ProcessPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_DARK);
        
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Theme.BG_DARK);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG_DARK);
        Theme.applyGlassScroll(scroll);
        add(scroll, BorderLayout.CENTER);
    }

    public void update(List<SimProcess> processes) {
        listPanel.removeAll();
        for (SimProcess proc : processes) {
            if (!proc.alive) continue;
            listPanel.add(buildProcessCard(proc));
            listPanel.add(Box.createVerticalStrut(8));
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel buildProcessCard(SimProcess proc) {
        Color typeColor = Theme.PROCESS_COLORS.getOrDefault(proc.type.name(), Theme.ACCENT);

        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Theme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(Theme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel pidLabel = new JLabel("PID " + proc.pid + " • " + proc.type);
        pidLabel.setFont(Theme.FONT_SANS_MD);
        pidLabel.setForeground(typeColor);

        JLabel statsLabel = new JLabel(String.format("%d pages | %.0f%% hit", 
            proc.getPagesInMemory(), proc.getHitRatio() * 100));
        statsLabel.setFont(Theme.FONT_MONO_SM);
        statsLabel.setForeground(Theme.TEXT_DIM);

        header.add(pidLabel, BorderLayout.WEST);
        header.add(statsLabel, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        // Segments
        JPanel segPanel = new JPanel(new GridLayout(1, 0, 5, 0));
        segPanel.setOpaque(false);
        
        List<MemorySegment> segs = proc.getSegments();
        for (MemorySegment seg : segs) {
            segPanel.add(new SegmentBar(seg, typeColor));
        }
        card.add(segPanel, BorderLayout.CENTER);

        return card;
    }

    private static class SegmentBar extends JPanel {
        private final MemorySegment seg;
        private final Color baseColor;

        public SegmentBar(MemorySegment seg, Color baseColor) {
            this.seg = seg;
            this.baseColor = baseColor;
            setPreferredSize(new Dimension(0, 24));
            setToolTipText(String.format("%s: %d/%d pages in RAM", seg.name, seg.getPagesInMemory(), seg.getPageCount()));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            double ratio = seg.getResidentRatio();
            int w = (int)(getWidth() * ratio);

            // Bg
            g2.setColor(new Color(60, 60, 60));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);

            // Fill
            if (w > 0) {
                g2.setPaint(new GradientPaint(0, 0, baseColor, w, 0, baseColor.darker()));
                g2.fillRoundRect(0, 0, w, getHeight(), 4, 4);
            }

            // Label
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.FONT_MONO_SM);
            String label = seg.name.toUpperCase();
            FontMetrics fm = g2.getFontMetrics();
            int tx = (getWidth() - fm.stringWidth(label)) / 2;
            g2.drawString(label, tx, getHeight() / 2 + 4);
        }
    }
}
