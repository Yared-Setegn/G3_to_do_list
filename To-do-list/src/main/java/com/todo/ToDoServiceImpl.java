package com.todo;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class ToDoServiceImpl extends UnicastRemoteObject implements ToDoService {
    private static final long serialVersionUID = 1L;
    private final ConcurrentHashMap<Integer, Task> tasks;
    private final List<ClientCallback> clients;

    public ToDoServiceImpl() throws RemoteException {
        super();
        this.tasks = new ConcurrentHashMap<>();
        this.clients = new CopyOnWriteArrayList<>();
    }

    @Override
    public Task addTask(String title, String description, LocalDateTime dueDate) throws RemoteException {
        Task task = new Task(title, description, dueDate);
        tasks.put(task.getId(), task);
        notifyClients();
        return task;
    }

    @Override
    public boolean updateTask(int taskId, String title, String description, LocalDateTime dueDate)
            throws RemoteException {
        Task task = tasks.get(taskId);
        if (task != null) {
            task.setTitle(title);
            task.setDescription(description);
            task.setDueDate(dueDate);
            task.setUpdatedAt(LocalDateTime.now());
            notifyClients();
            return true;
        }
        return false;
    }

    @Override
    public boolean deleteTask(int taskId) throws RemoteException {
        boolean removed = tasks.remove(taskId) != null;
        if (removed)
            notifyClients();
        return removed;
    }

    @Override
    public boolean markTaskAsCompleted(int taskId) throws RemoteException {
        Task task = tasks.get(taskId);
        if (task != null) {
            task.setCompleted(true);
            notifyClients();
            return true;
        }
        return false;
    }

    @Override
    public List<Task> getAllTasks() throws RemoteException {
        return new ArrayList<>(tasks.values());
    }

    @Override
    public List<Task> getTasksByStatus(boolean completed) throws RemoteException {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.isCompleted() == completed) {
                result.add(task);
            }
        }
        return result;
    }

    @Override
    public List<Task> getTasksByDueDate(LocalDateTime dueDate) throws RemoteException {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.getDueDate() != null && task.getDueDate().toLocalDate().equals(dueDate.toLocalDate())) {
                result.add(task);
            }
        }
        return result;
    }

    @Override
    public void registerClient(ClientCallback client) throws RemoteException {
        clients.add(client);
    }

    @Override
    public void unregisterClient(ClientCallback client) throws RemoteException {
        clients.remove(client);
    }

    @Override
    public boolean updateTaskStatus(int taskId, boolean completed) throws RemoteException {
        Task task = tasks.get(taskId);
        if (task != null) {
            task.setCompleted(completed);
            notifyClients();
            return true;
        }
        return false;
    }

    private void notifyClients() {
        List<Task> currentTasks = new ArrayList<>(tasks.values());
        for (ClientCallback client : clients) {
            try {
                client.updateTaskList(currentTasks);
            } catch (RemoteException e) {
                clients.remove(client);
            }
        }
    }
}