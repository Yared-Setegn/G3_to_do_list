package com.todo;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ClientCallback extends Remote {
    void updateTaskList(List<Task> updatedList) throws RemoteException;
}