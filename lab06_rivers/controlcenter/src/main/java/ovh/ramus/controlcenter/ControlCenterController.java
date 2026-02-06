package ovh.ramus.controlcenter;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import ovh.ramus.rivers.common.HostPort;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Controller for the Control Center GUI
 */
public class ControlCenterController {
    
    @FXML
    private VBox basinContainer;
    
    @FXML
    private VBox rainfallContainer;
    
    @FXML
    private VBox sectionContainer;
    
    private ControlCenter controlCenter;
    private ScheduledExecutorService updateScheduler;
    private Map<Integer, BasinPanel> basinPanels = new HashMap<>();
    private Map<Integer, SectionPanel> sectionPanels = new HashMap<>();
    
    public void initialize() {
        // Will be called after FXML is loaded
    }
    
    public void setControlCenter(ControlCenter controlCenter) {
        this.controlCenter = controlCenter;
        startMonitoring();
    }
    
    private void startMonitoring() {
        // Update basin information every 2 seconds
        updateScheduler = Executors.newSingleThreadScheduledExecutor();
        updateScheduler.scheduleAtFixedRate(this::updateBasins, 0, 2, TimeUnit.SECONDS);
    }
    
    private void updateBasins() {
        Platform.runLater(() -> {
            List<HostPort> basins = controlCenter.getRetentionBasins();
            
            // Add new basins
            for (HostPort basin : basins) {
                if (!basinPanels.containsKey(basin.port())) {
                    BasinPanel panel = new BasinPanel(basin.port(), controlCenter);
                    basinPanels.put(basin.port(), panel);
                    basinContainer.getChildren().add(panel);
                }
            }
            
            // Update all panels
            for (BasinPanel panel : basinPanels.values()) {
                panel.update();
            }
            
            // Update river sections
            updateSections();
        });
    }
    
    private void updateSections() {
        Map<Integer, Integer> rainfallData = controlCenter.getRiverSectionRainfall();
        
        // Add new river sections
        for (Integer port : rainfallData.keySet()) {
            if (!sectionPanels.containsKey(port)) {
                SectionPanel panel = new SectionPanel(port, controlCenter);
                sectionPanels.put(port, panel);
                sectionContainer.getChildren().add(panel);
            }
        }
        
        // Update all section panels
        for (SectionPanel panel : sectionPanels.values()) {
            panel.update();
        }
    }
    
    public void shutdown() {
        if (updateScheduler != null) {
            updateScheduler.shutdown();
        }
    }
    
    /**
     * Panel for displaying river section information
     */
    private static class SectionPanel extends TitledPane {
        private final int port;
        private final ControlCenter controlCenter;
        
        private Label inputLabel;
        private Label outputLabel;
        private Label rainfallLabel;
        private TextArea notesArea;
        
        public SectionPanel(int port, ControlCenter controlCenter) {
            this.port = port;
            this.controlCenter = controlCenter;
            
            setText("River Section (Port: " + port + ")");
            setCollapsible(true);
            setExpanded(true);
            
            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(10));
            
            // Water Input
            Label inputLabelText = new Label("Water Input:");
            inputLabel = new Label("N/A");
            inputLabel.setStyle("-fx-font-weight: bold;");
            
            grid.add(inputLabelText, 0, 0);
            grid.add(inputLabel, 1, 0);
            
            // Water Output
            Label outputLabelText = new Label("Water Output:");
            outputLabel = new Label("N/A");
            outputLabel.setStyle("-fx-font-weight: bold;");
            
            grid.add(outputLabelText, 0, 1);
            grid.add(outputLabel, 1, 1);
            
            // Rainfall
            Label rainfallLabelText = new Label("Current Rainfall:");
            rainfallLabel = new Label("N/A");
            rainfallLabel.setStyle("-fx-font-weight: bold;");
            
            grid.add(rainfallLabelText, 0, 2);
            grid.add(rainfallLabel, 1, 2);
            
            // Notes (on the right side)
            Label notesLabelText = new Label("Notes:");
            notesArea = new TextArea();
            notesArea.setPrefRowCount(3);
            notesArea.setPrefWidth(200);
            notesArea.setWrapText(true);
            notesArea.setPromptText("Add notes here...");
            notesArea.setStyle("-fx-font-size: 11px;");
            
            grid.add(notesLabelText, 2, 0);
            grid.add(notesArea, 2, 1, 1, 2);
            
            setContent(grid);
            setupDragAndDrop();
        }
        
