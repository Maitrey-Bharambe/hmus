package hmus.ui;

import hmus.logic.MemoryManager;
import hmus.ui.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Disk / Swap Visualization Panel.
 */
public class DiskPanel extends JPanel {

    private final JPanel listPanel;

    public DiskPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_DARK);

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Theme.BG_DARK);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG_DARK);
        add(scroll, BorderLayout.CENTER);
    }

    public void update(List<MemoryManager.DiskPage> diskPages) {
        listPanel.removeAll();
        for (MemoryManager.DiskPage dp : diskPages) {
            listPanel.add(buildDiskRow(dp));
            listPanel.add(Box.createVerticalStrut(2));
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel buildDiskRow(MemoryManager.DiskPage dp) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new Color(45, 45, 45));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        row.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));

        JLabel label = new JLabel(String.format("P%d : Page %d", dp.processId, dp.pageNumber));
        label.setFont(Theme.FONT_MONO_SM);
        label.setForeground(Theme.TEXT_MAIN);

        JLabel typeLabel = new JLabel(dp.processType.name());
        typeLabel.setFont(new Font("Consolas", Font.BOLD, 9));
        typeLabel.setForeground(Theme.PROCESS_COLORS.getOrDefault(dp.processType.name(), Theme.ACCENT));

        row.add(label, BorderLayout.WEST);
        row.add(typeLabel, BorderLayout.EAST);
        return row;
    }
}
