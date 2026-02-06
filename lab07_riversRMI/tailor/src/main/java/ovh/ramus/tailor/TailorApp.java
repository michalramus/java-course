package ovh.ramus.tailor;

import interfaces.ITailor;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;
import java.rmi.Remote;

/**
 * Tailor serves as RMI registry for the river system.
 * It allows components to register and discover each other.
 */
public class TailorApp implements ITailor {
    private final Map<String, Remote> registry = new HashMap<>();

    @Override
    public boolean register(String name, Remote r) throws RemoteException {
        registry.put(name, r);
        System.out.println("Registered: " + name);
        return true;
    }

    @Override
    public boolean unregister(String name) throws RemoteException {
        Remote removed = registry.remove(name);
        if (removed != null) {
            System.out.println("Unregistered: " + name);
            return true;
        }
        return false;
    }

    @Override
    public Remote getRemote(String name) throws RemoteException {
        Remote remote = registry.get(name);
        if (remote == null) {
            System.out.println("Component not found: " + name);
        }
        return remote;
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java -jar tailor.jar <port>");
            System.exit(1);
        }

        try {
            int port = Integer.parseInt(args[0]);
            
            TailorApp tailor = new TailorApp();
            ITailor stub = (ITailor) UnicastRemoteObject.exportObject(tailor, 0);
            
            Registry rmiRegistry = LocateRegistry.createRegistry(port);
            rmiRegistry.rebind("Tailor", stub);
            
            System.out.println("Tailor RMI registry started on port " + port);
            System.out.println("Press Ctrl+C to stop...");
            
            // Keep the application running
            Thread.currentThread().join();
            
        } catch (NumberFormatException e) {
            System.err.println("Invalid port number: " + args[0]);
            System.exit(1);
        } catch (RemoteException e) {
            System.err.println("Failed to start RMI registry: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        } catch (InterruptedException e) {
            System.out.println("Tailor shutting down...");
        }
    }
}
