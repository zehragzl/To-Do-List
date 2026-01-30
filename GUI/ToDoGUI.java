package GUI;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Collections;
import java.io.*;
import Tasks.TaskManager;
import Tasks.Task;

/**
 * To-Do List Pro - Modern Task Management Application
 * Features: Blue gradient theme, priority bubbles, daily export, live search
 * 
 * @author Zehra Güzel
 * @version 5.0 Final
 */
public class ToDoGUI extends JFrame {
    
    private DefaultListModel<Task> listModel;
    private JList<Task> taskList;
    private JTextField taskInput;
    private JTextField searchField;
    private TaskManager manager;
    private JLabel statusLabel;
    private JProgressBar progressBar;
    private JPanel mainPanel;
    private JLabel dateLabel;
    
    private ButtonGroup priorityGroup;
    private JToggleButton lowBubble, medBubble, highBubble;
    private Task.Priority selectedPriority = Task.Priority.MEDIUM;

    // Midnight Aurora Theme
    private static final Color GRADIENT_START = new Color(15, 23, 42);   // Deep Slate
    private static final Color GRADIENT_END = new Color(88, 28, 135);    // Deep Purple
    private static final Color CARD_BG = new Color(255, 255, 255, 20);   // Glass effect (low opacity)
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);  // Off-white
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);// Slate gray
    
    // Neon Accents
    private static final Color LOW_COLOR = new Color(74, 222, 128);      // Neon Green
    private static final Color MEDIUM_COLOR = new Color(250, 204, 21);   // Neon Amber
    private static final Color HIGH_COLOR = new Color(248, 113, 113);    // Neon Red
    private static final Color SUCCESS_COLOR = new Color(74, 222, 128);
    private static final Color WARNING_COLOR = new Color(250, 204, 21);
    private static final Color DANGER_COLOR = new Color(248, 113, 113);

    public ToDoGUI() {
        manager = new TaskManager();
        setupLookAndFeel();
        initializeComponents();
        refreshTaskList();
    }
    
    private void setupLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}
    }
    
    private void initializeComponents() {
        setTitle("✨ To-Do List Pro");
        setSize(560, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        mainPanel = new JPanel(new BorderLayout(15, 15)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gradient = new GradientPaint(
                    0, 0, GRADIENT_START,
                    getWidth(), getHeight(), GRADIENT_END
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        setContentPane(mainPanel);
        
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createCenterCard(), BorderLayout.CENTER);
        mainPanel.add(createBottomPanel(), BorderLayout.SOUTH);
    }
    
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        
        // Top: Date & Export
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        String currentDate = new SimpleDateFormat("EEEE, d MMMM yyyy").format(new Date());
        dateLabel = new JLabel(currentDate.toUpperCase());
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        dateLabel.setForeground(new Color(255, 255, 255, 200));
        
        JButton exportBtn = createExportButton();
        
        topRow.add(dateLabel, BorderLayout.WEST);
        topRow.add(exportBtn, BorderLayout.EAST);
        
        // Title - wrapped to match width
        JPanel titleContainer = new JPanel(new BorderLayout());
        titleContainer.setOpaque(false);
        titleContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        titleContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel titleLabel = new JLabel("My Day");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 40));
        titleLabel.setForeground(Color.WHITE);
        titleContainer.add(titleLabel, BorderLayout.WEST);
        
        // Input Card
        JPanel inputCard = createRoundedPanel(CARD_BG, 18);
        inputCard.setLayout(new BorderLayout(0, 10));
        inputCard.setBorder(new EmptyBorder(16, 20, 16, 20));
        inputCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));
        inputCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        taskInput = new JTextField("What's on your mind?");
        taskInput.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        taskInput.setBorder(null);
        taskInput.setOpaque(false);
        taskInput.setForeground(TEXT_SECONDARY);
        taskInput.setCaretColor(Color.WHITE);
        
        taskInput.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (taskInput.getText().equals("What's on your mind?")) {
                    taskInput.setText("");
                    taskInput.setForeground(TEXT_PRIMARY);
                }
            }
            public void focusLost(FocusEvent e) {
                if (taskInput.getText().isEmpty()) {
                    taskInput.setText("What's on your mind?");
                    taskInput.setForeground(TEXT_SECONDARY);
                }
            }
        });

        // Bottom: Bubbles & Add
        JPanel bottomRow = new JPanel(new BorderLayout(10, 0));
        bottomRow.setOpaque(false);
        
        JPanel bubblePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bubblePanel.setOpaque(false);
        
        priorityGroup = new ButtonGroup();
        lowBubble = createPriorityBubble("🟢 Low", LOW_COLOR, Task.Priority.LOW);
        medBubble = createPriorityBubble("🟡 Normal", MEDIUM_COLOR, Task.Priority.MEDIUM);
        highBubble = createPriorityBubble("🔴 Urgent", HIGH_COLOR, Task.Priority.HIGH);
        
        medBubble.setSelected(true);
        updateBubbleStyles();
        
        bubblePanel.add(lowBubble);
        bubblePanel.add(medBubble);
        bubblePanel.add(highBubble);
        
        JButton addButton = createAddButton();
        
        bottomRow.add(bubblePanel, BorderLayout.CENTER);
        bottomRow.add(addButton, BorderLayout.EAST);
        
        inputCard.add(taskInput, BorderLayout.NORTH);
        inputCard.add(bottomRow, BorderLayout.SOUTH);
        
        // Search
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setOpaque(false);
        searchPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        searchPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        searchField = new JTextField("🔍 Search tasks...");
        searchField.setOpaque(false);
        searchField.setBorder(null);
        searchField.setForeground(new Color(255, 255, 255, 180));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setCaretColor(Color.WHITE);
        
        searchPanel.add(searchField, BorderLayout.CENTER);
        
        searchField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("🔍 Search tasks...")) {
                    searchField.setText("");
                }
            }
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("🔍 Search tasks...");
                }
            }
        });
        
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { filterTasks(); }
        });
        
        ActionListener addAction = e -> addTask();
        addButton.addActionListener(addAction);
        taskInput.addActionListener(addAction);
        
        panel.add(topRow);
        panel.add(Box.createVerticalStrut(8));
        panel.add(titleContainer);
        panel.add(Box.createVerticalStrut(20));
        panel.add(inputCard);
        panel.add(Box.createVerticalStrut(15));
        panel.add(searchPanel);
        
        return panel;
    }
    
    private JToggleButton createPriorityBubble(String text, Color color, Task.Priority priority) {
        JToggleButton btn = new JToggleButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(95, 32));
        
        btn.addActionListener(e -> {
            selectedPriority = priority;
            updateBubbleStyles();
        });
        
        priorityGroup.add(btn);
        return btn;
    }
    
    private void updateBubbleStyles() {
        setBubbleStyle(lowBubble, LOW_COLOR, selectedPriority == Task.Priority.LOW);
        setBubbleStyle(medBubble, MEDIUM_COLOR, selectedPriority == Task.Priority.MEDIUM);
        setBubbleStyle(highBubble, HIGH_COLOR, selectedPriority == Task.Priority.HIGH);
    }
    
    private void setBubbleStyle(JToggleButton btn, Color color, boolean selected) {
        if (selected) {
            btn.setForeground(Color.WHITE);
            btn.setBackground(color);
            btn.setOpaque(true);
            btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(color, 2, true),
                new EmptyBorder(6, 12, 6, 12)
            ));
        } else {
            btn.setForeground(TEXT_SECONDARY);
            btn.setBackground(new Color(0,0,0,0));
            btn.setOpaque(false);
            btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(255, 255, 255, 50), 1, true),
                new EmptyBorder(6, 12, 6, 12)
            ));
        }
    }
    
    private JButton createAddButton() {
        JButton btn = new JButton("＋");
        btn.setPreferredSize(new Dimension(42, 42));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 22));
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { 
                btn.setFont(new Font("Segoe UI", Font.BOLD, 24));
            }
            public void mouseExited(MouseEvent e) { 
                btn.setFont(new Font("Segoe UI", Font.BOLD, 22));
            }
        });
        
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Neon gradient for add button
                GradientPaint btnGradient = new GradientPaint(
                    0, 0, new Color(139, 92, 246), 
                    c.getWidth(), c.getHeight(), new Color(236, 72, 153)
                );
                g2.setPaint(btnGradient);
                g2.fill(new Ellipse2D.Double(0, 0, c.getWidth(), c.getHeight()));
                super.paint(g, c);
                g2.dispose();
            }
        });
        return btn;
    }
    
    private JButton createExportButton() {
        JButton btn = new JButton("📥 Export");
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorder(new CompoundBorder(
            new LineBorder(new Color(255, 255, 255, 100), 1, true),
            new EmptyBorder(6, 12, 6, 12)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBorder(new CompoundBorder(
                    new LineBorder(Color.WHITE, 1, true),
                    new EmptyBorder(6, 12, 6, 12)
                ));
            }
            public void mouseExited(MouseEvent e) {
                btn.setBorder(new CompoundBorder(
                    new LineBorder(new Color(255, 255, 255, 100), 1, true),
                    new EmptyBorder(6, 12, 6, 12)
                ));
            }
        });
        
        btn.addActionListener(e -> exportDailyTasks());
        return btn;
    }
    
    private JPanel createCenterCard() {
        JPanel card = createRoundedPanel(CARD_BG, 20);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Progress
        JPanel progressBox = new JPanel(new BorderLayout(8, 8));
        progressBox.setOpaque(false);
        
        statusLabel = new JLabel("0% Complete");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusLabel.setForeground(TEXT_SECONDARY);
        
        progressBar = new JProgressBar(0, 100);
        progressBar.setPreferredSize(new Dimension(100, 8));
        progressBar.setForeground(new Color(139, 92, 246));
        progressBar.setBackground(new Color(255, 255, 255, 30));
        progressBar.setBorderPainted(false);
        
        progressBox.add(statusLabel, BorderLayout.NORTH);
        progressBox.add(progressBar, BorderLayout.CENTER);
        
        // List
        listModel = new DefaultListModel<>();
        taskList = new JList<>(listModel);
        taskList.setCellRenderer(new ModernTaskRenderer());
        taskList.setBackground(new Color(0,0,0,0));
        taskList.setOpaque(false);
        taskList.setFixedCellHeight(62);
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        taskList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) toggleSelectedTask();
            }
        });
        
        JScrollPane scroll = new JScrollPane(taskList);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUI(new CustomScrollBarUI());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        
        card.add(progressBox, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        panel.setOpaque(false);
        
        JButton btnDone = createActionButton("✓", SUCCESS_COLOR, "Toggle Complete");
        JButton btnEdit = createActionButton("✎", WARNING_COLOR, "Edit Task");
        JButton btnDel = createActionButton("✕", DANGER_COLOR, "Delete Task");
        
        btnDone.addActionListener(e -> toggleSelectedTask());
        btnEdit.addActionListener(e -> editSelectedTask());
        btnDel.addActionListener(e -> deleteSelectedTask());
        
        panel.add(btnDone);
        panel.add(btnEdit);
        panel.add(btnDel);
        
        return panel;
    }
    
    private JButton createActionButton(String icon, Color color, String tip) {
        JButton btn = new JButton(icon);
        btn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 20));
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorder(new LineBorder(new Color(255, 255, 255, 80), 2, true));
        btn.setPreferredSize(new Dimension(52, 52));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setToolTipText(tip);
        
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setForeground(color);
                btn.setBorder(new LineBorder(color, 2, true));
            }
            public void mouseExited(MouseEvent e) {
                btn.setForeground(Color.WHITE);
                btn.setBorder(new LineBorder(new Color(255, 255, 255, 80), 2, true));
            }
        });
        return btn;
    }
    
    private JPanel createRoundedPanel(Color bg, int radius) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        return panel;
    }
    
    // Logic
    
    private void addTask() {
        String desc = taskInput.getText().trim();
        if (!desc.isEmpty() && !desc.equals("What's on your mind?")) {
            manager.addTask(desc, selectedPriority);
            refreshTaskList();
            taskInput.setText("");
            taskInput.requestFocus();
        }
    }
    
    private void exportDailyTasks() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String dateStr = sdf.format(new Date());
        String fileName = dateStr + "_Tasks.txt";
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("═══════════════════════════════════\n");
            writer.write("  MY DAY - " + new SimpleDateFormat("EEEE, MMMM d, yyyy").format(new Date()) + "\n");
            writer.write("═══════════════════════════════════\n\n");
            
            if (manager.getTasks().isEmpty()) {
                writer.write("No tasks for today.\n");
            } else {
                for (Task t : manager.getTasks()) {
                    String checkbox = t.isCompleted() ? "[✓]" : "[ ]";
                    String priority = String.format("%-8s", "[" + t.getPriority().getLabel().toUpperCase() + "]");
                    writer.write(String.format("%s %s %s\n", checkbox, priority, t.getDescription()));
                }
            }
            
            writer.write("\n═══════════════════════════════════\n");
            writer.write(String.format("Total: %d tasks | Completed: %d\n", 
                manager.getTaskCount(), manager.getCompletedCount()));
            
            JOptionPane.showMessageDialog(this, 
                "✅ Tasks exported successfully!\n\nFile: " + fileName, 
                "Export Complete", 
                JOptionPane.INFORMATION_MESSAGE);
                
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, 
                "❌ Error exporting tasks: " + e.getMessage(), 
                "Export Failed", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void toggleSelectedTask() {
        Task t = taskList.getSelectedValue();
        if (t != null) {
            t.toggleComplete();
            manager.saveTasks();
            refreshTaskList();
        }
    }
    
    private void editSelectedTask() {
        Task t = taskList.getSelectedValue();
        if (t != null) {
            String newDesc = JOptionPane.showInputDialog(this, "Edit task:", t.getDescription());
            if (newDesc != null && !newDesc.trim().isEmpty()) {
                manager.removeTask(t.getDescription());
                manager.addTask(newDesc.trim(), t.getPriority());
                refreshTaskList();
            }
        }
    }
    
    private void deleteSelectedTask() {
        Task t = taskList.getSelectedValue();
        if (t != null) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Delete \"" + t.getDescription() + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                manager.removeTask(t.getDescription());
                refreshTaskList();
            }
        }
    }
    
    private void filterTasks() {
        String q = searchField.getText().toLowerCase();
        if (q.equals("🔍 search tasks...") || q.isEmpty()) {
            refreshTaskList();
            return;
        }
        listModel.clear();
        for (Task t : manager.getTasks()) {
            if (t.getDescription().toLowerCase().contains(q)) {
                listModel.addElement(t);
            }
        }
    }
    
    private void refreshTaskList() {
        listModel.clear();
        Collections.sort(manager.getTasks());
        for (Task t : manager.getTasks()) listModel.addElement(t);
        updateProgress();
        updateBubbleStyles();
    }
    
    private void updateProgress() {
        int total = manager.getTaskCount();
        int completed = manager.getCompletedCount();
        int p = total == 0 ? 0 : (completed * 100 / total);
        progressBar.setValue(p);
        statusLabel.setText(p + "% Complete • " + completed + "/" + total + " tasks");
    }
    
    // Renderers
    
    private class ModernTaskRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, 
                int index, boolean isSelected, boolean cellHasFocus) {
            
            JPanel wrapper = new JPanel(new BorderLayout(0, 0));
            wrapper.setOpaque(false);
            wrapper.setBorder(new EmptyBorder(4, 0, 4, 0));
            
            if (value instanceof Task) {
                Task t = (Task) value;
                
                JPanel card = new JPanel() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        Graphics2D g2 = (Graphics2D) g;
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        
                        if (isSelected) {
                            g2.setColor(new Color(255, 255, 255, 40));
                        } else {
                            g2.setColor(new Color(255, 255, 255, 10));
                        }
                        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                        
                        // Thin border for definition
                        g2.setColor(new Color(255, 255, 255, 30));
                        g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                    }
                };
                card.setLayout(new BorderLayout(12, 0));
                card.setOpaque(false);
                card.setBorder(new EmptyBorder(12, 15, 12, 15));
                
                // Priority Bar
                JPanel priorityBar = new JPanel();
                priorityBar.setPreferredSize(new Dimension(4, 0));
                
                Color pColor;
                if (t.getPriority() == Task.Priority.HIGH) {
                    pColor = HIGH_COLOR;
                } else if (t.getPriority() == Task.Priority.MEDIUM) {
                    pColor = MEDIUM_COLOR;
                } else {
                    pColor = LOW_COLOR;
                }
                priorityBar.setBackground(pColor);
                
                JLabel lblText = new JLabel(t.getDescription());
                lblText.setFont(new Font("Segoe UI", t.isCompleted() ? Font.ITALIC : Font.PLAIN, 15));
                lblText.setForeground(t.isCompleted() ? TEXT_SECONDARY : TEXT_PRIMARY);
                if (t.isCompleted()) {
                    lblText.setText("<html><strike>" + t.getDescription() + "</strike></html>");
                }
                
                JCheckBox cb = new JCheckBox("", t.isCompleted());
                cb.setOpaque(false);
                cb.setFocusPainted(false);
                
                card.add(priorityBar, BorderLayout.WEST);
                card.add(lblText, BorderLayout.CENTER);
                card.add(cb, BorderLayout.EAST);
                
                wrapper.add(card, BorderLayout.CENTER);
            }
            return wrapper;
        }
    }
    
    private class CustomScrollBarUI extends BasicScrollBarUI {
        @Override 
        protected void configureScrollBarColors() { 
            this.thumbColor = new Color(255, 255, 255, 50); 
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
            return btn;
        }
        
        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fill(new RoundRectangle2D.Float(r.x+2, r.y, r.width-4, r.height, 8, 8));
            g2.dispose();
        }
        
        @Override 
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {}
    }
}
