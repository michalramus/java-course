package ovh.ramus.riversection;

import interfaces.*;

import java.io.FileInputStream;
import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.LinkedList;
import java.util.Properties;
import java.util.Queue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * River section implementation using RMI.
 * Simulates water flow with delay and rainfall.
 */
public class RiverSectionApp implements IRiverSection {
    private final String name;
    private final int delay; // hours
    private int realDischarge = 0; // m³/s
    private int rainfall = 0; // m³/s
    private final Queue<Integer> waterQueue = new LinkedList<>();
    private IRetensionBasin downstreamBasin;
    private final ScheduledExecutorService simulator = Executors.newSingleThreadScheduledExecutor();

    public RiverSectionApp(String name, int delay) {
        this.name = name;
        this.delay = delay;
        
        // Initialize queue with zeros
        for (int i = 0; i < delay; i++) {
            waterQueue.add(0);
        }
    }

    @Override
    public String getName() throws RemoteException {
        return name;
    }

    @Override
    public void setRealDischarge(int realDischarge) throws RemoteException {
        this.realDischarge = realDischarge;
        System.out.println("[" + name + "] Real discharge set to: " + realDischarge + " m³/s");
    }

    @Override
    public void setRainfall(int rainfall) throws RemoteException {
        this.rainfall = rainfall;
        System.out.println("[" + name + "] Rainfall set to: " + rainfall + " m³/s");
    }

    @Override
    public void assignRetensionBasin(IRetensionBasin irb) throws RemoteException {
        this.downstreamBasin = irb;
        System.out.println("[" + name + "] Assigned downstream basin: " + irb.getName());
    }

    public void start() {
        // Simulate water flow every second (1 second = 1 hour)
        simulator.scheduleAtFixedRate(this::simulate, 1, 1, TimeUnit.SECONDS);
        System.out.println("[" + name + "] Simulation started");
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

    private void simulate() {
        try {
            // Add current inflow to queue
            waterQueue.add(realDischarge);
            
            // Get delayed water from queue
            int delayedWater = waterQueue.poll();
            
            // Total water = delayed water + rainfall
            int waterExiting = delayedWater + rainfall;
            
            // Notify downstream basin
            if (downstreamBasin != null) {
                downstreamBasin.setWaterInflow(waterExiting, this);
            }
            
            System.out.println("[" + name + "] Flow: discharge=" + realDischarge + 
                             " m³/s, rainfall=" + rainfall + " m³/s, output=" + waterExiting + " m³/s");
        } catch (RemoteException e) {
            System.err.println("[" + name + "] Error in simulation: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java -jar riversection.jar <config-file>");
            System.exit(1);
        }

        try {
            // Load configuration
            Properties props = new Properties();
            props.load(new FileInputStream(args[0]));
            
            String sectionName = props.getProperty("name");
            int delay = Integer.parseInt(props.getProperty("delay"));
            String tailorHost = props.getProperty("tailor.host");
            int tailorPort = Integer.parseInt(props.getProperty("tailor.port"));
            String upstreamBasinName = props.getProperty("upstream.basin", "");
            String downstreamBasinName = props.getProperty("downstream.basin", "");
            
            // Create river section
            RiverSectionApp section = new RiverSectionApp(sectionName, delay);
            IRiverSection stub = (IRiverSection) UnicastRemoteObject.exportObject(section, 0);
            
            // Connect to Tailor
            Registry registry = LocateRegistry.getRegistry(tailorHost, tailorPort);
            ITailor tailor = (ITailor) registry.lookup("Tailor");
            
            // Register with Tailor
            tailor.register(sectionName, stub);
            System.out.println("[" + sectionName + "] Registered with Tailor");
            
            // Register with upstream basin if configured
            if (!upstreamBasinName.isEmpty()) {
                IRetensionBasin upstreamBasin = (IRetensionBasin) waitForComponent(tailor, upstreamBasinName, 10);
                if (upstreamBasin != null) {
                    upstreamBasin.assignRiverSection(stub);
                    System.out.println("[" + sectionName + "] Registered with upstream basin: " + upstreamBasinName);
                }
            }
            
            // Assign downstream basin if configured
            if (!downstreamBasinName.isEmpty()) {
                IRetensionBasin downstreamBasin = (IRetensionBasin) waitForComponent(tailor, downstreamBasinName, 10);
                if (downstreamBasin != null) {
                    section.assignRetensionBasin(downstreamBasin);
                }
            }
            
            // Register with Environment
            IEnvironment environment = (IEnvironment) waitForComponent(tailor, "Environment", 10);
            if (environment != null) {
                environment.assignRiverSection(stub);
                System.out.println("[" + sectionName + "] Registered with Environment");
            }
            
            // Start simulation
            section.start();
            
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
            System.out.println("River section shutting down...");
        }
    }
}
