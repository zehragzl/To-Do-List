package Main;

import GUI.ToDoGUI;

public class Main {
    public static void main(String[] args) {
        // Swing uygulaması GUI thread'inde başlatılır
        javax.swing.SwingUtilities.invokeLater(() -> {
            ToDoGUI gui = new ToDoGUI();
            gui.setVisible(true);
        });
    }
}
