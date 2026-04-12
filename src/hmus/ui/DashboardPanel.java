package hmus.ui;

import hmus.analytics.StatsCollector;
import hmus.ui.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * Performance Dashboard Panel with Premium Styling.
 */
public class DashboardPanel extends JPanel {

    private JLabel faultVal, hitVal, utilVal, fragVal, algoLabel, modeLabel;
    private SparklinePanel sparkline;

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 10));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Metric grid
        JPanel grid = new JPanel(new GridLayout(2, 2, 8, 8));
        grid.setOpaque(false);

        faultVal = new JLabel("0");
        hitVal   = new JLabel("-");
        utilVal  = new JLabel("0%");
        fragVal  = new JLabel("0%");

        grid.add(makeMetricCard("PAGE FAULTS", faultVal, Theme.DANGER));
        grid.add(makeMetricCard("HIT RATIO",   hitVal,   Theme.SUCCESS));
        grid.add(makeMetricCard("RAM LOAD",    utilVal,  Theme.ACCENT));
        grid.add(makeMetricCard("FRAG",        fragVal,  Theme.WARNING));

        add(grid, BorderLayout.NORTH);

        // Chart
        JPanel chartSection = new JPanel(new BorderLayout(0, 5));
        chartSection.setOpaque(false);
        JLabel chartTitle = new JLabel("FAULT RATE (L30)");
        chartTitle.setFont(Theme.FONT_MONO_SM);
        chartTitle.setForeground(Theme.TEXT_DIM);
        chartSection.add(chartTitle, BorderLayout.NORTH);
        
        sparkline = new SparklinePanel();
        sparkline.setPreferredSize(new Dimension(0, 100));
        chartSection.add(sparkline, BorderLayout.CENTER);
        add(chartSection, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        footer.setOpaque(false);
        algoLabel = new JLabel("Algo: FIFO");
        algoLabel.setFont(Theme.FONT_MONO_SM);
        algoLabel.setForeground(Theme.TEXT_DIM);
        modeLabel = new JLabel("Mode: Normal");
        modeLabel.setFont(Theme.FONT_MONO_SM);
        modeLabel.setForeground(Theme.TEXT_DIM);
        footer.add(algoLabel);
        footer.add(modeLabel);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel makeMetricCard(String label, JLabel valLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JLabel title = new JLabel(label);
        title.setFont(Theme.FONT_MONO_SM);
        title.setForeground(Theme.TEXT_DIM);

        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valLabel.setForeground(accent);

        card.add(title, BorderLayout.NORTH);
        card.add(valLabel, BorderLayout.CENTER);
        return card;
    }

    public void update(StatsCollector stats) {
        StatsCollector.Snapshot s = stats.getLatest();
        if (s == null) return;
        faultVal.setText(String.valueOf(s.faults));
        hitVal.setText(s.faults + s.hits > 0 ? String.format("%.0f%%", s.hitRatio * 100) : "-");
        utilVal.setText(String.format("%.0f%%", s.utilization * 100));
        fragVal.setText(String.format("%.0f%%", s.fragmentation * 100));
        sparkline.setData(stats.getRecentFaults(30));
    }

    public void setAlgoLabel(String algo) { algoLabel.setText("Algo: " + algo); }
    public void setModeLabel(String mode) { modeLabel.setText("Mode: " + mode); }

    static class SparklinePanel extends JPanel {
        private int[] data = new int[30];

        public SparklinePanel() {
            setOpaque(false);
        }

        public void setData(int[] data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data == null || data.length < 2) return;
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth() - 10;
            int h = getHeight() - 10;
            int ox = 5, oy = 5;
            
            int max = 1;
            for (int v : data) max = Math.max(max, v);

            float stepX = (float) w / (data.length - 1);
            GeneralPath path = new GeneralPath();
            
            for (int i = 0; i < data.length; i++) {
                float x = ox + i * stepX;
                float y = oy + h - (float) data[i] / max * h;
                if (i == 0) path.moveTo(x, y);
                else path.lineTo(x, y);
            }

            // Fill area
            GeneralPath fill = (GeneralPath) path.clone();
            fill.lineTo(ox + w, oy + h);
            fill.lineTo(ox, oy + h);
            fill.closePath();
            
            g2.setPaint(new GradientPaint(0, oy, new Color(212, 83, 126, 60), 0, oy + h, new Color(212, 83, 126, 0)));
            g2.fill(fill);

            // Line
            g2.setColor(Theme.DANGER);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(path);
        }
    }
}
