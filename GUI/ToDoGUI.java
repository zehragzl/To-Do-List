package GUI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Collections;
import Tasks.TaskManager;
import Tasks.Task;

public class ToDoGUI extends JFrame {
    private DefaultListModel<String> listModel;
    private JList<String> taskList;
    private JTextField taskInput;
    private TaskManager manager;

    public ToDoGUI() {
        manager = new TaskManager();

        setTitle("To-Do List");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        listModel = new DefaultListModel<>();
        taskList = new JList<>(listModel);

        taskInput = new JTextField();
        JButton addButton = new JButton("Ekle");
        JButton removeButton = new JButton("Sil");
        JButton completeButton = new JButton("Tamamla");

        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.add(taskInput, BorderLayout.CENTER);
        inputPanel.add(addButton, BorderLayout.EAST);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttonPanel.add(completeButton);
        buttonPanel.add(removeButton);

        add(new JScrollPane(taskList), BorderLayout.CENTER);
        add(inputPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);

        // Görev ekleme
        addButton.addActionListener(e -> {
            String desc = taskInput.getText().trim();
            if (!desc.isEmpty()) {
                manager.addTask(desc, 1); // Öncelik 1 örnek
                refreshTaskList();
                taskInput.setText("");
            }
        });

        // Görev silme
        removeButton.addActionListener(e -> {
            int selectedIndex = taskList.getSelectedIndex();
            if (selectedIndex != -1) {
                Task selectedTask = manager.getTasks().get(selectedIndex);
                manager.removeTask(selectedTask.getDescription());
                refreshTaskList();
            } else {
                JOptionPane.showMessageDialog(this, "Lütfen silmek için görev seçin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            }
        });

        // Görev tamamlama
        completeButton.addActionListener(e -> {
            int selectedIndex = taskList.getSelectedIndex();
            if (selectedIndex != -1) {
                Task selectedTask = manager.getTasks().get(selectedIndex);
                manager.completeTask(selectedTask.getDescription());
                refreshTaskList();
            } else {
                JOptionPane.showMessageDialog(this, "Lütfen tamamlamak için görev seçin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    private void refreshTaskList() {
        listModel.clear();
        Collections.sort(manager.getTasks());
        for (Task task : manager.getTasks()) {
            listModel.addElement(task.toString());
        }
    }
}
