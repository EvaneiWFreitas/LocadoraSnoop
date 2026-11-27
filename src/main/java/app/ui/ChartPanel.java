package app.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JPanel;

public final class ChartPanel extends JPanel {
    private String title;
    private List<List<Object>> data = List.of();

    public ChartPanel(String title, List<List<Object>> data) {
        this.title = title;
        this.data = data;
        setPreferredSize(new Dimension(480, 260));
    }

    public void setData(String title, List<List<Object>> data) {
        this.title = title;
        this.data = data == null ? List.of() : data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        Color foreground = getForeground();
        g2.setColor(foreground);
        g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
        g2.drawString(title, 14, 22);
        if (data.isEmpty()) {
            g2.setFont(getFont().deriveFont(11f));
            g2.drawString("Sem dados no período", 14, h / 2);
            g2.dispose();
            return;
        }
        int left = 40;
        int right = 14;
        int top = 38;
        int bottom = 42;
        int chartH = h - top - bottom;
        int chartW = w - left - right;
        double max = data.stream().mapToDouble(r -> number(r.get(1))).max().orElse(1);
        if (max <= 0) max = 1;
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(foreground.brighter().brighter());
        for (int i = 0; i <= 4; i++) {
            int y = top + chartH - (chartH / 4) * i;
            g2.drawLine(left, y, left + chartW, y);
            g2.setFont(getFont().deriveFont(9f));
            g2.drawString(String.valueOf(Math.round(max * i / 4)), 4, y + 4);
            g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
        }
        int bars = Math.min(data.size(), 12);
        int slot = chartW / bars;
        int barW = Math.max(10, slot - 16);
        Color bar = new Color(79, 195, 247);
        for (int i = 0; i < bars; i++) {
            var row = data.get(i);
            double value = number(row.get(1));
            int barH = (int) (value / max * chartH);
            int x = left + i * slot + (slot - barW) / 2;
            int y = top + chartH - barH;
            g2.setColor(bar);
            g2.fillRoundRect(x, y, barW, Math.max(2, barH), 6, 6);
            g2.setColor(foreground);
            g2.setFont(getFont().deriveFont(9f));
            FontMetrics fm = g2.getFontMetrics();
            String label = String.valueOf(row.get(0));
            if (label.length() > 10) label = label.substring(0, 10);
            g2.drawString(label, x + (barW - fm.stringWidth(label)) / 2, h - 16);
            g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
        }
        g2.dispose();
    }

    private double number(Object value) {
        if (value instanceof Number n) return n.doubleValue();
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (Exception e) {
            return 0;
        }
    }
}
