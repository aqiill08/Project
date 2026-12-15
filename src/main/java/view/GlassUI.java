package view;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class GlassUI {

    // 1. Latar Belakang Midnight Liquid Gradient (Harmonis & Tidak Silau)
    public static class LiquidBackgroundPanel extends JPanel {
        public LiquidBackgroundPanel(LayoutManager layout) {
            super(layout);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Gradasi utama Deep Midnight -> Slate Navy
            GradientPaint bg = new GradientPaint(
                0, 0, new Color(9, 13, 24),
                w, h, new Color(17, 27, 48)
            );
            g2.setPaint(bg);
            g2.fillRect(0, 0, w, h);

            // Ambient Glow Cyan lembut di kiri atas
            RadialGradientPaint orb1 = new RadialGradientPaint(
                new Point((int) (w * 0.15), (int) (h * 0.2)),
                Math.max(w, h) * 0.45f,
                new float[]{0f, 1f},
                new Color[]{new Color(14, 165, 233, 55), new Color(14, 165, 233, 0)}
            );
            g2.setPaint(orb1);
            g2.fillRect(0, 0, w, h);

            // Ambient Glow Indigo lembut di kanan bawah
            RadialGradientPaint orb2 = new RadialGradientPaint(
                new Point((int) (w * 0.85), (int) (h * 0.8)),
                Math.max(w, h) * 0.5f,
                new float[]{0f, 1f},
                new Color[]{new Color(99, 102, 241, 50), new Color(99, 102, 241, 0)}
            );
            g2.setPaint(orb2);
            g2.fillRect(0, 0, w, h);

            g2.dispose();
        }
    }

    // 2. Panel Kaca Gelap (Dark Frosted Glass) dengan Kontras Tinggi
    public static class GlassPanel extends JPanel {
        private int arc = 22;

        public GlassPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        public GlassPanel(LayoutManager layout, int arc) {
            super(layout);
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Shape round = new RoundRectangle2D.Float(1, 1, w - 2, h - 2, arc, arc);

            // Lapisan kaca gelap agar teks putih sangat tajam terbaca
            g2.setColor(new Color(15, 23, 42, 185));
            g2.fill(round);

            // Kilau refleksi lembut dari atas ke bawah
            GradientPaint glassSheen = new GradientPaint(
                0, 0, new Color(255, 255, 255, 26),
                0, h, new Color(255, 255, 255, 4)
            );
            g2.setPaint(glassSheen);
            g2.fill(round);

            // Garis tepi kaca mengilap (Specular Rim)
            GradientPaint rim = new GradientPaint(
                0, 0, new Color(255, 255, 255, 95),
                w, h, new Color(148, 163, 184, 40)
            );
            g2.setPaint(rim);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(round);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // 3. Tombol Kaca Modern
    public static class GlassButton extends JButton {
        private Color baseColor;
        private boolean hovered = false;
        private int arc = 14;

        public GlassButton(String text, Color baseColor) {
            super(text);
            this.baseColor = baseColor;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Shape round = new RoundRectangle2D.Float(1, 1, w - 2, h - 2, arc, arc);

            int alpha = hovered ? 245 : 205;
            Color c1 = new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), alpha);
            Color c2 = new Color(
                Math.max(0, baseColor.getRed() - 28),
                Math.max(0, baseColor.getGreen() - 28),
                Math.max(0, baseColor.getBlue() - 28),
                alpha
            );

            g2.setPaint(new GradientPaint(0, 0, c1, 0, h, c2));
            g2.fill(round);

            // Kilau atas tombol
            g2.setPaint(new GradientPaint(
                0, 0, new Color(255, 255, 255, hovered ? 75 : 45),
                0, h / 2f, new Color(255, 255, 255, 0)
            ));
            g2.fill(round);

            g2.setColor(new Color(255, 255, 255, hovered ? 160 : 85));
            g2.setStroke(new BasicStroke(1.1f));
            g2.draw(round);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // 4. Input TextField Kaca Gelap (Teks Tajam & Kontras)
    public static class GlassTextField extends JTextField {
        public GlassTextField() {
            setOpaque(false);
            setForeground(Color.WHITE);
            setCaretColor(new Color(56, 189, 248));
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setBorder(new EmptyBorder(6, 12, 6, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape round = new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);

            g2.setColor(isEditable() ? new Color(8, 13, 26, 180) : new Color(15, 23, 42, 110));
            g2.fill(round);

            g2.setColor(isEditable() ? new Color(125, 211, 252, 95) : new Color(255, 255, 255, 35));
            g2.setStroke(new BasicStroke(1.1f));
            g2.draw(round);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // 5. Input PasswordField Kaca Gelap
    public static class GlassPasswordField extends JPasswordField {
        public GlassPasswordField() {
            setOpaque(false);
            setForeground(Color.WHITE);
            setCaretColor(new Color(56, 189, 248));
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setBorder(new EmptyBorder(6, 12, 6, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape round = new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);

            g2.setColor(new Color(8, 13, 26, 180));
            g2.fill(round);

            g2.setColor(new Color(125, 211, 252, 95));
            g2.setStroke(new BasicStroke(1.1f));
            g2.draw(round);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // 6. Menghapus Kotak Biru Bawaan JTabbedPane & Mengubahnya Jadi Pill Glass Tabs
    public static void styleGlassTabs(JTabbedPane tabbedPane) {
        tabbedPane.setOpaque(false);
        tabbedPane.setForeground(Color.WHITE);
        tabbedPane.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                contentBorderInsets = new Insets(8, 0, 0, 0);
                tabAreaInsets = new Insets(4, 2, 4, 2);
            }

            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Shape pill = new RoundRectangle2D.Float(x + 2, y + 2, w - 6, h - 4, 14, 14);

                if (isSelected) {
                    g2.setColor(new Color(14, 165, 233, 210));
                    g2.fill(pill);
                    g2.setColor(new Color(255, 255, 255, 160));
                } else {
                    g2.setColor(new Color(15, 23, 42, 160));
                    g2.fill(pill);
                    g2.setColor(new Color(255, 255, 255, 55));
                }
                g2.setStroke(new BasicStroke(1.1f));
                g2.draw(pill);
                g2.dispose();
            }

            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {}

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {}

            @Override
            protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex, Rectangle iconRect, Rectangle textRect, boolean isSelected) {}

            @Override
            protected int calculateTabHeight(int tabPlacement, int tabIndex, int fontHeight) {
                return 36;
            }
        });
    }

    // 7. Tabel Gelap Kontras Tinggi
    public static void styleGlassTable(JTable table, JScrollPane scrollPane) {
        table.setOpaque(true);
        table.setBackground(new Color(13, 20, 38));
        table.setForeground(new Color(248, 250, 252));
        table.setRowHeight(34);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setGridColor(new Color(30, 41, 59));
        table.setSelectionBackground(new Color(2, 132, 199));
        table.setSelectionForeground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(9, 14, 28));
        header.setForeground(new Color(56, 189, 248));
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)));

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                if (isSel) {
                    lbl.setBackground(new Color(2, 132, 199));
                } else {
                    lbl.setBackground(row % 2 == 0 ? new Color(13, 20, 38) : new Color(19, 29, 52));
                }
                lbl.setForeground(new Color(248, 250, 252));
                return lbl;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);

        scrollPane.setOpaque(true);
        scrollPane.getViewport().setOpaque(true);
        scrollPane.getViewport().setBackground(new Color(13, 20, 38));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85), 1));
    }

    public static void styleGlassComboBox(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        combo.setBackground(new Color(15, 23, 42));
        combo.setForeground(Color.WHITE);
    }

    public static JLabel createLabel(String text, int size, boolean bold, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size));
        lbl.setForeground(color);
        return lbl;
    }
}