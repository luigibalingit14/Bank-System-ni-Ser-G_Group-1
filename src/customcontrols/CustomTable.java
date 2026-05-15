

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package customcontrols;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

// CustomTable class extends JPanel to create a modern table with professional Light/Dark theme support
public class CustomTable extends JPanel {
    // Essential variables
    private JTable table;
    private JScrollPane scrollPane;
    private JPanel cornerPanel;
    
    // Theme management
    private boolean isDarkTheme = false;
    
    // ---- Professional Light Theme Colors (Modern UI) ----
    private Color lightRowEvenColor = new Color(248, 249, 250);      // Very light gray
    private Color lightRowOddColor = Color.WHITE;                    // Pure white
    private Color lightHoverColor = new Color(230, 242, 255);        // Light blue hover
    private Color lightSelectedColor = new Color(25, 118, 210);      // Material Blue
    private Color lightBorderColor = new Color(224, 224, 224);        // Light gray border
    private Color lightHeaderBackground = new Color(240, 242, 245);   // Light gray header
    private Color lightHeaderTextColor = new Color(33, 37, 41);       // Dark text for light header
    private Color lightOuterBorderColor = new Color(222, 226, 230);   // Light gray border
    private Color lightScrollThumbColor = new Color(189, 189, 189);   // Gray thumb
    private Color lightScrollTrackColor = new Color(245, 245, 245);   // Light track
    private Color lightSelectionTextColor = Color.WHITE;              // White selected text
    private Color lightTextColor = new Color(33, 33, 33);             // Dark gray text
    
    // ---- Professional Dark Theme Colors (Modern UI) ----
    private Color darkRowEvenColor = new Color(45, 45, 48);           // Dark gray even rows
    private Color darkRowOddColor = new Color(37, 37, 38);            // Slightly darker odd rows
    private Color darkHoverColor = new Color(52, 53, 56);             // Medium gray hover
    private Color darkSelectedColor = new Color(30, 136, 229);        // Material Light Blue
    private Color darkBorderColor = new Color(66, 66, 66);            // Dark gray border
    private Color darkHeaderBackground = new Color(30, 30, 35);       // Dark header for dark mode
    private Color darkHeaderTextColor = new Color(224, 224, 224);     // Light gray text
    private Color darkOuterBorderColor = new Color(66, 66, 66);       // Dark gray border
    private Color darkScrollThumbColor = new Color(97, 97, 97);       // Medium dark thumb
    private Color darkScrollTrackColor = new Color(45, 45, 45);       // Dark track
    private Color darkSelectionTextColor = Color.WHITE;               // White selected text
    private Color darkTextColor = new Color(224, 224, 224);           // Light gray text
    
    // Current active colors
    private Color rowEvenColor;
    private Color rowOddColor;
    private Color hoverColor;
    private Color selectedColor;
    private Color borderColor;
    private Color headerBackground;
    private Color headerTextColor;
    private Color outerBorderColor;
    private Color scrollThumbColor;
    private Color scrollTrackColor;
    private Color selectionTextColor;
    private Color textColor;
    
    private int borderSize = 1;
    private int headerHeight = 45;
    private int hoveredRow = -1;

