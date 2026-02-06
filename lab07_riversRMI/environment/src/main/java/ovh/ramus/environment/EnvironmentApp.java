package ovh.ramus.environment;

import interfaces.IEnvironment;
import interfaces.IRiverSection;
import interfaces.ITailor;

import java.io.FileInputStream;
import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Environment implementation using RMI.
 * Generates atmospheric precipitation for river sections.
 */
public class EnvironmentApp implements IEnvironment {
    private static final String ENVIRONMENT_NAME = "Environment";
    private final List<IRiverSection> riverSections = new ArrayList<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final Random random = new Random();
    private final int minRainfall;
    private final int maxRainfall;
    private final int intervalSeconds;

    public EnvironmentApp(int minRainfall, int maxRainfall, int intervalSeconds) {
        this.minRainfall = minRainfall;
        this.maxRainfall = maxRainfall;
        this.intervalSeconds = intervalSeconds;
    }

    @Override
    public String getName() throws RemoteException {
        return ENVIRONMENT_NAME;
    }

    @Override
    public void assignRiverSection(IRiverSection irs) throws RemoteException {
        riverSections.add(irs);
        System.out.println("[Environment] Registered river section: " + irs.getName());
    }

    public void start() {
        // Generate rainfall at configured intervals
        scheduler.scheduleAtFixedRate(this::generateRainfall, intervalSeconds, intervalSeconds, TimeUnit.SECONDS);
        System.out.println("[Environment] Started generating rainfall every " + intervalSeconds + " seconds");
    }

    private void generateRainfall() {
        for (IRiverSection section : riverSections) {
            try {
                int rainfall = minRainfall + random.nextInt(maxRainfall - minRainfall + 1);
                section.setRainfall(rainfall);
                System.out.println("[Environment] Set rainfall for " + section.getName() + ": " + rainfall + " m³/s");
            } catch (RemoteException e) {
                System.err.println("[Environment] Failed to set rainfall for section: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java -jar environment.jar <config-file>");
            System.exit(1);
        }

        try {
            // Load configuration
            Properties props = new Properties();
            props.load(new FileInputStream(args[0]));
            
            int minRainfall = Integer.parseInt(props.getProperty("rainfall.min", "0"));
            int maxRainfall = Integer.parseInt(props.getProperty("rainfall.max", "10"));
            int intervalSeconds = Integer.parseInt(props.getProperty("interval.seconds", "5"));
            String tailorHost = props.getProperty("tailor.host");
            int tailorPort = Integer.parseInt(props.getProperty("tailor.port"));
            
            // Create environment
            EnvironmentApp environment = new EnvironmentApp(minRainfall, maxRainfall, intervalSeconds);
            IEnvironment stub = (IEnvironment) UnicastRemoteObject.exportObject(environment, 0);
            
            // Connect to Tailor
            Registry registry = LocateRegistry.getRegistry(tailorHost, tailorPort);
            ITailor tailor = (ITailor) registry.lookup("Tailor");
            
            // Register with Tailor
            tailor.register(ENVIRONMENT_NAME, stub);
            System.out.println("[Environment] Registered with Tailor");
            
            // Start generating rainfall
            environment.start();
            
            // Keep running
            Thread.currentThread().join();
            
        } catch (RemoteException | NotBoundException e) {
            System.err.println("RMI error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Failed to load configuration: " + e.getMessage());
            System.exit(1);
        } catch (InterruptedException e) {
            System.out.println("Environment shutting down...");
        }
    }
}
