import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class TaskCellRenderer extends JPanel implements ListCellRenderer<Task> {
    private JLabel titleLbl, metaLbl, dateLbl;
    private JCheckBox statusBox;
    private boolean isSelected;
    
    public static boolean isDarkMode = false;

    // --- COLORS ---
    private static final Color PINK_BG = new Color(255, 255, 255, 200);
    private static final Color PINK_SELECTED = new Color(255, 240, 245, 255);
    private static final Color PINK_TEXT = new Color(50, 50, 50); // Darker text for visibility
    private static final Color PINK_ACCENT = new Color(255, 105, 180);

    private static final Color DARK_BG = new Color(40, 40, 40, 220);
    private static final Color DARK_SELECTED = new Color(60, 60, 60, 255);
    private static final Color DARK_TEXT = new Color(240, 240, 240);
    private static final Color DARK_ACCENT = new Color(255, 20, 147);

    public TaskCellRenderer() {
        setLayout(new BorderLayout(15, 0));
        setOpaque(false);
        setBorder(new EmptyBorder(8, 10, 8, 10)); 

        statusBox = new JCheckBox();
        statusBox.setOpaque(false);
        statusBox.setIcon(new CustomIcon(false));
        statusBox.setSelectedIcon(new CustomIcon(true));

        JPanel centerPanel = new JPanel(new GridLayout(2, 1));
        centerPanel.setOpaque(false);
        
        titleLbl = new JLabel();
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        
        JPanel metaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        metaPanel.setOpaque(false);
        metaLbl = new JLabel();
        metaLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        
        dateLbl = new JLabel();
        dateLbl.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        dateLbl.setBorder(new EmptyBorder(0, 10, 0, 0));

        metaPanel.add(metaLbl);
        metaPanel.add(dateLbl);

        centerPanel.add(titleLbl);
        centerPanel.add(metaPanel);

        add(statusBox, BorderLayout.WEST);
        add(centerPanel, BorderLayout.CENTER);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Task> list, Task task, int index, boolean isSel, boolean hasFocus) {
        this.isSelected = isSel;
        
        titleLbl.setText(task.getDescription());
        metaLbl.setText(task.getCategory().toUpperCase() + " • " + task.getPriority().toUpperCase());
        
        String dateText = task.getDueDate().isEmpty() ? "" : "📅 " + task.getDueDate();
        String reminderIcon = task.hasReminder() ? " 🔔" : "";
        dateLbl.setText(dateText + reminderIcon);

        statusBox.setSelected(task.isComplete());

        Color textColor = isDarkMode ? DARK_TEXT : PINK_TEXT;
        Color accentColor = isDarkMode ? DARK_ACCENT : PINK_ACCENT;

        if (task.isComplete()) {
            titleLbl.setForeground(Color.GRAY);
            titleLbl.setText("<html><strike>" + task.getDescription() + "</strike></html>");
            metaLbl.setForeground(Color.GRAY);
            dateLbl.setForeground(Color.GRAY);
        } else {
            titleLbl.setForeground(textColor);
            metaLbl.setForeground(accentColor);
            dateLbl.setForeground(textColor);
        }

        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (isDarkMode) {
            g2.setColor(isSelected ? DARK_SELECTED : DARK_BG);
        } else {
            g2.setColor(isSelected ? PINK_SELECTED : PINK_BG);
        }
        
        g2.fill(new RoundRectangle2D.Float(5, 2, getWidth()-10, getHeight()-4, 15, 15));
        super.paintComponent(g);
    }

    class CustomIcon implements Icon {
        boolean selected;
        public CustomIcon(boolean selected) { this.selected = selected; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color border = isDarkMode ? Color.LIGHT_GRAY : Color.GRAY;
            Color fill = isDarkMode ? DARK_ACCENT : PINK_ACCENT;
            
            if (selected) {
                g2.setColor(fill);
                g2.fillOval(x, y, 16, 16);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                g2.drawString("✓", x+4, y+13);
            } else {
                g2.setColor(border);
                g2.drawOval(x, y, 16, 16);
            }
        }
        public int getIconWidth() { return 18; }
        public int getIconHeight() { return 18; }
    }
}