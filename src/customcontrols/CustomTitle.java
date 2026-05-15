

package customcontrols;

import javax.swing.*;
import java.awt.*;

public class CustomTitle extends JPanel {
    private String title;
    private Color lineColor = new Color(180, 180, 180);
    private Color textColor = Color.BLACK;
    private Font titleFont = new Font("Segoe UI", Font.BOLD, 16);
    private float lineThickness = 2f;

    // Default constructor (important for NetBeans)
    public CustomTitle() {
        this("Default Title");
    }

    public CustomTitle(String title) {
        this.title = title;
        setOpaque(false);
        setPreferredSize(new Dimension(400, 40));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        g2.setFont(titleFont);
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(title);
        int textHeight = fm.getAscent();

        int centerY = height / 2;
        int textY = centerY + textHeight / 3;

        int gap = 10;
        int lineY = centerY;
        int leftLineEndX = (width - textWidth) / 2 - gap;
        int rightLineStartX = (width + textWidth) / 2 + gap;

        // Use dynamic line thickness
        g2.setColor(lineColor);
        g2.setStroke(new BasicStroke(lineThickness));

        // Draw lines
        g2.drawLine(3, lineY, leftLineEndX, lineY);
        g2.drawLine(rightLineStartX, lineY, width - 3, lineY);

        // Draw title
        g2.setColor(textColor);
        g2.drawString(title, (width - textWidth) / 2, textY);

        g2.dispose();
    }

    // Getters and Setters

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        repaint();
    }

    public Color getLineColor() {
        return lineColor;
    }

    public void setLineColor(Color lineColor) {
        this.lineColor = lineColor;
        repaint();
    }

    public Color getTextColor() {
        return textColor;
    }

    public void setTextColor(Color textColor) {
        this.textColor = textColor;
        repaint();
    }

    public Font getTitleFont() {
        return titleFont;
    }

    public void setTitleFont(Font titleFont) {
        this.titleFont = titleFont;
        repaint();
    }

    // New getter/setter for line thickness
    public float getLineThickness() {
        return lineThickness;
    }

    public void setLineThickness(float lineThickness) {
        this.lineThickness = lineThickness;
        repaint();
    }
}
