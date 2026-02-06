package ovh.ramus.controlcenter;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.extern.log4j.Log4j2;

import java.io.IOException;

/**
 * Main JavaFX application for the Control Center
 */
@Log4j2
public class ControlCenterApp extends Application {
    
    private static ControlCenter controlCenter;
    private static ControlCenterServer server;
    private ControlCenterController controller;
    
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(ControlCenterApp.class.getResource("control-center-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);
        
        controller = fxmlLoader.getController();
        controller.setControlCenter(controlCenter);
        
        stage.setTitle("River Network Control Center");
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> shutdown());
        stage.show();
    }
    
    private void shutdown() {
        log.info("Shutting down control center...");
        if (controller != null) {
            controller.shutdown();
        }
        if (server != null) {
            server.stop();
        }
        Platform.exit();
        System.exit(0);
    }
    
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java -jar controlcenter.jar <config-file-path>");
            System.exit(1);
        }
        
        try {
            // Load configuration
            ControlCenterConfig config = ControlCenterConfig.load(args[0]);
            log.info("Configuration loaded: " + config);
            
            // Create control center
            controlCenter = new ControlCenter();
            
            // Start TCP server
            server = new ControlCenterServer(controlCenter, config.port());
            Thread serverThread = new Thread(server);
            serverThread.setDaemon(true);
            serverThread.start();
            
            log.info("Control center application starting...");
            
            // Launch JavaFX application
            launch();
            
        } catch (Exception e) {
            log.error("Failed to start control center: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
