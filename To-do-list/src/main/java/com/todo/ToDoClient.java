package com.todo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class ToDoClient extends JFrame implements ClientCallback {
    private static final long serialVersionUID = 1L;
    private final ToDoService todoService;
    private final JTable taskTable;
    private final DefaultTableModel tableModel;
    private final JTextField titleField;
    private final JTextArea descriptionArea;
    private final JSpinner dateSpinner;
    private final JCheckBox completedCheckBox;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final JButton addButton;
    private final JButton updateButton;
    private final JButton deleteButton;

    // Custom colors
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185); // Blue
    private static final Color SECONDARY_COLOR = new Color(52, 152, 219); // Light Blue
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113); // Green
    private static final Color DANGER_COLOR = new Color(231, 76, 60); // Red
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241); // Light Gray
    private static final Color PANEL_COLOR = Color.WHITE;
    private static final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);

    public ToDoClient(String host) {
        try {
            Registry registry = LocateRegistry.getRegistry(host);
            todoService = (ToDoService) registry.lookup("ToDoService");
        } catch (Exception e) {
            System.err.println("Client exception: " + e.toString());
            e.printStackTrace();
            throw new RuntimeException(e);
        }

        setTitle("Distributed To-Do List");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);

        // Register this client for callbacks
        try {
            ClientCallback callback = (ClientCallback) UnicastRemoteObject.exportObject(this, 0);
            todoService.registerClient(callback);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error registering for updates: " + e.getMessage());
        }

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table
        String[] columnNames = { "ID", "Title", "Description", "Due Date", "Status" };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taskTable = new JTable(tableModel);
        taskTable.setFont(MAIN_FONT);
        taskTable.setRowHeight(30);
        taskTable.setGridColor(new Color(189, 195, 199));
        taskTable.setSelectionBackground(SECONDARY_COLOR);
        taskTable.setSelectionForeground(Color.WHITE);

        // Style table header
        JTableHeader header = taskTable.getTableHeader();
        header.setFont(HEADER_FONT);
        header.setBackground(Color.WHITE);
        header.setForeground(PRIMARY_COLOR);
        header.setPreferredSize(new Dimension(header.getWidth(), 40));

        JScrollPane scrollPane = new JScrollPane(taskTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Input panel
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(PANEL_COLOR);
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title field
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel titleLabel = new JLabel("Title:");
        titleLabel.setFont(MAIN_FONT);
        inputPanel.add(titleLabel, gbc);

        gbc.gridx = 1;
        titleField = new JTextField(20);
        titleField.setFont(MAIN_FONT);
        inputPanel.add(titleField, gbc);

        // Description field
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(MAIN_FONT);
        inputPanel.add(descLabel, gbc);

        gbc.gridx = 1;
        descriptionArea = new JTextArea(3, 20);
        descriptionArea.setFont(MAIN_FONT);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        inputPanel.add(descScroll, gbc);

        // Due Date field
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel dateLabel = new JLabel("Due Date:");
        dateLabel.setFont(MAIN_FONT);
        inputPanel.add(dateLabel, gbc);

        gbc.gridx = 1;
        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateSpinner = new JSpinner(dateModel);
        dateSpinner.setFont(MAIN_FONT);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd HH:mm");
        dateSpinner.setEditor(dateEditor);

        JButton calendarButton = new JButton("📅");
        calendarButton.setFont(MAIN_FONT);
        calendarButton.setBackground(SECONDARY_COLOR);
        calendarButton.setForeground(Color.WHITE);
        calendarButton.setFocusPainted(false);
        calendarButton.setBorderPainted(false);
        calendarButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add calendar button
        calendarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JSpinner spinner = dateSpinner;
                Date date = (Date) spinner.getValue();
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(date);

                // Create date selection panel
                JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));

                // Year spinner
                SpinnerNumberModel yearModel = new SpinnerNumberModel(calendar.get(Calendar.YEAR), 2000, 2100, 1);
                JSpinner yearSpinner = new JSpinner(yearModel);
                panel.add(new JLabel("Year:"));
                panel.add(yearSpinner);

                // Month spinner
                SpinnerNumberModel monthModel = new SpinnerNumberModel(calendar.get(Calendar.MONTH) + 1, 1, 12, 1);
                JSpinner monthSpinner = new JSpinner(monthModel);
                panel.add(new JLabel("Month:"));
                panel.add(monthSpinner);

                // Day spinner
                SpinnerNumberModel dayModel = new SpinnerNumberModel(calendar.get(Calendar.DAY_OF_MONTH), 1, 31, 1);
                JSpinner daySpinner = new JSpinner(dayModel);
                panel.add(new JLabel("Day:"));
                panel.add(daySpinner);

                // Time selection
                JPanel timePanel = new JPanel(new GridLayout(2, 2, 5, 5));
                SpinnerNumberModel hourModel = new SpinnerNumberModel(calendar.get(Calendar.HOUR_OF_DAY), 0, 23, 1);
                JSpinner hourSpinner = new JSpinner(hourModel);
                SpinnerNumberModel minuteModel = new SpinnerNumberModel(calendar.get(Calendar.MINUTE), 0, 59, 1);
                JSpinner minuteSpinner = new JSpinner(minuteModel);

                timePanel.add(new JLabel("Hour:"));
                timePanel.add(hourSpinner);
                timePanel.add(new JLabel("Minute:"));
                timePanel.add(minuteSpinner);

                // Show dialog
                int result = JOptionPane.showConfirmDialog(
                        ToDoClient.this,
                        new Object[] { panel, timePanel },
                        "Select Date and Time",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE);

                if (result == JOptionPane.OK_OPTION) {
                    calendar.set(Calendar.YEAR, (Integer) yearSpinner.getValue());
                    calendar.set(Calendar.MONTH, (Integer) monthSpinner.getValue() - 1);
                    calendar.set(Calendar.DAY_OF_MONTH, (Integer) daySpinner.getValue());
                    calendar.set(Calendar.HOUR_OF_DAY, (Integer) hourSpinner.getValue());
                    calendar.set(Calendar.MINUTE, (Integer) minuteSpinner.getValue());
                    spinner.setValue(calendar.getTime());
                }
            }
        });

        JPanel datePanel = new JPanel(new BorderLayout(5, 0));
        datePanel.setBackground(PANEL_COLOR);
        datePanel.add(dateSpinner, BorderLayout.CENTER);
        datePanel.add(calendarButton, BorderLayout.EAST);
        inputPanel.add(datePanel, gbc);

        // Status checkbox
        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setFont(MAIN_FONT);
        inputPanel.add(statusLabel, gbc);

        gbc.gridx = 1;
        completedCheckBox = new JCheckBox("Completed");
        completedCheckBox.setFont(MAIN_FONT);
        inputPanel.add(completedCheckBox, gbc);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(PANEL_COLOR);

        addButton = createStyledButton("Add Task", SUCCESS_COLOR);
        updateButton = createStyledButton("Update Task", SECONDARY_COLOR);
        deleteButton = createStyledButton("Delete Task", DANGER_COLOR);

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);

        addButton.addActionListener(e -> addTask());
        updateButton.addActionListener(e -> updateTask());
        deleteButton.addActionListener(e -> deleteTask());
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);

        taskTable.getSelectionModel().addListSelectionListener(e -> {
            boolean rowSelected = taskTable.getSelectedRow() != -1;
            updateButton.setEnabled(rowSelected);
            deleteButton.setEnabled(rowSelected);
            if (rowSelected) {
                int row = taskTable.getSelectedRow();
                titleField.setText((String) tableModel.getValueAt(row, 1));
                descriptionArea.setText((String) tableModel.getValueAt(row, 2));
                String dateStr = (String) tableModel.getValueAt(row, 3);
                if (!dateStr.isEmpty()) {
                    try {
                        LocalDateTime dateTime = LocalDateTime.parse(dateStr, dateFormatter);
                        Date date = Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant());
                        dateSpinner.setValue(date);
                    } catch (Exception ex) {
                        dateSpinner.setValue(new Date());
                    }
                } else {
                    dateSpinner.setValue(new Date());
                }
                String status = (String) tableModel.getValueAt(row, 4);
                completedCheckBox.setSelected("Completed".equals(status));
            }
        });

        mainPanel.add(inputPanel, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);
        refreshTaskList();
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 40));

        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private void addTask() {
        try {
            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();
            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a title");
                return;
            }
            Date selectedDate = (Date) dateSpinner.getValue();
            LocalDateTime dueDate = selectedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
            boolean completed = completedCheckBox.isSelected();

            Task task = todoService.addTask(title, description, dueDate);
            if (task != null) {
                todoService.updateTaskStatus(task.getId(), completed);
                refreshTaskList();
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
                int taskId = (int) tableModel.getValueAt(selectedRow, 0);
                String title = titleField.getText().trim();
                String description = descriptionArea.getText().trim();
                Date selectedDate = (Date) dateSpinner.getValue();
                LocalDateTime dueDate = selectedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
                boolean completed = completedCheckBox.isSelected();

                if (title.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter a title");
                    return;
                }

                // First update the task details
                boolean updated = todoService.updateTask(taskId, title, description, dueDate);
                if (updated) {
                    // Then update the status
                    todoService.updateTaskStatus(taskId, completed);
                    refreshTaskList();
                    clearInputFields();
                    updateButton.setEnabled(false);
                    deleteButton.setEnabled(false);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update task");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a task to update");
            }
        } catch (RemoteException e) {
            JOptionPane.showMessageDialog(this, "Error updating task: " + e.getMessage());
        }
    }

    private void deleteTask() {
        try {
            int selectedRow = taskTable.getSelectedRow();
            if (selectedRow != -1) {
                int taskId = (int) tableModel.getValueAt(selectedRow, 0);
                boolean deleted = todoService.deleteTask(taskId);
                if (deleted) {
                    refreshTaskList();
                    clearInputFields();
                }
            }
        } catch (RemoteException e) {
            JOptionPane.showMessageDialog(this, "Error deleting task: " + e.getMessage());
        }
    }

    private void clearInputFields() {
        titleField.setText("");
        descriptionArea.setText("");
        dateSpinner.setValue(new Date());
        completedCheckBox.setSelected(false);
        taskTable.clearSelection();
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private void refreshTaskList() {
        try {
            List<Task> tasks = todoService.getAllTasks();
            tableModel.setRowCount(0);
            for (Task task : tasks) {
                tableModel.addRow(new Object[] {
                        task.getId(),
                        task.getTitle(),
                        task.getDescription(),
                        task.getDueDate() != null ? task.getDueDate().format(dateFormatter) : "",
                        task.isCompleted() ? "Completed" : "Pending"
                });
            }
        } catch (RemoteException e) {
            JOptionPane.showMessageDialog(this, "Error refreshing task list: " + e.getMessage());
        }
    }

    @Override
    public void updateTaskList(final List<Task> updatedList) throws RemoteException {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                tableModel.setRowCount(0);
                for (Task task : updatedList) {
                    tableModel.addRow(new Object[] {
                            task.getId(),
                            task.getTitle(),
                            task.getDescription(),
                            task.getDueDate() != null ? task.getDueDate().format(dateFormatter) : "",
                            task.isCompleted() ? "Completed" : "Pending"
                    });
                }
            }
        });
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    new ToDoClient("localhost").setVisible(true);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}