        private void setupDragAndDrop() {
            setOnDragDetected(event -> {
                if (event.getTarget() == this || ((javafx.scene.Node) event.getTarget()).getParent() == this) {
                    javafx.scene.input.Dragboard db = startDragAndDrop(javafx.scene.input.TransferMode.MOVE);
                    javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
                    content.putString("section-" + port);
                    db.setContent(content);
                    event.consume();
                }
            });
            
            setOnDragOver(event -> {
                if (event.getGestureSource() != this && event.getDragboard().hasString() &&
                    event.getDragboard().getString().startsWith("section-")) {
                    event.acceptTransferModes(javafx.scene.input.TransferMode.MOVE);
                }
                event.consume();
            });
            
            setOnDragEntered(event -> {
                if (event.getGestureSource() != this && event.getDragboard().hasString() &&
                    event.getDragboard().getString().startsWith("section-")) {
                    setStyle("-fx-border-color: #2196f3; -fx-border-width: 2px;");
                }
                event.consume();
            });
            
            setOnDragExited(event -> {
                setStyle("");
                event.consume();
            });
            
            setOnDragDropped(event -> {
                javafx.scene.input.Dragboard db = event.getDragboard();
                boolean success = false;
                
                if (db.hasString() && db.getString().startsWith("section-")) {
                    VBox parent = (VBox) getParent();
                    int draggedPort = Integer.parseInt(db.getString().substring(8));
                    
                    // Find source and target nodes
                    javafx.scene.Node sourceNode = null;
                    javafx.scene.Node targetNode = this;
                    
                    for (javafx.scene.Node node : parent.getChildren()) {
                        if (node instanceof SectionPanel && ((SectionPanel) node).port == draggedPort) {
                            sourceNode = node;
                            break;
                        }
                    }
                    
                    if (sourceNode != null) {
                        int sourceIndex = parent.getChildren().indexOf(sourceNode);
                        int targetIndex = parent.getChildren().indexOf(targetNode);
                        
                        parent.getChildren().remove(sourceNode);
                        parent.getChildren().add(targetIndex, sourceNode);
                        success = true;
                    }
                }
                
                event.setDropCompleted(success);
                event.consume();
            });
        }
        
