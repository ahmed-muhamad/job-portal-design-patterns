package com.jobportal.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Collection of modern styled UI components
 */
public class ModernComponents {
    
    /**
     * Creates a modern styled button
     */
    public static JButton createButton(String text, boolean isPrimary) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color bgColor;
                if (!isEnabled()) {
                    bgColor = ModernTheme.SURFACE_ELEVATED;
                } else if (getModel().isPressed()) {
                    bgColor = isPrimary ? ModernTheme.PRIMARY_DARK : ModernTheme.SURFACE_HOVER;
                } else if (getModel().isRollover()) {
                    bgColor = isPrimary ? ModernTheme.PRIMARY_LIGHT : ModernTheme.SURFACE_ELEVATED;
                } else {
                    bgColor = isPrimary ? ModernTheme.PRIMARY : ModernTheme.SURFACE_ELEVATED;
                }
                
                g2.setColor(bgColor);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                
                g2.setColor(getForeground());
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(getText());
                int textHeight = fm.getAscent();
                g2.drawString(getText(), (getWidth() - textWidth) / 2, (getHeight() + textHeight) / 2 - 2);
                
                g2.dispose();
            }
        };
        
        button.setFont(ModernTheme.FONT_BODY);
        button.setForeground(ModernTheme.TEXT_PRIMARY);
        button.setBackground(isPrimary ? ModernTheme.PRIMARY : ModernTheme.SURFACE_ELEVATED);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 40));
        
        return button;
    }
    
    /**
     * Creates a modern styled text field
     */
    public static JTextField createTextField(int columns) {
        JTextField textField = new JTextField();
        styleTextField(textField);
        return textField;
    }
    
    /**
     * Creates a modern styled password field
     */
    public static JPasswordField createPasswordField(int columns) {
        JPasswordField passwordField = new JPasswordField();
        styleTextField(passwordField);
        return passwordField;
    }
    
    private static void styleTextField(JTextField textField) {
        textField.setFont(ModernTheme.FONT_BODY);
        textField.setBackground(ModernTheme.SURFACE_ELEVATED);
        textField.setForeground(ModernTheme.TEXT_PRIMARY);
        textField.setCaretColor(ModernTheme.TEXT_PRIMARY);
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ModernTheme.BORDER, 1),
            new EmptyBorder(8, 12, 8, 12)
        ));
        
        textField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                textField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ModernTheme.BORDER_FOCUS, 2),
                    new EmptyBorder(7, 11, 7, 11)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                textField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ModernTheme.BORDER, 1),
                    new EmptyBorder(8, 12, 8, 12)
                ));
            }
        });
    }
    
    /**
     * Creates a modern styled text area
     */
    public static JTextArea createTextArea(int rows, int cols) {
        JTextArea textArea = new JTextArea(rows, cols);
        textArea.setFont(ModernTheme.FONT_BODY);
        textArea.setBackground(ModernTheme.SURFACE_ELEVATED);
        textArea.setForeground(ModernTheme.TEXT_PRIMARY);
        textArea.setCaretColor(ModernTheme.TEXT_PRIMARY);
        textArea.setBorder(new EmptyBorder(12, 12, 12, 12));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        return textArea;
    }
    
    /**
     * Creates a modern styled combo box
     */
    public static JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setFont(ModernTheme.FONT_BODY);
        comboBox.setBackground(ModernTheme.SURFACE_ELEVATED);
        comboBox.setForeground(ModernTheme.TEXT_PRIMARY);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ModernTheme.BORDER, 1),
            new EmptyBorder(6, 12, 6, 12)
        ));
        
        // Set UI to get better control over appearance
        comboBox.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton("▼") {
                    @Override
                    protected void paintComponent(Graphics g) {
                        g.setColor(ModernTheme.SURFACE_ELEVATED);
                        g.fillRect(0, 0, getWidth(), getHeight());
                        g.setColor(ModernTheme.TEXT_SECONDARY);
                        g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                        FontMetrics fm = g.getFontMetrics();
                        int x = (getWidth() - fm.stringWidth("▼")) / 2;
                        int y = (getHeight() + fm.getAscent()) / 2 - 2;
                        g.drawString("▼", x, y);
                    }
                };
                button.setBackground(ModernTheme.SURFACE_ELEVATED);
                button.setForeground(ModernTheme.TEXT_SECONDARY);
                button.setBorder(BorderFactory.createEmptyBorder());
                button.setFocusPainted(false);
                button.setContentAreaFilled(false);
                return button;
            }
            
            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(ModernTheme.SURFACE_ELEVATED);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
        
        // Style the dropdown popup
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, 
                                                         int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setFont(ModernTheme.FONT_BODY);
                label.setOpaque(true);
                if (isSelected) {
                    label.setBackground(ModernTheme.PRIMARY);
                    label.setForeground(ModernTheme.TEXT_PRIMARY);
                } else {
                    label.setBackground(ModernTheme.SURFACE_ELEVATED);
                    label.setForeground(ModernTheme.TEXT_PRIMARY);
                }
                label.setBorder(new EmptyBorder(6, 12, 6, 12));
                return label;
            }
        });
        
        // Add listener to style popup when shown
        comboBox.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                Object popup = comboBox.getAccessibleContext().getAccessibleChild(0);
                if (popup instanceof javax.swing.plaf.basic.BasicComboPopup) {
                    javax.swing.plaf.basic.BasicComboPopup basicPopup = (javax.swing.plaf.basic.BasicComboPopup) popup;
                    basicPopup.setBorder(BorderFactory.createLineBorder(ModernTheme.BORDER, 1));
                    JList<?> list = basicPopup.getList();
                    list.setBackground(ModernTheme.SURFACE_ELEVATED);
                    list.setSelectionBackground(ModernTheme.PRIMARY);
                    list.setSelectionForeground(ModernTheme.TEXT_PRIMARY);
                }
            }
            
            @Override
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {}
            
            @Override
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {}
        });
        
        return comboBox;
    }
    
    /**
     * Creates a modern styled label
     */
    public static JLabel createLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }
    
    /**
     * Creates a modern styled scroll pane
     */
    public static JScrollPane createScrollPane(Component view) {
        JScrollPane scrollPane = new JScrollPane(view);
        scrollPane.setBackground(ModernTheme.SURFACE_DARK);
        scrollPane.setBorder(BorderFactory.createLineBorder(ModernTheme.BORDER, 1));
        scrollPane.getViewport().setBackground(ModernTheme.SURFACE_DARK);
        
        // Style scrollbar
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scrollPane.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        
        return scrollPane;
    }
    
    /**
     * Creates a modern styled panel
     */
    public static JPanel createPanel(Color background) {
        JPanel panel = new JPanel();
        panel.setBackground(background);
        return panel;
    }
    
    /**
     * Creates a card panel with rounded corners
     */
    public static JPanel createCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setBackground(ModernTheme.SURFACE_DARK);
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(ModernTheme.PADDING_MEDIUM, ModernTheme.PADDING_MEDIUM, 
                                       ModernTheme.PADDING_MEDIUM, ModernTheme.PADDING_MEDIUM));
        return card;
    }
    
    /**
     * Custom ScrollBar UI for modern look
     */
    private static class ModernScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            this.thumbColor = ModernTheme.SURFACE_ELEVATED;
            this.thumbDarkShadowColor = ModernTheme.SURFACE_ELEVATED;
            this.thumbHighlightColor = ModernTheme.SURFACE_HOVER;
            this.thumbLightShadowColor = ModernTheme.SURFACE_ELEVATED;
            this.trackColor = ModernTheme.SURFACE_DARK;
            this.trackHighlightColor = ModernTheme.SURFACE_DARK;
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
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            return button;
        }
        
        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2, 
                           thumbBounds.width - 4, thumbBounds.height - 4, 6, 6);
            g2.dispose();
        }
        
        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(trackColor);
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }
    }
}
