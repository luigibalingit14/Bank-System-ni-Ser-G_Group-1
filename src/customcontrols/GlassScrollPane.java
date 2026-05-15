package customcontrols;

import javax.swing.JScrollPane;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.awt.BasicStroke;
import javax.swing.BorderFactory;
import javax.swing.JViewport;

public class GlassScrollPane extends JScrollPane {

    public GlassScrollPane() {
        setOpaque(false);
        setBackground(new Color(0, 0, 0, 0));
        setBorder(BorderFactory.createEmptyBorder()); 
        
        // 1. Transparent Table Viewport
        JViewport viewport = getViewport();
        if (viewport != null) {
            viewport.setOpaque(false);
            viewport.setBackground(new Color(0, 0, 0, 0));
        }
        
        // 2. ITO ANG SIKRETO: Transparent Header Viewport!
        // Dito nanggagaling yung nakakainis na gray background.
        setColumnHeader(new JViewport());
        getColumnHeader().setOpaque(false);
        getColumnHeader().setBackground(new Color(0, 0, 0, 0));
    }

    @Override
    public void paint(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        int arc = 25; 
        Shape roundEdge = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        
        // Background ng buong table (Glass Effect)
        g2.setColor(new Color(255, 255, 255, 25)); 
        g2.fill(roundEdge);
        
        g2.clip(roundEdge);
        super.paint(g2); 
        
        g2.setClip(null);
        
        // Puting Border
        g2.setColor(new Color(255, 255, 255, 70)); 
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, arc, arc));
        
        g2.dispose();
    }
}