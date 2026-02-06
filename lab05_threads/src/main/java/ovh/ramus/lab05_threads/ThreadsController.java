package ovh.ramus.lab05_threads;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import lombok.Setter;
import ovh.ramus.lab05_threads.board.Board;
import ovh.ramus.lab05_threads.board.Creator;
import ovh.ramus.lab05_threads.board.Treasure;
import ovh.ramus.lab05_threads.figures.Figure;
import ovh.ramus.lab05_threads.figures.Pusher;
import ovh.ramus.lab05_threads.figures.Searcher;
import ovh.ramus.lab05_threads.figures.Shooter;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ThreadsController {
    @FXML
    private GridPane boardGrid;
    @FXML
    private Button startBtn;
    @FXML
    private Button stopBtn;
    @FXML
    private VBox statusBox;
    @FXML
    private TextField timeScalerField;
    @FXML
    private TextField boardWidthField;
    @FXML
    private TextField boardHeightField;

    private Board board;
    private Creator creator;
    private ScheduledExecutorService refresher;
    private Label[][] cells;
    private double timeScaler = 1.0; // default time scaler
    @Setter
    private Stage stage;

    @FXML
    public void initialize() {
        stopBtn.setDisable(true);
    }

    private void createGrid(int width, int height) {
        boardGrid.getChildren().clear();
        cells = new Label[height][width];
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                Label l = new Label(" ");
                l.setMinSize(28, 28);
                l.setStyle("-fx-border-color: gray; -fx-alignment: center;");
                boardGrid.add(l, c, r);
                cells[r][c] = l;
            }
        }
    }

    public void setTimeScaler(double scaler) {
        this.timeScaler = Math.max(0.1, scaler);
        if (timeScalerField != null) {
            timeScalerField.setText(String.valueOf(this.timeScaler));
        }
    }

    @FXML
    protected void onStart() {
        // Read time scaler before starting
        try {
            double scaler = Double.parseDouble(timeScalerField.getText());
            setTimeScaler(scaler);
        } catch (NumberFormatException e) {
            // Use current value
        }
        startSimulation();
        startBtn.setDisable(true);
        stopBtn.setDisable(false);
    }

    @FXML
    protected void onStop() {
        stopSimulation();
        startBtn.setDisable(false);
        stopBtn.setDisable(true);
    }

    private void startSimulation() {
        if (creator != null) return;
        
        // Read board dimensions from text fields
        int width = 10;
        int height = 10;
        try {
            width = Math.max(5, Math.min(Integer.parseInt(boardWidthField.getText()), 30));
            height = Math.max(5, Math.min(Integer.parseInt(boardHeightField.getText()), 30));
        } catch (NumberFormatException e) {
            // Use defaults
        }
        
        // Create grid with specified dimensions
        createGrid(width, height);
        
        // Resize window to fit board
        if (stage != null) {
            double cellSize = 30;
            double sidebarWidth = 250;
            double statusWidth = 200;
            double padding = 60;
            double windowWidth = width * cellSize + sidebarWidth + statusWidth + padding;
            double windowHeight = height * cellSize + padding + 100;
            stage.setWidth(Math.max(600, Math.min(1600, windowWidth)));
            stage.setHeight(Math.max(400, Math.min(1000, windowHeight)));
        }
        
        board = new Board(width, height);
        long creatorDelay = (long) (600 / timeScaler);
        creator = new Creator(board, creatorDelay, timeScaler);
        creator.start();

        //Refresh JavaFX
        refresher = Executors.newSingleThreadScheduledExecutor();
        refresher.scheduleAtFixedRate(() -> Platform.runLater(this::refreshUI), 0, 300, TimeUnit.MILLISECONDS);
    }

    private void stopSimulation() {
        if (creator != null) {
            creator.shutdown();
            creator = null;
        }
        if (board != null) {
            List<Figure> fr = board.getFiguresSnapshot();
            for (Figure f : fr) f.kill();
            board = null;
        }
        if (refresher != null) {
            refresher.shutdownNow();
            refresher = null;
        }
    }

    private void refreshUI() {
        if (board == null || cells == null) return;
        // clear
        for (int r = 0; r < cells.length; r++) {
            for (int c = 0; c < cells[0].length; c++) {
                cells[r][c].setText(" ");
                cells[r][c].setStyle("-fx-border-color: gray; -fx-alignment: center;");
            }
        }

        // treasures
        for (Treasure t : board.getTreasuresSnapshot()) {
            if (board.isInBounds(t.x(), t.y())) {
                cells[t.y()][t.x()].setText("T");
                cells[t.y()][t.x()].setStyle("-fx-border-color: gray; -fx-alignment: center; -fx-background-color: gold; -fx-text-fill: black;");
            }
        }

        // figures
        for (Figure f : board.getFiguresSnapshot()) {
            String s = "?";
            String color = "white";
            if (f instanceof Searcher) {
                s = "S";
                color = "lightblue";
            } else if (f instanceof Pusher) {
                s = "P";
                color = "orange";
            } else if (f instanceof Shooter) {
                s = "H";
                color = "crimson";
            }
            if (board.isInBounds(f.getX(), f.getY())) {
                cells[f.getY()][f.getX()].setText(s);
                cells[f.getY()][f.getX()].setStyle("-fx-border-color: gray; -fx-alignment: center; -fx-background-color: " + color + "; -fx-text-fill: black; -fx-font-weight: bold;");
            }
        }

        // update status box
        statusBox.getChildren().clear();
        statusBox.getChildren().add(new Label("Figures: " + board.getFiguresSnapshot().size()));
        statusBox.getChildren().add(new Label("Treasures: " + board.getTreasuresSnapshot().size()));
        statusBox.getChildren().add(new Label("Time Scaler: " + timeScaler + "x"));
    }
}

