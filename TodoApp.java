import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;

public class TodoApp extends JFrame {
    private final TodoManager manager;
    private final DefaultListModel<Task> listModel;
    private final JList<Task> todoList;
    
    private PlaceholderTextField inputField, searchField, dateField;
    private JComboBox<String> catBox, prioBox;
    private JCheckBox reminderBox;
    private JLabel statsLabel;
    private Point mouseClickPoint;

    // --- THEME COLORS ---
    private final Color LIGHT_GRAD_TOP = new Color(255, 240, 245);
    private final Color LIGHT_GRAD_BOT = new Color(255, 192, 203);
    private final Color DARK_GRAD_TOP = new Color(45, 45, 45);
    private final Color DARK_GRAD_BOT = new Color(20, 20, 20);

    private boolean isDarkMode = false;

    public TodoApp() {
        manager = new TodoManager();
        listModel = new DefaultListModel<>();
        todoList = new JList<>(listModel);
        
        setUndecorated(true); 
        setBackground(new Color(0,0,0,0)); 
        
        initUI();
        refreshList("");
    }

    private void initUI() {
        setSize(500, 800);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color top = isDarkMode ? DARK_GRAD_TOP : LIGHT_GRAD_TOP;
                Color bot = isDarkMode ? DARK_GRAD_BOT : LIGHT_GRAD_BOT;
                
                GradientPaint gp = new GradientPaint(0, 0, top, 0, getHeight(), bot);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.setColor(new Color(255,255,255,100));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 30, 30);
            }
        };
        mainPanel.setOpaque(false);
        mainPanel.setBorder(new EmptyBorder(10, 20, 20, 20));

        // --- TITLE BAR ---
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setOpaque(false);
        titleBar.setBorder(new EmptyBorder(5, 0, 10, 0));
        
        JLabel title = new JLabel("Todo List");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(isDarkMode ? Color.WHITE : new Color(80, 80, 80));
        
        JPanel titleControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        titleControls.setOpaque(false);

        JButton themeBtn = new JButton("🌗");
        styleFlatBtn(themeBtn, isDarkMode ? Color.WHITE : Color.DARK_GRAY);
        themeBtn.addActionListener(e -> toggleTheme());

        JButton closeBtn = new JButton("×");
        styleFlatBtn(closeBtn, Color.RED);
        closeBtn.addActionListener(e -> System.exit(0));

        titleControls.add(themeBtn);
        titleControls.add(closeBtn);

        titleBar.add(title, BorderLayout.WEST);
        titleBar.add(titleControls, BorderLayout.EAST);
        
        titleBar.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { mouseClickPoint = e.getPoint(); }
        });
        titleBar.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                Point curr = e.getLocationOnScreen();
                setLocation(curr.x - mouseClickPoint.x, curr.y - mouseClickPoint.y);
            }
        });

        // --- CONTROLS ---
        searchField = new PlaceholderTextField("🔍 Search...");
        JButton sortBtn = new JButton("⇅");
        styleFlatBtn(sortBtn, Color.GRAY);
        sortBtn.addActionListener(e -> {
            manager.sortTasks("Priority");
            refreshList(searchField.getText());
        });

        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(sortBtn, BorderLayout.EAST);

        JPanel topContainer = new JPanel(new BorderLayout(0, 5));
        topContainer.setOpaque(false);
        topContainer.add(titleBar, BorderLayout.NORTH);
        topContainer.add(searchPanel, BorderLayout.SOUTH);

        // --- LIST ---
        todoList.setCellRenderer(new TaskCellRenderer());
        todoList.setOpaque(false);
        todoList.setBackground(new Color(0,0,0,0));
        JScrollPane scrollPane = new JScrollPane(todoList);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(5, 0));
        
        todoList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int idx = todoList.locationToIndex(e.getPoint());
                if (idx != -1) {
                    if (e.getClickCount() == 2) {
                        Task t = listModel.getElementAt(idx);
                        String newDesc = JOptionPane.showInputDialog(TodoApp.this, "Edit Task:", t.getDescription());
                        int realIdx = manager.getAllTasks().indexOf(t);
                        if(newDesc != null) manager.editTask(realIdx, newDesc);
                        refreshList(searchField.getText());
                    } else if (e.getClickCount() == 1) {
                        Task t = listModel.getElementAt(idx);
                        int realIdx = manager.getAllTasks().indexOf(t);
                        manager.toggleTask(realIdx);
                        refreshList(searchField.getText());
                    }
                }
            }
        });

        // --- INPUTS ---
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        inputField = new PlaceholderTextField("✍️ New Task...");
        dateField = new PlaceholderTextField("📅 Date");
        dateField.setPreferredSize(new Dimension(80, 30));

        JPanel inputsRow = new JPanel(new BorderLayout(5, 0));
        inputsRow.setOpaque(false);
        inputsRow.add(inputField, BorderLayout.CENTER);
        inputsRow.add(dateField, BorderLayout.EAST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        controls.setOpaque(false);
        
        catBox = new JComboBox<>(new String[]{"Personal", "Work", "Shop"});
        prioBox = new JComboBox<>(new String[]{"High", "Med", "Low"});
        reminderBox = new JCheckBox("🔔");
        reminderBox.setOpaque(false);
        
        JButton clearBtn = new JButton("🧹");
        styleFlatBtn(clearBtn, Color.GRAY);
        clearBtn.addActionListener(e -> {
            manager.clearCompleted();
            refreshList(searchField.getText());
        });

        JButton addBtn = new JButton("ADD");
        styleFlatBtn(addBtn, new Color(255, 105, 180));

        statsLabel = new JLabel("Pending: 0");
        statsLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        statsLabel.setForeground(Color.GRAY);

        controls.add(catBox);
        controls.add(prioBox);
        controls.add(reminderBox);
        controls.add(clearBtn);
        controls.add(addBtn);

        JPanel footerBar = new JPanel(new BorderLayout());
        footerBar.setOpaque(false);
        footerBar.add(controls, BorderLayout.WEST);
        footerBar.add(statsLabel, BorderLayout.EAST);

        bottomPanel.add(inputsRow, BorderLayout.NORTH);
        bottomPanel.add(footerBar, BorderLayout.SOUTH);

        mainPanel.add(topContainer, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);

        addBtn.addActionListener(e -> addTask());
        inputField.addActionListener(e -> addTask());
        
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
            void filter() { refreshList(searchField.getText()); }
        });

        updateStats();
    }

    private void toggleTheme() {
        isDarkMode = !isDarkMode;
        TaskCellRenderer.isDarkMode = isDarkMode;
        repaint();
        todoList.repaint();
    }

    private void styleFlatBtn(JButton btn, Color fg) {
        btn.setForeground(fg);
        btn.setBackground(new Color(0,0,0,0));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void addTask() {
        String text = inputField.getText();
        if(!text.trim().isEmpty()) { // Only check if empty, ignoring logic bug placeholder text
            String date = dateField.getText();
            manager.addTask(text, 
                (String)catBox.getSelectedItem(), 
                (String)prioBox.getSelectedItem(),
                date,
                reminderBox.isSelected());
            
            // Explicitly reset the text field
            inputField.setText(""); 
            inputField.resetPlaceholder(); // Reset placeholder
            
            dateField.setText("");
            dateField.resetPlaceholder();
            
            refreshList(searchField.getText());
        }
    }

    private void refreshList(String query) {
        listModel.clear();
        String q = (query == null || query.isEmpty()) ? "" : query;
        for (Task t : manager.searchTasks(q)) listModel.addElement(t);
        todoList.repaint();
        updateStats();
    }

    private void updateStats() {
        statsLabel.setText("Todo: " + manager.getPendingCount() + " | Done: " + manager.getDoneCount());
    }

    // --- FIXED PLACEHOLDER TEXTFIELD ---
    class PlaceholderTextField extends JTextField implements FocusListener {
        private String placeholder;
        private boolean showingPlaceholder;

        public PlaceholderTextField(String placeholder) {
            super(placeholder);
            this.placeholder = placeholder;
            this.showingPlaceholder = true;
            super.addFocusListener(this);
            setOpaque(true);
            setBackground(new Color(255, 255, 255, 230)); 
            setForeground(Color.GRAY);
            setCaretColor(Color.BLACK);
            setFont(new Font("Segoe UI", Font.ITALIC, 13));
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200,200,200), 1, true),
                new EmptyBorder(5, 5, 5, 5)
            ));
        }

        // Method to forcibly reset placeholder
        public void resetPlaceholder() {
            super.setText(placeholder);
            this.setForeground(Color.GRAY);
            this.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            this.showingPlaceholder = true;
        }

        @Override
        public void focusGained(FocusEvent e) {
            if (showingPlaceholder) {
                super.setText("");
                this.setForeground(Color.BLACK);
                this.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                this.showingPlaceholder = false;
            }
        }

        @Override
        public void focusLost(FocusEvent e) {
            if (super.getText().isEmpty()) {
                resetPlaceholder();
            }
        }

        @Override
        public String getText() {
            return showingPlaceholder ? "" : super.getText();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TodoApp().setVisible(true));
    }
}