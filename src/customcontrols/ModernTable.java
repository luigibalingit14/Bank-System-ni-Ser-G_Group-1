/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package customcontrols;



import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class ModernTable extends JTable {

    public ModernTable() {
        setOpaque(false);
        setBackground(new Color(0, 0, 0, 0)); // Transparent table body
        setForeground(Color.BLACK); // Kulay ng text ng data
        setGridColor(new Color(255, 255, 255, 150)); // Kulay ng linya
        setRowHeight(35); // Mas maluwag/malaking rows para mukhang modern
        setShowHorizontalLines(true);
        setShowVerticalLines(false); // Horizontal lines lang para malinis tingnan
        
        // Kulay pag kinlick mo yung row
        setSelectionBackground(new Color(255, 255, 255, 180)); 
        setSelectionForeground(Color.BLACK);

        // Styling sa Table Header (Yung mga titles sa taas tulad ng "ID", "Name")
        getTableHeader().setOpaque(false);
        getTableHeader().setBackground(new Color(0, 0, 0, 0));
        getTableHeader().setPreferredSize(new Dimension(getTableHeader().getWidth(), 45));
        
        getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(new Color(255, 255, 255, 80)); // Semi-transparent header
                c.setForeground(Color.BLACK);
                c.setFont(c.getFont().deriveFont(Font.BOLD, 14f)); // Naka-bold ang title
                ((DefaultTableCellRenderer) c).setHorizontalAlignment(CENTER);
                return c;
            }
        });

        // Styling sa mga Cells (Para transparent din at gitna ang text)
        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                ((DefaultTableCellRenderer) c).setOpaque(false); // I-allow lumusot yung glass background
                ((DefaultTableCellRenderer) c).setHorizontalAlignment(CENTER);
                return c;
            }
        });
    }
}