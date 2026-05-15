/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package customcontrols;




import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;
import javax.swing.Timer;

/**
 * GlassButton: Isang modernong button na may glassmorphism effect.
 * Merong "Blue Glow" effect na may malinis na mga gilid kapag nag-hover ang mouse.
 */
public class GlassButton extends JButton {

    private boolean isPressed = false;
    private int radius = 25; 
    
    // Animation properties
    private float alpha = 0.0f; // Kasalukuyang transparency ng glow (0 to 1)
    private Timer timer; // Timer para sa smooth animation

    public GlassButton() {
        super();
        // Tanggalin ang default swing styles
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        
        // Gawing puti ang default text color
        setForeground(Color.WHITE);
        // Gawing "kamay" ang mouse pointer kapag itinapat sa button
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Setup the animation timer (Smooth hover effect)
        timer = new Timer(20, e -> {
            if (model.isRollover()) { // Kung nasa ibabaw ang mouse
                alpha += 0.1f; // Dagdagan ang liwanag
                if (alpha >= 0.6f) { // Max brightness ng blue glow (60% opaque)
                    alpha = 0.6f;
                    timer.stop(); 
                }
            } else { // Kung umalis ang mouse
                alpha -= 0.1f; // Bawasan ang liwanag
                if (alpha <= 0.0f) { 
                    alpha = 0.0f;
                    timer.stop(); 
                }
            }
            repaint(); 
        });

        // Magdagdag ng animation listeners
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!timer.isRunning()) timer.start(); 
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!timer.isRunning()) timer.start(); 
            }

            @Override
            public void mousePressed(MouseEvent e) {
                isPressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // --- 1. BLUE GLOW EFFECT WITH CLEAN EDGES ---
        if (alpha > 0) {
            // Lumikha ng isang RoundRectangle shape na tumutugma sa button
            Shape buttonShape = new RoundRectangle2D.Double(0, 0, width - 1, height - 1, radius, radius);
            
            // Itakda ang shape na ito bilang clip area. Lahat ng rendering pagkatapos nito ay malilimita sa loob ng shape.
            g2.clip(buttonShape);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            
            Point2D center = new Point2D.Float(width / 2.0f, height / 2.0f);
            float[] dist = {0.0f, 1.0f}; 
            
            // DITO BINAGO ANG KULAY: Ginawang Neon Blue (0, 150, 255)
            Color[] colors = {
                new Color(0, 150, 255, 120), // Center: Glowing Blue
                new Color(0, 150, 255, 0)    // Edge: Transparent Blue
            };
            
            RadialGradientPaint p = new RadialGradientPaint(center, width, dist, colors);
            g2.setPaint(p);
            // Iguhit ang Radial Gradient sa loob ng clipped area.
            g2.fillRect(0, 0, width, height);

            // I-reset ang clip matapos ang glow rendering
            g2.setClip(null);
        }

        // --- 2. BASE GLASS BUTTON ---
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        
        if (isPressed) {
            // Kapag kinlik, mas maputi nang konti
            g2.setColor(new Color(255, 255, 255, 60)); 
        } else {
            // Default: Transparent Glass effect
            g2.setColor(new Color(255, 255, 255, 20)); 
        }
        g2.fillRoundRect(0, 0, width - 1, height - 1, radius, radius);

        // --- 3. BORDER (Outline) ---
        // Semi-transparent na puti para sa border
        g2.setColor(new Color(255, 255, 255, 150)); 
        g2.drawRoundRect(0, 0, width - 1, height - 1, radius, radius);

        // --- 4. TEXT ---
        g2.dispose();
        super.paintComponent(g); 
    }

    public int getRadius() {
        return radius;
    }

    public void setRadius(int radius) {
        this.radius = radius;
        repaint();
    }
}