package ovh.ramus.retentionbasin;

import interfaces.*;

import java.io.FileInputStream;
import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Retention basin implementation using RMI.
 * Simulates water storage with inflow, outflow, and discharge control.
 */
public class RetentionBasinApp implements IRetensionBasin {
    private final String name;
    private final long maxVolume; // m³
    private long currentVolume = 0; // m³
    private int waterDischarge = 0; // m³/s - actual discharge
    private int desiredDischarge = 0; // m³/s - set by control center
    private final Map<String, Integer> inflows = new ConcurrentHashMap<>();
    private IRiverSection outgoingRiverSection;
    private final ScheduledExecutorService simulator = Executors.newSingleThreadScheduledExecutor();

    public RetentionBasinApp(String name, long maxVolume, long initialVolume, int initialDischarge) {
        this.name = name;
        this.maxVolume = maxVolume;
        this.currentVolume = initialVolume;
        this.waterDischarge = initialDischarge;
        this.desiredDischarge = initialDischarge;
    }

    @Override
    public String getName() throws RemoteException {
        return name;
    }

    @Override
    public int getWaterDischarge() throws RemoteException {
        return waterDischarge;
    }

    @Override
    public long getFillingPercentage() throws RemoteException {
        if (maxVolume == 0) return 0;
        return (currentVolume * 100) / maxVolume;
    }

    @Override
    public void setWaterDischarge(int waterDischarge) throws RemoteException {
        this.desiredDischarge = waterDischarge;
        System.out.println("[" + name + "] Desired discharge set to: " + waterDischarge + " m³/s");
    }

    @Override
    public void setWaterInflow(int waterInflow, IRiverSection irs) throws RemoteException {
        String sectionName = irs.getName();
        inflows.put(sectionName, waterInflow);
        System.out.println("[" + name + "] Inflow from " + sectionName + " set to: " + waterInflow + " m³/s");
    }

    @Override
    public void assignRiverSection(IRiverSection irs) throws RemoteException {
        this.outgoingRiverSection = irs;
        System.out.println("[" + name + "] Assigned outgoing river section: " + irs.getName());
    }

    public void start() {
        // Simulate every second (1 second = 1 hour)
        simulator.scheduleAtFixedRate(this::simulate, 1, 1, TimeUnit.SECONDS);
        System.out.println("[" + name + "] Simulation started");
    }

    private void simulate() {
        try {
            // Calculate total inflow
            int totalInflow = inflows.values().stream().mapToInt(Integer::intValue).sum();
            
            // Determine actual discharge
            int actualDischarge;
            
            if (currentVolume >= maxVolume && totalInflow > desiredDischarge) {
                // Basin full - discharge all incoming water
                actualDischarge = totalInflow;
                System.out.println("[" + name + "] Basin at 100% - auto-adjusting discharge to " + actualDischarge + " m³/s");
            } else if (currentVolume < desiredDischarge) {
                // Basin low - discharge only available water
                actualDischarge = (int) currentVolume;
            } else {
                // Normal operation
                actualDischarge = desiredDischarge;
            }
            
            waterDischarge = actualDischarge;
            
            // Update volume (inflow - outflow per second)
            long volumeChange = totalInflow - actualDischarge;
            long newVolume = currentVolume + volumeChange;
            
            // Clamp to valid range
            if (newVolume > maxVolume) {
                newVolume = maxVolume;
            } else if (newVolume < 0) {
                newVolume = 0;
            }
            
            currentVolume = newVolume;
            
            // Notify outgoing river section
            if (outgoingRiverSection != null) {
                outgoingRiverSection.setRealDischarge(actualDischarge);
            }
            
            System.out.println("[" + name + "] Status: volume=" + currentVolume + "/" + maxVolume + " m³ (" + 
                             getFillingPercentage() + "%), inflow=" + totalInflow + " m³/s, discharge=" + actualDischarge + " m³/s");
        } catch (RemoteException e) {
            System.err.println("[" + name + "] Error in simulation: " + e.getMessage());
        }
    }

    private static Remote waitForComponent(ITailor tailor, String componentName, int maxWaitSeconds) throws RemoteException {
        System.out.println("Waiting for " + componentName + " to register...");
        int attempts = 0;
        while (attempts < maxWaitSeconds * 2) {
            Remote component = tailor.getRemote(componentName);
            if (component != null) {
                System.out.println("Found " + componentName);
                return component;
            }
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            attempts++;
        }
        System.out.println("Warning: " + componentName + " not found after " + maxWaitSeconds + " seconds");
        return null;
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java -jar retentionbasin.jar <config-file>");
            System.exit(1);
        }

        try {
            // Load configuration
            Properties props = new Properties();
            props.load(new FileInputStream(args[0]));
            
            String basinName = props.getProperty("name");
            long maxVolume = Long.parseLong(props.getProperty("max.volume"));
            long initialVolume = Long.parseLong(props.getProperty("initial.volume", "0"));
            int initialDischarge = Integer.parseInt(props.getProperty("initial.discharge", "0"));
            String tailorHost = props.getProperty("tailor.host");
            int tailorPort = Integer.parseInt(props.getProperty("tailor.port"));
            String outgoingSectionName = props.getProperty("outgoing.section", "");
            
            // Create retention basin
            RetentionBasinApp basin = new RetentionBasinApp(basinName, maxVolume, initialVolume, initialDischarge);
            IRetensionBasin stub = (IRetensionBasin) UnicastRemoteObject.exportObject(basin, 0);
            
            // Connect to Tailor
            Registry registry = LocateRegistry.getRegistry(tailorHost, tailorPort);
            ITailor tailor = (ITailor) registry.lookup("Tailor");
            
            // Register with Tailor
            tailor.register(basinName, stub);
            System.out.println("[" + basinName + "] Registered with Tailor");
            
            // Assign outgoing river section if configured
            if (!outgoingSectionName.isEmpty()) {
                IRiverSection outgoingSection = (IRiverSection) waitForComponent(tailor, outgoingSectionName, 10);
                if (outgoingSection != null) {
                    basin.assignRiverSection(outgoingSection);
                }
            }
            
            // Register with ControlCenter
            IControlCenter controlCenter = (IControlCenter) waitForComponent(tailor, "ControlCenter", 10);
            if (controlCenter != null) {
                controlCenter.assignRetensionBasin(stub);
                System.out.println("[" + basinName + "] Registered with ControlCenter");
            }
            
            // Start simulation
            basin.start();
            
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
            System.out.println("Retention basin shutting down...");
        }
    }
}