    // Constructor
    public CustomTable() {
        setLayout(new BorderLayout());
        
        // Initialize with light theme
        applyLightTheme();

        // Initialize with empty model
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Make only Action column editable
                if (getColumnCount() > 0 && column == getColumnCount() - 1) {
                    String columnName = getColumnName(column);
                    return "Action".equals(columnName) || "Actions".equals(columnName);
                }
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (getColumnCount() > columnIndex) {
                    String columnName = getColumnName(columnIndex);
                    if ("Action".equals(columnName) || "Actions".equals(columnName)) {
                        return Object.class;
                    }
                }
                return String.class;
            }
        };

        // Initialize JTable with model
        table = new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                
                boolean selected = isRowSelected(row);
                
                if (selected) {
                    c.setBackground(selectedColor);
                    c.setForeground(selectionTextColor);
                } 
                else if (row == hoveredRow) {
                    c.setBackground(hoverColor);
                    c.setForeground(textColor);
                } 
                else {
                    c.setBackground(row % 2 == 0 ? rowEvenColor : rowOddColor);
                    c.setForeground(textColor);
                }
                
                // Set font for better readability
                c.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                
                if (c instanceof JComponent) {
                    ((JComponent) c).setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, borderSize, 0, borderColor),
                            BorderFactory.createEmptyBorder(0, 10, 0, 10)
                    ));
                }
                
                return c;
            }
        };

        // Header customization - NO CELL BORDERS
        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), headerHeight));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int col) {
                JLabel lbl = new JLabel(value != null ? value.toString() : "");
                lbl.setOpaque(true);
                lbl.setBackground(headerBackground);
                lbl.setForeground(headerTextColor);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setVerticalAlignment(SwingConstants.CENTER);
                // Remove border completely from header cells
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return lbl;
            }
        });

        table.setRowHeight(55);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(selectedColor);
        table.setSelectionForeground(selectionTextColor);
        table.setGridColor(new Color(240, 240, 240));

        // ScrollPane
        scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(outerBorderColor, 1));
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(rowOddColor);

        // Corner panel
        cornerPanel = new JPanel();
        cornerPanel.setBackground(headerBackground);
        scrollPane.setCorner(JScrollPane.UPPER_TRAILING_CORNER, cornerPanel);

        customizeScrollBar(scrollPane.getVerticalScrollBar());

        // Hover tracking
        table.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                hoveredRow = table.rowAtPoint(e.getPoint());
                table.repaint();
            }
        });
        
        // Reset hover when mouse leaves
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                hoveredRow = -1;
                table.repaint();
            }
        });

        add(scrollPane, BorderLayout.CENTER);
    }
    
    // Apply Professional Light Theme
    public void applyLightTheme() {
        isDarkTheme = false;
        rowEvenColor = lightRowEvenColor;
        rowOddColor = lightRowOddColor;
        hoverColor = lightHoverColor;
        selectedColor = lightSelectedColor;
        borderColor = lightBorderColor;
        headerBackground = lightHeaderBackground;
        headerTextColor = lightHeaderTextColor;
        outerBorderColor = lightOuterBorderColor;
        scrollThumbColor = lightScrollThumbColor;
        scrollTrackColor = lightScrollTrackColor;
        selectionTextColor = lightSelectionTextColor;
        textColor = lightTextColor;
        
        updateAllComponents();
    }
    
    // Apply Professional Dark Theme
    public void applyDarkTheme() {
        isDarkTheme = true;
        rowEvenColor = darkRowEvenColor;
        rowOddColor = darkRowOddColor;
        hoverColor = darkHoverColor;
        selectedColor = darkSelectedColor;
        borderColor = darkBorderColor;
        headerBackground = darkHeaderBackground;
        headerTextColor = darkHeaderTextColor;
        outerBorderColor = darkOuterBorderColor;
        scrollThumbColor = darkScrollThumbColor;
        scrollTrackColor = darkScrollTrackColor;
        selectionTextColor = darkSelectionTextColor;
        textColor = darkTextColor;
        
        updateAllComponents();
    }
    
    // Toggle between Light and Dark themes
    public void toggleTheme() {
        if (isDarkTheme) {
            applyLightTheme();
        } else {
            applyDarkTheme();
        }
    }
    
    // Update all components with current theme colors
    private void updateAllComponents() {
        if (table != null) {
            // Update table appearance
            table.setBackground(rowEvenColor);
            table.setForeground(textColor);
            table.setSelectionBackground(selectedColor);
            table.setSelectionForeground(selectionTextColor);
            table.repaint();
            
            // Update viewport background
            if (scrollPane != null && scrollPane.getViewport() != null) {
                scrollPane.getViewport().setBackground(rowOddColor);
            }
            
            // Update header
            if (table.getTableHeader() != null) {
                table.getTableHeader().repaint();
            }
            
            // Update scroll pane border
            if (scrollPane != null) {
                scrollPane.setBorder(BorderFactory.createLineBorder(outerBorderColor, 1));
                
                // Update corner panel
                if (cornerPanel != null) {
                    cornerPanel.setBackground(headerBackground);
                    cornerPanel.repaint();
                }
            }
            
            // Update scroll bar
            if (scrollPane != null && scrollPane.getVerticalScrollBar() != null) {
                customizeScrollBar(scrollPane.getVerticalScrollBar());
            }
        }
    }

    // Method to set table model (like normal NetBeans table)
    public void setModel(TableModel model) {
        table.setModel(model);
        setupActionColumn();
    }

    // Method to setup action column if it exists
    private void setupActionColumn() {
        TableModel model = table.getModel();
        for (int i = 0; i < model.getColumnCount(); i++) {
            String columnName = model.getColumnName(i);
            if ("Action".equals(columnName) || "Actions".equals(columnName)) {
                table.getColumnModel().getColumn(i).setCellRenderer(new ActionRenderer());
                table.getColumnModel().getColumn(i).setCellEditor(new ActionEditor(table));
                break;
            }
        }
    }

    // Method to set column names with automatic action column detection
    public void setColumnNames(String[] columnNames) {
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Check if this is an action column
                if (columnNames.length > column) {
                    String columnName = columnNames[column];
                    return "Action".equals(columnName) || "Actions".equals(columnName);
                }
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnNames.length > columnIndex) {
                    String columnName = columnNames[columnIndex];
                    if ("Action".equals(columnName) || "Actions".equals(columnName)) {
                        return Object.class;
                    }
                }
                return String.class;
            }
        };
        setModel(model);
    }

    // Method to add row
    public void addRow(Object[] rowData) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.addRow(rowData);
    }

    // Method to clear all data
    public void clearData() {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
    }

    // Method to remove row
    public void removeRow(int row) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.removeRow(row);
    }

    // Method to get the underlying table model
    public TableModel getModel() {
        return table.getModel();
    }

    // Method to get the JTable instance
    public JTable getJTable() {
        return table;
    }

    private void customizeScrollBar(JScrollBar scrollBar) {
        scrollBar.setPreferredSize(new Dimension(10, 0));
        scrollBar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = scrollThumbColor;
                this.trackColor = scrollTrackColor;
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                if (thumbBounds.isEmpty() || !scrollBar.isEnabled()) {
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(thumbColor);
                g2.fillRoundRect(thumbBounds.x, thumbBounds.y, thumbBounds.width, thumbBounds.height, 8, 8);
                g2.dispose();
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                g.setColor(trackColor);
                g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(0, 0));
                btn.setVisible(false);
                return btn;
            }
        });
    }

    // --- Getters & Setters ---
    public JTable getTable() {
        return table;
    }

    public JScrollPane getScrollPane() {
        return scrollPane;
    }
    
    public boolean isDarkTheme() {
        return isDarkTheme;
    }

    public Color getRowEvenColor() {
        return rowEvenColor;
    }

    public void setRowEvenColor(Color rowEvenColor) {
        this.rowEvenColor = rowEvenColor;
        table.repaint();
    }

    public Color getRowOddColor() {
        return rowOddColor;
    }

    public void setRowOddColor(Color rowOddColor) {
        this.rowOddColor = rowOddColor;
        if (scrollPane != null && scrollPane.getViewport() != null) {
            scrollPane.getViewport().setBackground(rowOddColor);
        }
        table.repaint();
    }

    public Color getHoverColor() {
        return hoverColor;
    }

    public void setHoverColor(Color hoverColor) {
        this.hoverColor = hoverColor;
        table.repaint();
    }

    public Color getSelectedColor() {
        return selectedColor;
    }

    public void setSelectedColor(Color selectedColor) {
        this.selectedColor = selectedColor;
        table.setSelectionBackground(selectedColor);
        table.repaint();
    }
    
    public Color getSelectionTextColor() {
        return selectionTextColor;
    }
    
    public void setSelectionTextColor(Color selectionTextColor) {
        this.selectionTextColor = selectionTextColor;
        table.setSelectionForeground(selectionTextColor);
        table.repaint();
    }
    
    public Color getTextColor() {
        return textColor;
    }
    
    public void setTextColor(Color textColor) {
        this.textColor = textColor;
        table.setForeground(textColor);
        table.repaint();
    }

    public Color getBorderColor() {
        return borderColor;
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        table.repaint();
    }

    public int getBorderSize() {
        return borderSize;
    }

    public void setBorderSize(int borderSize) {
        this.borderSize = borderSize;
        table.repaint();
    }

    public Color getHeaderBackground() {
        return headerBackground;
    }

    public void setHeaderBackground(Color headerBackground) {
        this.headerBackground = headerBackground;
        if (table.getTableHeader() != null) {
            table.getTableHeader().repaint();
        }
        if (cornerPanel != null) {
            cornerPanel.setBackground(headerBackground);
            cornerPanel.repaint();
        }
    }

    public Color getHeaderTextColor() {
        return headerTextColor;
    }

    public void setHeaderTextColor(Color headerTextColor) {
        this.headerTextColor = headerTextColor;
        if (table.getTableHeader() != null) {
            table.getTableHeader().repaint();
        }
    }

    public int getHeaderHeight() {
        return headerHeight;
    }

    public void setHeaderHeight(int headerHeight) {
        this.headerHeight = headerHeight;
        if (table.getTableHeader() != null) {
            table.getTableHeader().setPreferredSize(new Dimension(table.getTableHeader().getWidth(), headerHeight));
        }
        revalidate();
        repaint();
    }

    public Color getOuterBorderColor() {
        return outerBorderColor;
    }

    public void setOuterBorderColor(Color outerBorderColor) {
        this.outerBorderColor = outerBorderColor;
        if (scrollPane != null) {
            scrollPane.setBorder(BorderFactory.createLineBorder(outerBorderColor, 1));
        }
        repaint();
    }

    public Color getScrollThumbColor() {
        return scrollThumbColor;
    }

    public void setScrollThumbColor(Color scrollThumbColor) {
        this.scrollThumbColor = scrollThumbColor;
        if (scrollPane != null && scrollPane.getVerticalScrollBar() != null) {
            customizeScrollBar(scrollPane.getVerticalScrollBar());
        }
        repaint();
    }

    public Color getScrollTrackColor() {
        return scrollTrackColor;
    }

    public void setScrollTrackColor(Color scrollTrackColor) {
        this.scrollTrackColor = scrollTrackColor;
        if (scrollPane != null && scrollPane.getVerticalScrollBar() != null) {
            customizeScrollBar(scrollPane.getVerticalScrollBar());
        }
        repaint();
    }

    public void setRowSorter(RowSorter<? extends TableModel> sorter) {
        table.setRowSorter(sorter);
    }
    
    // Rounded Button Component
    class RoundedButton extends JButton {
        private Color bgColor;
        private Color hoverColor;
        private int radius = 20;
        
        public RoundedButton(String text, Color bg, Color hover) {
            super(text);
            this.bgColor = bg;
            this.hoverColor = hover;
            
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(Color.WHITE);
            setBackground(bgColor);
            setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setContentAreaFilled(false);
            setOpaque(false);
            
            // Add hover effect
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    setBackground(hoverColor);
                    repaint();
                }
                
                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    setBackground(bgColor);
                    repaint();
                }
            });
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Paint rounded background
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            
            // Paint text
            super.paintComponent(g);
            g2.dispose();
        }
        
        @Override
        protected void paintBorder(Graphics g) {
            // No border for cleaner look
        }
    }
    
    // Action Renderer class - Rounded buttons without icons
    class ActionRenderer extends JPanel implements TableCellRenderer {
        private final RoundedButton btnEdit;
        private final RoundedButton btnDelete;
        private final JLabel separator = new JLabel("    ");

        public ActionRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
            setOpaque(true);
            
            // Green Edit Button
            btnEdit = new RoundedButton(
                "Edit", 
                new Color(40, 167, 69),   // Bootstrap Success Green
                new Color(33, 136, 56)    // Darker Green for hover
            );
            btnEdit.setPreferredSize(new Dimension(85, 38));
            
            // Red Delete Button
            btnDelete = new RoundedButton(
                "Delete", 
                new Color(220, 53, 69),   // Bootstrap Danger Red
                new Color(187, 45, 59)    // Darker Red for hover
            );
            btnDelete.setPreferredSize(new Dimension(85, 38));
            
            add(btnEdit);
            add(separator);
            add(btnDelete);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
        ) {
            if (isSelected) {
                setBackground(selectedColor);
            } else if (row == hoveredRow) {
                setBackground(hoverColor);
            } else {
                setBackground(row % 2 == 0 ? rowEvenColor : rowOddColor);
            }
            return this;
        }
    }

    // Action Editor class - Rounded buttons with functionality
    class ActionEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        private final RoundedButton btnEdit;
        private final RoundedButton btnDelete;
        private final JLabel separator = new JLabel("    ");
        private int row;

        public ActionEditor(JTable table) {
            panel.setOpaque(true);
            
            // Green Edit Button
            btnEdit = new RoundedButton(
                "Edit", 
                new Color(40, 167, 69),   // Bootstrap Success Green
                new Color(33, 136, 56)    // Darker Green for hover
            );
            btnEdit.setPreferredSize(new Dimension(85, 38));
            
            // Red Delete Button
            btnDelete = new RoundedButton(
                "Delete", 
                new Color(220, 53, 69),   // Bootstrap Danger Red
                new Color(187, 45, 59)    // Darker Red for hover
            );
            btnDelete.setPreferredSize(new Dimension(85, 38));
            
            panel.add(btnEdit);
            panel.add(separator);
            panel.add(btnDelete);

            // Handle Edit button click event
            btnEdit.addActionListener(e -> {
                fireEditingStopped();
                if (actionListener != null) {
                    Object id = table.getValueAt(row, 0);
                    if (id != null) {
                        try {
                            actionListener.onEdit(Integer.parseInt(id.toString()));
                        } catch (NumberFormatException ex) {
                            // Handle if ID is not an integer
                        }
                    }
                }
            });

            // Handle Delete button click event
            btnDelete.addActionListener(e -> {
                fireEditingStopped();
                if (actionListener != null) {
                    Object id = table.getValueAt(row, 0);
                    if (id != null) {
                        try {
                            actionListener.onDelete(Integer.parseInt(id.toString()));
                        } catch (NumberFormatException ex) {
                            // Handle if ID is not an integer
                        }
                    }
                }
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.row = row;
            if (isSelected) {
                panel.setBackground(selectedColor);
            } else if (row == hoveredRow) {
                panel.setBackground(hoverColor);
            } else {
                panel.setBackground(row % 2 == 0 ? rowEvenColor : rowOddColor);
            }
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return null;
        }
    }

    public interface ActionListener {
        void onEdit(int id);
        void onDelete(int id);
    }
    
    private ActionListener actionListener;

    public void setActionListener(ActionListener listener) {
        this.actionListener = listener;
    }
}