        public void update() {
            // Get water input
            Map<Integer, Integer> inputData = controlCenter.getRiverSectionInput();
            Integer input = inputData.get(port);
            
            if (input != null) {
                inputLabel.setText(input + " m³/s");
                inputLabel.setStyle("-fx-text-fill: #1976d2; -fx-font-weight: bold;");
            } else {
                inputLabel.setText("N/A");
                inputLabel.setStyle("");
            }
            
            // Get water output
            Map<Integer, Integer> outputData = controlCenter.getRiverSectionOutput();
            Integer output = outputData.get(port);
            
            if (output != null) {
                outputLabel.setText(output + " m³/s");
                outputLabel.setStyle("-fx-text-fill: #7b1fa2; -fx-font-weight: bold;");
            } else {
                outputLabel.setText("N/A");
                outputLabel.setStyle("");
            }
            
            // Get current rainfall
            Map<Integer, Integer> rainfallData = controlCenter.getRiverSectionRainfall();
            Integer rainfall = rainfallData.get(port);
            
            if (rainfall != null) {
                String color = rainfall > 20 ? "#d32f2f" : rainfall > 10 ? "#f57c00" : "#388e3c";
                rainfallLabel.setText(rainfall + " m³/s");
                rainfallLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
            } else {
                rainfallLabel.setText("N/A");
                rainfallLabel.setStyle("");
            }
        }
    }
    
    /**
     * Panel for displaying and controlling a single retention basin
     */
    private static class BasinPanel extends TitledPane {
        private final int port;
        private final ControlCenter controlCenter;
        
        private Label fillingLabel;
        private Label dischargeLabel;
        private Label inflowLabel;
        private ProgressBar fillingBar;
        private TextField dischargeField;
        
        public BasinPanel(int port, ControlCenter controlCenter) {
            this.port = port;
            this.controlCenter = controlCenter;
            
            setText("Retention Basin (Port: " + port + ")");
            setCollapsible(true);
            setExpanded(true);
            
            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(10));
            
            // Filling percentage
            Label fillLabel = new Label("Filling:");
            fillingLabel = new Label("0%");
            fillingBar = new ProgressBar(0);
            fillingBar.setPrefWidth(200);
            
            grid.add(fillLabel, 0, 0);
            grid.add(fillingLabel, 1, 0);
            grid.add(fillingBar, 2, 0);
            
            // Current discharge
            Label currentDischargeLabel = new Label("Current Discharge:");
            dischargeLabel = new Label("0 m³/s");
            
            grid.add(currentDischargeLabel, 0, 1);
            grid.add(dischargeLabel, 1, 1);
            
            // Current inflow
            Label currentInflowLabel = new Label("Current Inflow:");
            inflowLabel = new Label("N/A");
            
            grid.add(currentInflowLabel, 0, 2);
            grid.add(inflowLabel, 1, 2);
            
            // Set discharge
            Label setDischargeLabel = new Label("Set Discharge:");
            dischargeField = new TextField("0");
            dischargeField.setPrefWidth(100);
            
            Button setButton = new Button("Set");
            setButton.setOnAction(e -> setDischarge());
            
            grid.add(setDischargeLabel, 0, 3);
            grid.add(dischargeField, 1, 3);
            grid.add(setButton, 2, 3);
            
            setContent(grid);
            setupDragAndDrop();
        }
        
        private void setupDragAndDrop() {
            setOnDragDetected(event -> {
                if (event.getTarget() == this || ((javafx.scene.Node) event.getTarget()).getParent() == this) {
                    javafx.scene.input.Dragboard db = startDragAndDrop(javafx.scene.input.TransferMode.MOVE);
                    javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
                    content.putString("basin-" + port);
                    db.setContent(content);
                    event.consume();
                }
            });
            
            setOnDragOver(event -> {
                if (event.getGestureSource() != this && event.getDragboard().hasString() &&
                    event.getDragboard().getString().startsWith("basin-")) {
                    event.acceptTransferModes(javafx.scene.input.TransferMode.MOVE);
                }
                event.consume();
            });
            
            setOnDragEntered(event -> {
                if (event.getGestureSource() != this && event.getDragboard().hasString() &&
                    event.getDragboard().getString().startsWith("basin-")) {
                    setStyle("-fx-border-color: #2196f3; -fx-border-width: 2px;");
                }
                event.consume();
            });
            
            setOnDragExited(event -> {
                setStyle("");
                event.consume();
            });
            
            setOnDragDropped(event -> {
                javafx.scene.input.Dragboard db = event.getDragboard();
                boolean success = false;
                
                if (db.hasString() && db.getString().startsWith("basin-")) {
                    VBox parent = (VBox) getParent();
                    int draggedPort = Integer.parseInt(db.getString().substring(6));
                    
                    // Find source and target nodes
                    javafx.scene.Node sourceNode = null;
                    javafx.scene.Node targetNode = this;
                    
                    for (javafx.scene.Node node : parent.getChildren()) {
                        if (node instanceof BasinPanel && ((BasinPanel) node).port == draggedPort) {
                            sourceNode = node;
                            break;
                        }
                    }
                    
                    if (sourceNode != null) {
                        int sourceIndex = parent.getChildren().indexOf(sourceNode);
                        int targetIndex = parent.getChildren().indexOf(targetNode);
                        
                        parent.getChildren().remove(sourceNode);
                        parent.getChildren().add(targetIndex, sourceNode);
                        success = true;
                    }
                }
                
                event.setDropCompleted(success);
                event.consume();
            });
        }
        
        public void update() {
            // Get filling percentage
            Long filling = controlCenter.getFillingPercentage(port);
            if (filling != null) {
                fillingLabel.setText(filling + "%");
                fillingBar.setProgress(filling / 100.0);
            } else {
                fillingLabel.setText("N/A");
                fillingBar.setProgress(0);
            }
            
            // Get current discharge
            Integer discharge = controlCenter.getWaterDischarge(port);
            if (discharge != null) {
                dischargeLabel.setText(discharge + " m³/s");
            } else {
                dischargeLabel.setText("N/A");
            }
            
            // Get current inflow (optional reporting)
            Map<Integer, Integer> inflowData = controlCenter.getBasinInflow();
            Integer inflow = inflowData.get(port);
            if (inflow != null) {
                inflowLabel.setText(inflow + " m³/s");
                inflowLabel.setStyle("-fx-text-fill: #1976d2; -fx-font-weight: bold;");
            } else {
                inflowLabel.setText("N/A");
                inflowLabel.setStyle("");
            }
        }
        
        private void setDischarge() {
            try {
                int discharge = Integer.parseInt(dischargeField.getText());
                if (discharge < 0) {
                    showError("Discharge must be non-negative");
                    return;
                }
                controlCenter.setWaterDischarge(port, discharge);
            } catch (NumberFormatException e) {
                showError("Invalid discharge value");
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
}
