/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package customcontrols;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

public class ModernButton extends JButton {

    private int radius = 25; // Gaano ka-round ang corners
    private boolean isHovered = false;
    private boolean isPressed = false;

    public ModernButton() {
        setOpaque(false);
        setContentAreaFilled(false); // Para hindi i-override ng Java yung background
        setFocusPainted(false); // Tanggalin yung pangit na box pag naka-click
        setBackground(new Color(0, 0, 0, 0)); // Fully transparent base
        setForeground(Color.BLACK); // Kulay ng text sa loob ng button
        setCursor(new Cursor(Cursor.HAND_CURSOR)); // Magiging kamay yung mouse pointer

        // Listener para sa Hover at Click animations
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { isHovered = true; repaint(); }
            @Override
            public void mouseExited(MouseEvent e) { isHovered = false; repaint(); }
            @Override
            public void mousePressed(MouseEvent e) { isPressed = true; repaint(); }
            @Override
            public void mouseReleased(MouseEvent e) { isPressed = false; repaint(); }
        });
    }

    public int getRadius() { return radius; }
    public void setRadius(int radius) { this.radius = radius; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Transparency levels depende kung naka-hover o naka-click
        int alphaStart = isPressed ? 150 : (isHovered ? 120 : 80);
        int alphaEnd = isPressed ? 80 : (isHovered ? 60 : 30);
        
        GradientPaint paint = new GradientPaint(0, 0, new Color(255, 255, 255, alphaStart), 
                                                w, h, new Color(255, 255, 255, alphaEnd));
        g2.setPaint(paint);
        g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);

        super.paintComponent(g); // I-drawing yung text ng button
        g2.dispose();
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Mas liliwanag ang border pag tinapatan ng mouse
        int borderAlpha = isHovered ? 255 : 150;
        g2.setColor(new Color(255, 255, 255, borderAlpha));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        g2.dispose();
    }
}