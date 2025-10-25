package com.todo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;
import java.util.List;

public class ToDoClient extends JFrame implements ClientCallback {
    private static final long serialVersionUID = 1L;
    private final ToDoService todoService;
    private final JTable taskTable;
    private final DefaultTableModel tableModel;
    private final JTextField descriptionField;
    private final JComboBox<String> statusComboBox;
    private final JTextField assignedToField;
    private final JTextField priorityField;
    private final JTextField categoryField;
    private final JButton addButton;
    private final JButton updateButton;
    private final JButton deleteButton;

    public ToDoClient(String host) {
        try {
            Registry registry = LocateRegistry.getRegistry(host);
            todoService = (ToDoService) registry.lookup("ToDoService");
        } catch (Exception e) {
            System.err.println("Client exception: " + e.toString());
            e.printStackTrace();
            return;
        }

        // Set up the frame
        setTitle("Distributed To-Do List");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Register this client for callbacks
        ClientCallback callback = (ClientCallback) UnicastRemoteObject.exportObject(this, 0);
        todoService.registerClient(callback);

        // Create the main panel
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Create the table
        String[] columnNames = { "ID", "Description", "Status", "Assigned To", "Due Date", "Priority", "Category" };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taskTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(taskTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Create the input panel
        JPanel inputPanel = new JPanel(new GridLayout(7, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        inputPanel.add(new JLabel("Description:"));
        descriptionField = new JTextField();
        inputPanel.add(descriptionField);

        inputPanel.add(new JLabel("Status:"));
        statusComboBox = new JComboBox<>(new String[] { "Pending", "In Progress", "Completed" });
        inputPanel.add(statusComboBox);

        inputPanel.add(new JLabel("Assigned To:"));
        assignedToField = new JTextField();
        inputPanel.add(assignedToField);

        inputPanel.add(new JLabel("Priority:"));
        priorityField = new JTextField();
        inputPanel.add(priorityField);

        inputPanel.add(new JLabel("Category:"));
        categoryField = new JTextField();
        inputPanel.add(categoryField);

        // Create buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        addButton = new JButton("Add Task");
        updateButton = new JButton("Update Task");
        deleteButton = new JButton("Delete Task");
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);

        // Add action listeners
        addButton.addActionListener(e -> addTask());
        updateButton.addActionListener(e -> updateTask());
        deleteButton.addActionListener(e -> deleteTask());

        // Disable update and delete buttons initially
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);

        // Add selection listener to the table
        taskTable.getSelectionModel().addListSelectionListener(e -> {
            boolean rowSelected = taskTable.getSelectedRow() != -1;
            updateButton.setEnabled(rowSelected);
            deleteButton.setEnabled(rowSelected);
        });

        mainPanel.add(inputPanel, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Add the main panel to the frame
        add(mainPanel);

        // Load initial tasks
        refreshTaskList();
    }

    private void addTask() {
        try {
            String description = descriptionField.getText().trim();
            if (!description.isEmpty()) {
                Task task = new Task(description);
                task.setStatus((String) statusComboBox.getSelectedItem());
                task.setAssignedTo(assignedToField.getText().trim());
                task.setPriority(priorityField.getText().trim());
                task.setCategory(categoryField.getText().trim());
                todoService.addTask(task);
                clearInputFields();
            }
        } catch (RemoteException e) {
            JOptionPane.showMessageDialog(this, "Error adding task: " + e.getMessage());
        }
    }

    private void updateTask() {
        try {
            int selectedRow = taskTable.getSelectedRow();
            if (selectedRow != -1) {
                String taskId = (String) tableModel.getValueAt(selectedRow, 0);
                String description = descriptionField.getText().trim();
                Task task = new Task(description);
                task.setTaskId(taskId);
                task.setStatus((String) statusComboBox.getSelectedItem());
                task.setAssignedTo(assignedToField.getText().trim());
                task.setPriority(priorityField.getText().trim());
                task.setCategory(categoryField.getText().trim());
                todoService.updateTask(task);
                clearInputFields();
            }
        } catch (RemoteException e) {
            JOptionPane.showMessageDialog(this, "Error updating task: " + e.getMessage());
        }
    }

    private void deleteTask() {
        try {
            int selectedRow = taskTable.getSelectedRow();
            if (selectedRow != -1) {
                String taskId = (String) tableModel.getValueAt(selectedRow, 0);
                todoService.deleteTask(taskId);
                clearInputFields();
            }
        } catch (RemoteException e) {
            JOptionPane.showMessageDialog(this, "Error deleting task: " + e.getMessage());
        }
    }

    private void clearInputFields() {
        descriptionField.setText("");
        statusComboBox.setSelectedIndex(0);
        assignedToField.setText("");
        priorityField.setText("");
        categoryField.setText("");
        taskTable.clearSelection();
    }

    private void refreshTaskList() {
        try {
            List<Task> tasks = todoService.getAllTasks();
            tableModel.setRowCount(0);
            for (Task task : tasks) {
                tableModel.addRow(new Object[] {
                        task.getTaskId(),
                        task.getDescription(),
                        task.getStatus(),
                        task.getAssignedTo(),
                        task.getDueDate(),
                        task.getPriority(),
                        task.getCategory()
                });
            }
        } catch (RemoteException e) {
            JOptionPane.showMessageDialog(this, "Error refreshing task list: " + e.getMessage());
        }
    }

    @Override
    public void updateTaskList(List<Task> updatedList) throws RemoteException {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            for (Task task : updatedList) {
                tableModel.addRow(new Object[] {
                        task.getTaskId(),
                        task.getDescription(),
                        task.getStatus(),
                        task.getAssignedTo(),
                        task.getDueDate(),
                        task.getPriority(),
                        task.getCategory()
                });
            }
        });
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.invokeLater(() -> {
                try {
                    new ToDoClient("localhost").setVisible(true);
                } catch (RemoteException | NotBoundException e) {
                    e.printStackTrace();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}