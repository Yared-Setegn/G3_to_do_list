import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ToDoServer {
    public static void main(String[] args) {
        try {
            // Create and export the remote object
            ToDoServiceImpl todoService = new ToDoServiceImpl();

            // Create the registry on port 1099
            Registry registry = LocateRegistry.createRegistry(1099);

            // Bind the remote object to the registry
            registry.rebind("ToDoService", todoService);

            System.out.println("ToDo Server is ready!");
        } catch (Exception e) {
            System.err.println("Server exception: " + e.toString());
            e.printStackTrace();
        }
    }
}