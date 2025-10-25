# Distributed To-Do List Application

A distributed to-do list application built using Java RMI (Remote Method Invocation) that allows multiple clients to manage tasks with real-time updates.

## Features

- Add, update, and delete tasks
- Set due dates for tasks
- Mark tasks as completed
- View all tasks in a table format
- Real-time updates across all clients

## Prerequisites

- Java 11 or higher
- Maven

## Building the Project

1. Clone the repository
2. Navigate to the project directory
3. Build the project using Maven:
   ```bash
   mvn clean package
   ```

## Running the Application

1. Start the server:
   ```bash
   java -cp target/distributed-todo-1.0-SNAPSHOT-jar-with-dependencies.jar com.todo.ToDoServer
   ```

2. Start the client:
   ```bash
   java -cp target/distributed-todo-1.0-SNAPSHOT-jar-with-dependencies.jar com.todo.ToDoClientGUI
   ```

## Usage

1. To add a task:
   - Enter the task title (required)
   - Enter the task description (optional)
   - Enter the due date in the format "yyyy-MM-dd HH:mm" (optional)
   - Click "Add Task"

2. To view tasks:
   - The table shows all tasks with their details
   - Click "Refresh" to update the task list

3. Task Status:
   - Tasks are marked as "Pending" by default
   - Tasks can be marked as "Completed"

## Date Format

When entering due dates, use the following format:
- yyyy-MM-dd HH:mm
- Example: 2024-03-20 14:30

## Troubleshooting

If you encounter any issues:

1. Make sure the server is running before starting the client
2. Check that port 1099 is available for RMI
3. Ensure both server and client are using the same version of Java
4. Check the console output for any error messages 