package ovh.ramus.lab04_visualizer_gui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import ovh.ramus.model.MInd112;
import ovh.ramus.model.Port;
import ovh.ramus.model.ShipType;
import ovh.ramus.service.MaritimeDataService;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public class MaritimeController {
    @FXML
    private ComboBox<String> portComboBox;
    
    @FXML
    private ComboBox<String> shipTypeComboBox;
    
    @FXML
    private Spinner<Integer> startYearSpinner;
    
    @FXML
    private Spinner<Integer> endYearSpinner;
    
    @FXML
    private Button fetchButton;
    
    @FXML
    private BarChart<String, Number> shipChart;
    
    @FXML
    private CategoryAxis xAxis;
    
    @FXML
    private NumberAxis yAxis;
    
    @FXML
    private Label statusLabel;
    
    @FXML
    private ComboBox<String> chartTypeComboBox;
    
    private MaritimeDataService dataService;
    private List<MInd112> currentData;

    @FXML
    public void initialize() {
        dataService = new MaritimeDataService();
        
        // Initialize port combo box
        List<String> ports = Arrays.stream(Port.values())
                .map(Port::getName)
                .collect(Collectors.toList());
        ports.addFirst("All");
        portComboBox.setItems(FXCollections.observableArrayList(ports));
        portComboBox.setValue("All");
        
        // Initialize ship type combo box
        List<String> shipTypes = Arrays.stream(ShipType.values())
                .map(ShipType::toString)
                .collect(Collectors.toList());
        shipTypes.addFirst("All");
        shipTypeComboBox.setItems(FXCollections.observableArrayList(shipTypes));
        shipTypeComboBox.setValue("All");
        
        // Initialize year spinners
        SpinnerValueFactory<Integer> startFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(0, Integer.MAX_VALUE, 2019);
        startYearSpinner.setValueFactory(startFactory);
        
        SpinnerValueFactory<Integer> endFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(0, Integer.MAX_VALUE, 2025);
        endYearSpinner.setValueFactory(endFactory);
        
        // Initialize chart type combo box
        chartTypeComboBox.setItems(FXCollections.observableArrayList("By Year", "By Port", "By Ship Type"));
        chartTypeComboBox.setValue("By Year");
        
        // Set up chart
        xAxis.setLabel("Category");
        yAxis.setLabel("Number of Ships");
        shipChart.setTitle("Maritime Transport Data");
        shipChart.setAnimated(false);
        
        xAxis.setAutoRanging(true);
        yAxis.setAutoRanging(true);
        
        statusLabel.setText("Ready");
    }

    @FXML
    private void onFetchData() {
        fetchButton.setDisable(true);
        statusLabel.setText("Fetching data...");
        
        // Get filter values
        String portStr = portComboBox.getValue();
        String shipTypeStr = shipTypeComboBox.getValue();
        Integer startYear = startYearSpinner.getValue();
        Integer endYear = endYearSpinner.getValue();
        
        // Validate year range
        if (startYear > endYear) {
            statusLabel.setText("Invalid year range: start year cannot be higher than end year");
            showAlert("Invalid Year Range", "Start year (" + startYear + ") cannot be higher than end year (" + endYear + ").");
            fetchButton.setDisable(false);
            return;
        }
        
        Port port = (portStr != null && !portStr.equals("All")) ? Port.fromString(portStr) : null;
        ShipType shipType = (shipTypeStr != null && !shipTypeStr.equals("All")) ? ShipType.fromString(shipTypeStr) : null;
        
        // Fetch data
        new Thread(() -> {
            try {
                currentData = dataService.fetchShipData(port, shipType, startYear, endYear);
                
                Platform.runLater(() -> {
                    statusLabel.setText("Fetched " + currentData.size() + " records");
                    updateChart();
                    fetchButton.setDisable(false);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    statusLabel.setText("Error: " + e.getMessage());
                    showAlert("Error Fetching Data", "Failed to fetch data from API: " + e.getMessage());
                    fetchButton.setDisable(false);
                });
            }
        }).start();
    }

    @FXML
    private void onChartTypeChanged() {
        if (currentData != null && !currentData.isEmpty()) {
            updateChart();
        }
    }

    private void updateChart() {
        shipChart.getData().clear();
        
        String chartType = chartTypeComboBox.getValue();
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        xAxis.setAutoRanging(true);
        xAxis.setGapStartAndEnd(true);
        xAxis.setStartMargin(5.0);
        xAxis.setEndMargin(5.0);
        
        switch (chartType) {
            case "By Year":
                series.setName("Ships by Year");
                Map<Integer, Integer> byYear = dataService.aggregateByYear(currentData);
                
                byYear.entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .forEach(entry -> series.getData().add(
                                new XYChart.Data<>(String.valueOf(entry.getKey()), entry.getValue())
                        ));
                xAxis.setLabel("Year");
                break;
                
            case "By Port":
                series.setName("Ships by Port");
                Map<Port, Integer> byPort = dataService.aggregateByPort(currentData);
                
                byPort.forEach((port, count) -> 
                        series.getData().add(new XYChart.Data<>(port.toString(), count))
                );
                xAxis.setLabel("Port");
                break;
                
            case "By Ship Type":
                series.setName("Ships by Type");
                Map<ShipType, Integer> byType = dataService.aggregateByShipType(currentData);

                byType.forEach((type, count) -> 
                        series.getData().add(new XYChart.Data<>(type.toString(), count))
                );
                xAxis.setLabel("Ship Type");
                break;
        }
        
        shipChart.getData().add(series);
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
