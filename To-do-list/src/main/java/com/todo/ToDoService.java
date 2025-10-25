package com.todo;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.util.List;

public interface ToDoService extends Remote {
    Task addTask(String title, String description, LocalDateTime dueDate) throws RemoteException;

    boolean updateTask(int taskId, String title, String description, LocalDateTime dueDate)
            throws RemoteException;

    boolean deleteTask(int taskId) throws RemoteException;

    boolean markTaskAsCompleted(int taskId) throws RemoteException;

    List<Task> getAllTasks() throws RemoteException;

    List<Task> getTasksByStatus(boolean completed) throws RemoteException;

    List<Task> getTasksByDueDate(LocalDateTime dueDate) throws RemoteException;

    void registerClient(ClientCallback client) throws RemoteException;

    void unregisterClient(ClientCallback client) throws RemoteException;

    boolean updateTaskStatus(int taskId, boolean completed) throws RemoteException;
}