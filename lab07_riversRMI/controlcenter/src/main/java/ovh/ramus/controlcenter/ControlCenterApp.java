package ovh.ramus.controlcenter;

import interfaces.IControlCenter;
import interfaces.IRetensionBasin;
import interfaces.ITailor;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.FileInputStream;
import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Control Center implementation using RMI with JavaFX GUI.
 * Monitors and controls retention basins.
 */
public class ControlCenterApp extends Application implements IControlCenter {
    private static final String CONTROL_CENTER_NAME = "ControlCenter";
    private final Map<String, IRetensionBasin> basins = new LinkedHashMap<>();
    private final Map<String, BasinPanel> basinPanels = new LinkedHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private VBox mainContainer;
    private static String configFile;

    @Override
    public String getName() throws RemoteException {
        return CONTROL_CENTER_NAME;
    }

    @Override
    public void assignRetensionBasin(IRetensionBasin irb) throws RemoteException {
        String name = irb.getName();
        basins.put(name, irb);
        
        Platform.runLater(() -> {
            BasinPanel panel = new BasinPanel(name, irb);
            basinPanels.put(name, panel);
            mainContainer.getChildren().add(panel.getPanel());
        });
        
        System.out.println("[ControlCenter] Registered basin: " + name);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("River Control Center");
        
        mainContainer = new VBox(10);
        mainContainer.setPadding(new Insets(15));
        
        Label title = new Label("Retention Basin Control Center");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        mainContainer.getChildren().add(title);
        
        ScrollPane scrollPane = new ScrollPane(mainContainer);
        scrollPane.setFitToWidth(true);
        
        Scene scene = new Scene(scrollPane, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // Start RMI server in background
        new Thread(() -> {
            try {
                initializeRMI();
            } catch (Exception e) {
                System.err.println("Failed to initialize RMI: " + e.getMessage());
                e.printStackTrace();
                Platform.exit();
            }
        }).start();
        
        // Start periodic updates
        scheduler.scheduleAtFixedRate(this::updateBasins, 1, 1, TimeUnit.SECONDS);
        
        primaryStage.setOnCloseRequest(event -> {
            scheduler.shutdown();
            System.exit(0);
        });
    }

    private void initializeRMI() throws IOException, NotBoundException {
        Properties props = new Properties();
        props.load(new FileInputStream(configFile));
        
        String tailorHost = props.getProperty("tailor.host");
        int tailorPort = Integer.parseInt(props.getProperty("tailor.port"));
        
        // Export this object
        IControlCenter stub = (IControlCenter) UnicastRemoteObject.exportObject(this, 0);
        
        // Connect to Tailor
        Registry registry = LocateRegistry.getRegistry(tailorHost, tailorPort);
        ITailor tailor = (ITailor) registry.lookup("Tailor");
        
        // Register with Tailor
        tailor.register(CONTROL_CENTER_NAME, stub);
        System.out.println("[ControlCenter] Registered with Tailor");
    }

    private void updateBasins() {
        Platform.runLater(() -> {
            for (Map.Entry<String, BasinPanel> entry : basinPanels.entrySet()) {
                entry.getValue().update();
            }
        });
    }

    private class BasinPanel {
        private final String name;
        private final IRetensionBasin basin;
        private final Label fillingLabel;
        private final Label dischargeLabel;
        private final ProgressBar fillingBar;
        private final TextField dischargeField;
        private final GridPane panel;

        public BasinPanel(String name, IRetensionBasin basin) {
            this.name = name;
            this.basin = basin;
            
            panel = new GridPane();
            panel.setHgap(10);
            panel.setVgap(5);
            panel.setPadding(new Insets(10));
            panel.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1px; -fx-background-color: #f9f9f9;");
            
            Label nameLabel = new Label(name);
            nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
            panel.add(nameLabel, 0, 0, 3, 1);
            
            panel.add(new Label("Filling:"), 0, 1);
            fillingLabel = new Label("0%");
            panel.add(fillingLabel, 1, 1);
            
            fillingBar = new ProgressBar(0);
            fillingBar.setPrefWidth(200);
            panel.add(fillingBar, 2, 1);
            
            panel.add(new Label("Discharge:"), 0, 2);
            dischargeLabel = new Label("0 m³/s");
            panel.add(dischargeLabel, 1, 2);
            
            panel.add(new Label("Set Discharge:"), 0, 3);
            dischargeField = new TextField("0");
            dischargeField.setPrefWidth(100);
            panel.add(dischargeField, 1, 3);
            
            Button setButton = new Button("Set");
            setButton.setOnAction(e -> setDischarge());
            panel.add(setButton, 2, 3);
        }

        public GridPane getPanel() {
            return panel;
        }

        public void update() {
            try {
                long filling = basin.getFillingPercentage();
                int discharge = basin.getWaterDischarge();
                
                fillingLabel.setText(filling + "%");
                dischargeLabel.setText(discharge + " m³/s");
                fillingBar.setProgress(filling / 100.0);
                
                // Color coding
                if (filling >= 90) {
                    fillingBar.setStyle("-fx-accent: red;");
                } else if (filling >= 70) {
                    fillingBar.setStyle("-fx-accent: orange;");
                } else {
                    fillingBar.setStyle("-fx-accent: green;");
                }
                
            } catch (RemoteException e) {
                System.err.println("[ControlCenter] Failed to update basin " + name + ": " + e.getMessage());
            }
        }

        private void setDischarge() {
            try {
                int discharge = Integer.parseInt(dischargeField.getText());
                basin.setWaterDischarge(discharge);
                System.out.println("[ControlCenter] Set discharge for " + name + " to " + discharge + " m³/s");
            } catch (NumberFormatException e) {
                showError("Invalid discharge value");
            } catch (RemoteException e) {
                showError("Failed to set discharge: " + e.getMessage());
            }
        }

        private void showError(String message) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java -jar controlcenter.jar <config-file>");
            System.exit(1);
        }
        configFile = args[0];
        launch(args);
    }
}
