    /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package customcontrols;



import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JPasswordField;

public class ModernPasswordField extends JPasswordField {

    private String placeholder = "";
    private int radius = 25;

    public ModernPasswordField() {
        setOpaque(false);
        setBackground(new Color(0, 0, 0, 0)); // 0% opacity para pumasok ang glass effect
        setMargin(new Insets(5, 15, 5, 15));
        setForeground(Color.BLACK); // Kulay ng text (mga tuldok)
        setCaretColor(Color.BLACK); // Kulay ng blinking cursor
        setEchoChar('•'); // Ang character na lalabas pag nag-type (bullet)

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }
            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    public String getPlaceholder() {
        return placeholder;
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    public int getRadius() {
        return radius;
    }

    public void setRadius(int radius) {
        this.radius = radius;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // GLASSMORPHISM BACKGROUND
        int alphaStart = isFocusOwner() ? 120 : 80;
        int alphaEnd = isFocusOwner() ? 60 : 30;
        
        GradientPaint paint = new GradientPaint(0, 0, new Color(255, 255, 255, alphaStart), 
                                                w, h, new Color(255, 255, 255, alphaEnd));
        g2.setPaint(paint);
        g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);

        super.paintComponent(g);

        // PLACEHOLDER / HINT TEXT
        // getPassword().length ang ginagamit sa JPasswordField imbes na getText()
        if (getPassword().length == 0 && placeholder != null && !placeholder.isEmpty()) {
            g2.setColor(new Color(255, 255, 255, 170)); // Semi-transparent white para sa hint
            g2.setFont(getFont().deriveFont(java.awt.Font.ITALIC));
            FontMetrics fm = g2.getFontMetrics();
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(placeholder, getInsets().left, y);
        }
        g2.dispose();
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // BORDER
        int borderAlpha = isFocusOwner() ? 255 : 150;
        g2.setColor(new Color(255, 255, 255, borderAlpha));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        
        g2.dispose();
    }
}