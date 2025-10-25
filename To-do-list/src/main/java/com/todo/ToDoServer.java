package com.todo;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ToDoServer {
    public static void main(String[] args) {
        try {
            // Create and export the remote object
            ToDoServiceImpl toDoService = new ToDoServiceImpl();

            // Create the registry on port 1099
            Registry registry = LocateRegistry.createRegistry(1099);

            // Bind the remote object to the registry
            registry.rebind("ToDoService", toDoService);

            // Display a more detailed startup message
            System.out.println("\n==========================================");
            System.out.println("🚀 ToDo Server is now running!");
            System.out.println("📡 RMI Registry is active on port 1099");
            System.out.println("✅ ToDoService is ready for client connections");
            System.out.println("==========================================\n");

            // Keep the server running
            System.out.println("Server is listening for client connections...");
        } catch (Exception e) {
            System.err.println("\n❌ Server Error: " + e.toString());
            e.printStackTrace();
        }
    }
}