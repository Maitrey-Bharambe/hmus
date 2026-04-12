package hmus.ui;

import hmus.model.AddressTranslation;
import hmus.ui.util.Theme;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Address Translation Log Panel with modernized terminal style.
 */
public class TranslationLogPanel extends JPanel {

    private static final int MAX_ENTRIES = 20;

    private final JTextPane textPane;
    private final StyledDocument doc;
    private final Deque<AddressTranslation> entries = new ArrayDeque<>();

    private final SimpleAttributeSet styleHeader = new SimpleAttributeSet();
    private final SimpleAttributeSet styleInfo   = new SimpleAttributeSet();
    private final SimpleAttributeSet styleHit    = new SimpleAttributeSet();
    private final SimpleAttributeSet styleFault  = new SimpleAttributeSet();
    private final SimpleAttributeSet styleResult = new SimpleAttributeSet();
    private final SimpleAttributeSet styleDivider= new SimpleAttributeSet();

    public TranslationLogPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_DARK);

        textPane = new JTextPane();
        textPane.setEditable(false);
        textPane.setBackground(new Color(25, 26, 28));
        textPane.setFont(Theme.FONT_MONO_SM);
        doc = textPane.getStyledDocument();

        // Style setup
        StyleConstants.setForeground(styleInfo, Theme.TEXT_DIM);
        StyleConstants.setForeground(styleHit, Theme.SUCCESS);
        StyleConstants.setForeground(styleFault, Theme.DANGER);
        StyleConstants.setBold(styleFault, true);
        StyleConstants.setForeground(styleResult, Theme.ACCENT);
        StyleConstants.setBold(styleResult, true);
        StyleConstants.setForeground(styleDivider, new Color(50, 50, 50));

        JScrollPane scroll = new JScrollPane(textPane);
        scroll.setBorder(null);
        Theme.applyGlassScroll(scroll);
        add(scroll, BorderLayout.CENTER);
    }

    public void addTranslation(AddressTranslation t) {
        synchronized (entries) {
            entries.addFirst(t);
            if (entries.size() > MAX_ENTRIES) entries.removeLast();
        }
        SwingUtilities.invokeLater(this::rebuildDocument);
    }

    private void rebuildDocument() {
        try {
            doc.remove(0, doc.getLength());
            synchronized (entries) {
                for (AddressTranslation t : entries) {
                    appendTranslation(t);
                }
            }
            textPane.setCaretPosition(0);
        } catch (BadLocationException e) { /* ignore */ }
    }

    private void appendTranslation(AddressTranslation t) throws BadLocationException {
        Color hc = Theme.PROCESS_COLORS.getOrDefault(
            t.processType != null ? t.processType.name() : "SYSTEM", Theme.ACCENT);
        
        SimpleAttributeSet hdr = new SimpleAttributeSet();
        StyleConstants.setForeground(hdr, hc);
        StyleConstants.setBold(hdr, true);

        String outcome = t.segmentFault ? " [SEG FAULT]" : t.pageFault ? " [PAGE FAULT]" : " [HIT]";
        doc.insertString(doc.getLength(),
            String.format("T%d P%d[%s]%s\n", t.tick, t.pid,
                t.processType != null ? t.processType.name() : "?", outcome),
            hdr);

        for (AddressTranslation.Step step : t.steps) {
            SimpleAttributeSet style = switch (step.type) {
                case HIT -> styleHit;
                case FAULT, ERROR -> styleFault;
                case RESULT -> styleResult;
                default -> styleInfo;
            };
            doc.insertString(doc.getLength(),
                String.format("  %-14s %s\n", step.label, step.detail), style);
        }

        doc.insertString(doc.getLength(), "  " + "—".repeat(40) + "\n", styleDivider);
    }
}
