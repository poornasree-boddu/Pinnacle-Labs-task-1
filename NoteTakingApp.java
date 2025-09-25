import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class NoteTakingApp extends JFrame {
    private JTextArea noteArea;
    private JList<String> noteList;
    private DefaultListModel<String> listModel;
    private Map<String, String> notes;
    private static final String FILE_NAME = "notes.txt";

    public NoteTakingApp() {
        setTitle("Note-Taking Application");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        notes = new HashMap<>();
        listModel = new DefaultListModel<>();
        noteList = new JList<>(listModel);
        noteArea = new JTextArea();

        // Load notes from file
        loadNotes();

        // Left panel for notes list
        JScrollPane listScroll = new JScrollPane(noteList);
        listScroll.setPreferredSize(new Dimension(200, 400));

        // Right panel for note content
        JScrollPane noteScroll = new JScrollPane(noteArea);

        // Buttons
        JButton newBtn = new JButton("New Note");
        JButton saveBtn = new JButton("Save Note");
        JButton deleteBtn = new JButton("Delete Note");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(newBtn);
        buttonPanel.add(saveBtn);
        buttonPanel.add(deleteBtn);

        // Layout
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listScroll, noteScroll);
        splitPane.setDividerLocation(200);

        add(splitPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Button actions
        newBtn.addActionListener(e -> {
            String title = JOptionPane.showInputDialog(this, "Enter note title:");
            if (title != null && !title.trim().isEmpty() && !notes.containsKey(title)) {
                listModel.addElement(title);
                notes.put(title, "");
                noteList.setSelectedValue(title, true);
                noteArea.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid or duplicate title!");
            }
        });

        saveBtn.addActionListener(e -> {
            String selected = noteList.getSelectedValue();
            if (selected != null) {
                notes.put(selected, noteArea.getText());
                saveNotes();
                JOptionPane.showMessageDialog(this, "Note saved!");
            }
        });

        deleteBtn.addActionListener(e -> {
            String selected = noteList.getSelectedValue();
            if (selected != null) {
                notes.remove(selected);
                listModel.removeElement(selected);
                noteArea.setText("");
                saveNotes();
            }
        });

        noteList.addListSelectionListener(e -> {
            String selected = noteList.getSelectedValue();
            if (selected != null) {
                noteArea.setText(notes.get(selected));
            }
        });
    }

    // Save notes to file
    private void saveNotes() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (String title : notes.keySet()) {
                writer.write("###" + title);
                writer.newLine();
                writer.write(notes.get(title));
                writer.newLine();
                writer.write("$$$END$$$");
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Load notes from file
    private void loadNotes() {
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            String title = null;
            StringBuilder content = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("###")) {
                    if (title != null) {
                        notes.put(title, content.toString().trim());
                        listModel.addElement(title);
                    }
                    title = line.substring(3);
                    content = new StringBuilder();
                } else if (line.equals("$$$END$$$")) {
                    if (title != null) {
                        notes.put(title, content.toString().trim());
                        listModel.addElement(title);
                        title = null;
                        content = new StringBuilder();
                    }
                } else {
                    content.append(line).append("\n");
                }
            }
        } catch (IOException e) {
            // No notes file yet
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new NoteTakingApp().setVisible(true);
        });
    }
}
