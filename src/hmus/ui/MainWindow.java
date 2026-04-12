package hmus.ui;

import hmus.analytics.StatsCollector;
import hmus.model.*;
import hmus.logic.*;
import hmus.engine.SimulationEngine;
import hmus.ui.util.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;

/**
 * Main Application Window — HMUS (Hybrid Memory Universe Simulator).
 * Modernized with a sidebar-layout and premium theme.
 */
public class MainWindow extends JFrame {

    private final MemoryManager memoryManager;
    private final SimulationEngine simEngine;
    private final StatsCollector statsCollector;

    private final RAMPanel ramPanel;
    private final ProcessPanel processPanel;
    private final DiskPanel diskPanel;
    private final TranslationLogPanel translationLog;
    private final DashboardPanel dashboardPanel;

    private JButton btnStart, btnStop, btnStep, btnSpawn, btnProbe, btnInspect;
    private JComboBox<String> algoCombo, scenarioCombo;
    private JLabel statusLabel, tickLabel;
    private final List<String> eventLog = new ArrayList<>();

    public MainWindow() {
        super("HMUS — Hybrid Memory Universe Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setBackground(Theme.BG_DARK);

        // --- Init Systems ---
        statsCollector = new StatsCollector();
        memoryManager  = new MemoryManager();
        simEngine      = new SimulationEngine(memoryManager, statsCollector);

        // --- Init UI Panels ---
        ramPanel       = new RAMPanel();
        processPanel   = new ProcessPanel();
        diskPanel      = new DiskPanel();
        translationLog = new TranslationLogPanel();
        dashboardPanel = new DashboardPanel();

        // --- Wire Events ---
        memoryManager.addListener(new MemoryManager.MemoryEventListener() {
            @Override public void onPageFault(int pid, int seg, int page, int frame) {
                ramPanel.flashFault(frame);
                ramPanel.animateLoad(frame);
            }
            @Override public void onPageHit(int pid, int seg, int page, int frame) {}
            @Override public void onPageEvicted(int pid, int page, int frame) {}
            @Override public void onTranslation(AddressTranslation t) {
                translationLog.addTranslation(t);
            }
        });

        simEngine.setOnTickComplete(this::refreshUI);
        simEngine.setOnLog(msg -> {
            eventLog.add(msg);
            if (eventLog.size() > 500) eventLog.remove(0);
        });

        // --- Layout ---
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildMainContent(), BorderLayout.CENTER);

        // --- Initial State ---
        simEngine.spawnProcess(SimProcess.ProcessType.SYSTEM, 0);
        simEngine.spawnProcess(SimProcess.ProcessType.GAMING, 0);
        simEngine.spawnProcess(SimProcess.ProcessType.EDITOR, 0);
        // simEngine.start(); // Removed to prevent auto-start
        updateButtonStates();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new GridBagLayout());
        header.setBackground(new Color(37, 38, 41));
        header.setPreferredSize(new Dimension(0, 70));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 15, 0, 15);
        gbc.fill = GridBagConstraints.VERTICAL;

        // --- Left: Logo ---
        JPanel logoSection = new JPanel(new GridLayout(2, 1));
        logoSection.setOpaque(false);
        JLabel logo = new JLabel("HMUS ENGINE");
        logo.setFont(Theme.FONT_SANS_MD);
        logo.setForeground(Theme.TEXT_MAIN);
        JLabel subLogo = new JLabel("Memory Simulator v2.0");
        subLogo.setFont(Theme.FONT_MONO_SM);
        subLogo.setForeground(Theme.TEXT_DIM);
        logoSection.add(logo);
        logoSection.add(subLogo);
        gbc.gridx = 0; gbc.weightx = 0;
        header.add(logoSection, gbc);

        // --- Middle: Controls ---
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        controls.setOpaque(false);
        
        btnStart = createHeaderButton("▶ Start");
        btnStart.setForeground(Theme.SUCCESS);
        btnStart.addActionListener(e -> { 
            if (!simEngine.isRunning()) simEngine.start();
            else simEngine.resume(); 
            updateButtonStates(); 
        });
        controls.add(btnStart);

        btnStop = createHeaderButton("■ Stop");
        btnStop.setForeground(Theme.DANGER);
        btnStop.addActionListener(e -> { simEngine.pause(); updateButtonStates(); });
        controls.add(btnStop);

        btnStep = createHeaderButton("Step");
        btnStep.addActionListener(e -> { simEngine.pause(); simEngine.step(); refreshUI(); });
        controls.add(btnStep);

        btnSpawn = createHeaderButton("+ Spawn");
        btnSpawn.addActionListener(e -> spawnProcessDialog());
        controls.add(btnSpawn);

        btnProbe = createHeaderButton("🔍 Probe");
        btnProbe.addActionListener(e -> manualProbeDialog());
        controls.add(btnProbe);

        btnInspect = createHeaderButton("📄 Inspect");
        btnInspect.addActionListener(e -> inspectProcessDialog());
        controls.add(btnInspect);

        gbc.gridx = 1; gbc.weightx = 1.0;
        header.add(controls, gbc);

        // --- Right: Config ---
        JPanel config = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        config.setOpaque(false);

        config.add(createHeaderLabel("ALGO"));
        algoCombo = createHeaderCombo(new String[]{"FIFO", "LRU", "Optimal"});
        algoCombo.addActionListener(e -> {
            String sel = (String) algoCombo.getSelectedItem();
            ReplacementPolicy p = switch (sel) {
                case "LRU" -> new LRUReplacement();
                case "Optimal" -> new OptimalReplacement();
                default -> new FIFOReplacement();
            };
            memoryManager.setPolicy(p);
            dashboardPanel.setAlgoLabel(sel);
        });
        config.add(algoCombo);

        config.add(createHeaderLabel("WORKLOAD"));
        scenarioCombo = createHeaderCombo(new String[]{"Normal", "Heavy Load", "Thrashing"});
        scenarioCombo.addActionListener(e -> {
            String sel = (String) scenarioCombo.getSelectedItem();
            SimulationEngine.SimulationMode mode = switch (sel) {
                case "Heavy Load" -> SimulationEngine.SimulationMode.HEAVY_LOAD;
                case "Thrashing"  -> SimulationEngine.SimulationMode.THRASHING;
                default           -> SimulationEngine.SimulationMode.NORMAL;
            };
            simEngine.setMode(mode);
            dashboardPanel.setModeLabel(sel);
        });
        config.add(scenarioCombo);

        gbc.gridx = 2; gbc.weightx = 0;
        header.add(config, gbc);

        return header;
    }

    private JComponent buildMainContent() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(Theme.BG_DARK);
        main.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Top Row: RAM Grid + Translation Log
        JScrollPane ramScroll = new JScrollPane(ramPanel);
        Theme.applyGlassScroll(ramScroll);
        ramScroll.setBorder(null);

        JScrollPane logScroll = new JScrollPane(translationLog);
        Theme.applyGlassScroll(logScroll);
        logScroll.setBorder(null);

        JSplitPane topSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            wrapContent("PHYSICAL MEMORY", ramScroll),
            wrapContent("ADDRESS TRANSLATION PIPELINE Log", logScroll));
        topSplit.setDividerSize(8);
        topSplit.setResizeWeight(0.6); // 60% favoring the log panel for better trace readability
        topSplit.setOpaque(false);
        topSplit.setBorder(null);

        // Bottom Row: Processes + Dashboard
        JPanel bottomRow = new JPanel(new GridLayout(1, 2, 10, 0));
        bottomRow.setOpaque(false);
        bottomRow.add(wrapContent("ACTIVE PROCESSES", processPanel));
        bottomRow.add(wrapContent("PERFORMANCE METRICS", dashboardPanel));

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topSplit, bottomRow);
        mainSplit.setDividerSize(6);
        mainSplit.setResizeWeight(0.6);
        mainSplit.setOpaque(false);
        mainSplit.setBorder(null);

        main.add(mainSplit, BorderLayout.CENTER);
        return main;
    }

    // --- UI Helpers ---
    private JPanel wrapContent(String title, JComponent content) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        JLabel l = new JLabel(title);
        l.setFont(Theme.FONT_MONO_SM);
        l.setForeground(Theme.TEXT_DIM);
        p.add(l, BorderLayout.NORTH);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private JButton createHeaderButton(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int w = getWidth();
                int h = getHeight();
                
                // Background Glass
                Color bg = getBackground();
                if (!isEnabled()) bg = Theme.GLASS_BG;
                if (getModel().isPressed()) bg = bg.darker();
                else if (getModel().isRollover()) bg = bg.brighter();
                
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, w, h, 10, 10);
                
                // Shiny Highlight (Top)
                GradientPaint shine = new GradientPaint(0, 0, new Color(255, 255, 255, 40), 
                                                      0, h/2, new Color(255, 255, 255, 0));
                g2.setPaint(shine);
                g2.fillRoundRect(1, 1, w-2, h/2, 8, 8);
                
                // Border
                g2.setColor(Theme.GLASS_BORDER);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
                
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setPreferredSize(new Dimension(110, 32));
        b.setBackground(Theme.GLASS_ACCENT);
        b.setForeground(Color.WHITE);
        b.setFont(Theme.FONT_SANS_MD);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false); // We paint it ourselves
        b.setBorderPainted(false);
        b.setOpaque(false);
        return b;
    }

    private JComboBox<String> createHeaderCombo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setPreferredSize(new Dimension(120, 28));
        c.setBackground(Theme.GLASS_ACCENT); // Use the shiny blue accent
        c.setForeground(Color.WHITE);
        c.setFont(Theme.FONT_SANS_SM);
        c.setBorder(BorderFactory.createLineBorder(Theme.GLASS_COMBO_BORDER, 1, true));
        c.setFocusable(false);
        
        // Match the glass button look where possible
        c.setOpaque(false);
        
        // Basic styling for the popup
        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setBackground(isSelected ? Theme.ACCENT : Theme.BG_DARK);
                l.setForeground(Color.WHITE);
                l.setBorder(new EmptyBorder(4, 8, 4, 8));
                return l;
            }
        });
        
        return c;
    }

    private JLabel createHeaderLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_MONO_SM);
        l.setForeground(Theme.ACCENT); // Use the bright blue accent for headers
        return l;
    }

    // Export is now handled by the File menu or can be added back if needed
    // For now we remove the side sections


    private void updateButtonStates() {
        boolean isRunning = simEngine.isRunning();
        boolean isPaused = simEngine.isPaused();
        
        // If not started, Start is enabled, Stop is disabled
        if (!isRunning) {
            btnStart.setEnabled(true);
            btnStart.setText("▶ Start");
            btnStart.setBackground(Theme.GLASS_SUCCESS);
            btnStop.setEnabled(false);
            btnStop.setText("■ Stop");
            btnStop.setBackground(Theme.GLASS_BG);
            return;
        }

        btnStart.setEnabled(isPaused);
        btnStop.setEnabled(!isPaused);
        
        if (!isPaused) {
            btnStart.setText("▶ Running...");
            btnStart.setBackground(Theme.GLASS_BG);
            btnStop.setText("■ Pause");
            btnStop.setBackground(Theme.GLASS_DANGER);
        } else {
            btnStart.setText("▶ Resume");
            btnStart.setBackground(Theme.GLASS_SUCCESS);
            btnStop.setText("■ Paused");
            btnStop.setBackground(Theme.GLASS_BG);
        }
    }

    private void manualProbeDialog() {
        List<SimProcess> procs = simEngine.getProcesses();
        if (procs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No active processes to probe.");
            return;
        }

        // --- Dialog Components ---
        JPanel p = new JPanel(new GridLayout(3, 2, 10, 10));
        p.setBackground(Theme.BG_DARK);
        
        JComboBox<String> pidCombo = new JComboBox<>(procs.stream().map(pr -> "PID " + pr.pid + " (" + pr.type + ")").toArray(String[]::new));
        JTextField segField = new JTextField("0");
        JTextField offsetField = new JTextField("0");
        
        p.add(createHeaderLabel("SELECT PROCESS:")); p.add(pidCombo);
        p.add(createHeaderLabel("SEGMENT ID:"));    p.add(segField);
        p.add(createHeaderLabel("OFFSET:"));        p.add(offsetField);

        int result = JOptionPane.showConfirmDialog(this, p, "Manual Address Translation Probe", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                int idx = pidCombo.getSelectedIndex();
                int seg = Integer.parseInt(segField.getText());
                int offset = Integer.parseInt(offsetField.getText());
                SimProcess selected = procs.get(idx);
                
                // Pause simulation so the user can see the result
                simEngine.pause();
                updateButtonStates();
                
                memoryManager.translate(selected, seg, offset);
                refreshUI();
                JOptionPane.showMessageDialog(this, "Probe Complete. Check 'TRANSLATION PIPELINE Log' for trace.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
            }
        }
    }

    private void inspectProcessDialog() {
        List<SimProcess> procs = simEngine.getProcesses();
        if (procs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No active processes to inspect.");
            return;
        }

        String[] procList = procs.stream().map(p -> "PID " + p.pid + " [" + p.type + "]").toArray(String[]::new);
        String sel = (String) JOptionPane.showInputDialog(this, "Select Process to Inspect Mapping:", "Memory Inspector", 
            JOptionPane.PLAIN_MESSAGE, null, procList, procList[0]);

        if (sel != null) {
            int pid = Integer.parseInt(sel.split(" ")[1]);
            SimProcess proc = procs.stream().filter(p -> p.pid == pid).findFirst().orElse(null);
            if (proc != null) showProcessTables(proc);
        }
    }

    private void showProcessTables(SimProcess proc) {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Theme.BG_DARK);
        tabs.setForeground(Color.WHITE);

        for (MemorySegment seg : proc.getSegments()) {
            String[] colNames = {"Page #", "Frame #", "Status", "Load Time"};
            Object[][] data = new Object[seg.pages.size()][4];
            for (int i = 0; i < seg.pages.size(); i++) {
                MemoryPage p = seg.pages.get(i);
                data[i][0] = i;
                data[i][1] = p.inMemory ? p.frameNumber : "SWAP";
                data[i][2] = p.inMemory ? "IN RAM" : "ON DISK";
                data[i][3] = p.inMemory ? p.loadTime : "-";
            }
            JTable table = new JTable(data, colNames);
            table.setEnabled(false);
            table.setBackground(Theme.BG_DARK);
            table.setForeground(Color.WHITE);
            table.setFillsViewportHeight(true);
            
            JScrollPane scroll = new JScrollPane(table);
            Theme.applyGlassScroll(scroll);
            tabs.addTab(seg.name + " (Seg " + seg.segmentNumber + ")", scroll);
        }

        JDialog d = new JDialog(this, "Internal Tables - PID " + proc.pid, true);
        d.setSize(600, 400);
        d.setLocationRelativeTo(this);
        d.add(tabs);
        d.setVisible(true);
    }

    private void spawnProcessDialog() {
        String[] types = {"SYSTEM", "GAMING", "EDITOR", "CRITICAL"};
        String sel = (String) JOptionPane.showInputDialog(this, "Select Process Personality:", "Spawn Process", 
            JOptionPane.PLAIN_MESSAGE, null, types, types[0]);
        if (sel != null) simEngine.spawnProcess(SimProcess.ProcessType.valueOf(sel), simEngine.getTick());
    }

    private void refreshUI() {
        Map<Integer, String> pidTypes = new HashMap<>();
        simEngine.getProcesses().forEach(p -> pidTypes.put(p.pid, p.type.name()));
        ramPanel.setPidTypeCache(pidTypes);
        
        ramPanel.update(memoryManager.getFrames());
        processPanel.update(simEngine.getProcesses());
        dashboardPanel.update(statsCollector);
    }

    private void exportLog() {
        JFileChooser fc = new JFileChooser();
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter pw = new PrintWriter(fc.getSelectedFile())) {
                pw.print(statsCollector.exportLog(eventLog));
                JOptionPane.showMessageDialog(this, "Log Exported!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export Failed: " + ex.getMessage());
            }
        }
    }
}
