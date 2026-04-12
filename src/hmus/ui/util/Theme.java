package hmus.ui.util;

import java.awt.*;
import java.util.Map;

/**
 * HMUS Theme — Defines the premium visual language for the application.
 * Uses a refined palette with consistent spacing and typography.
 */
public class Theme {
    // --- Colors: Primary ---
    public static final Color BG_DARK      = new Color(30, 31, 34);
    public static final Color BG_CARD      = new Color(43, 45, 48, 220); // Semi-transparent
    public static final Color ACCENT       = new Color(0x378ADD);
    public static final Color ACCENT_SOFT  = new Color(55, 138, 221, 40);
    public static final Color GLASS_BG     = new Color(255, 255, 255, 18);
    public static final Color GLASS_BORDER = new Color(255, 255, 255, 30);
    public static final Color GLASS_SUCCESS= new Color(34, 197, 94, 100);
    public static final Color GLASS_DANGER = new Color(239, 68, 68, 100);
    public static final Color GLASS_ACCENT = new Color(55, 138, 221, 100);
    public static final Color GLASS_COMBO_BG = new Color(255, 255, 255, 10);
    public static final Color GLASS_COMBO_BORDER = new Color(255, 255, 255, 25);
    
    // --- Colors: Functional ---
    public static final Color SUCCESS     = new Color(0x1D9E75);
    public static final Color WARNING     = new Color(0xD85A30);
    public static final Color DANGER      = new Color(0xD4537E);
    public static final Color INFO        = new Color(0x378ADD);
    
    // --- Colors: Surfaces ---
    public static final Color TEXT_MAIN   = new Color(224, 224, 224);
    public static final Color TEXT_DIM    = new Color(160, 160, 160);
    public static final Color BORDER      = new Color(60, 63, 65);
    
    // --- Process Type Colors ---
    public static final Map<String, Color> PROCESS_COLORS = Map.of(
        "SYSTEM",   new Color(0x378ADD),
        "GAMING",   new Color(0x22C55E),
        "EDITOR",   new Color(0xF59E0B),
        "CRITICAL", new Color(0xEF4444)
    );

    // --- Fonts ---
    public static final Font FONT_MONO_SM  = new Font("Consolas", Font.PLAIN, 10);
    public static final Font FONT_MONO_MD  = new Font("Consolas", Font.PLAIN, 12);
    public static final Font FONT_SANS_SM  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SANS_MD  = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SANS_LG  = new Font("Segoe UI", Font.BOLD, 18);

    /** Helper to create a modern rounded panel style */
    public static void applyCardStyle(javax.swing.JComponent c) {
        c.setBackground(BG_CARD);
        c.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(BORDER, 1, true),
            javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
    }

    /** Applies the custom Aero glass scrollbar to a JScrollPane */
    public static void applyGlassScroll(javax.swing.JScrollPane scroll) {
        scroll.getVerticalScrollBar().setUI(new hmus.ui.util.GlassScrollBarUI());
        scroll.getHorizontalScrollBar().setUI(new hmus.ui.util.GlassScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new java.awt.Dimension(8, 0));
        scroll.getHorizontalScrollBar().setPreferredSize(new java.awt.Dimension(0, 8));
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
    }
}
