package ovh.ramus.lab05_threads;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ThreadsApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(ThreadsApplication.class.getResource("threads-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);
        
        // Get controller and set time scaler from application parameters
        ThreadsController controller = fxmlLoader.getController();
        controller.setStage(stage);
        
        var params = getParameters();
        if (!params.getRaw().isEmpty()) {
            try {
                double scaler = Double.parseDouble(params.getRaw().get(0));
                controller.setTimeScaler(scaler);
            } catch (NumberFormatException e) {
                System.err.println("Invalid time scaler: " + params.getRaw().get(0));
            }
        }
        
        stage.setTitle("Multi-threaded Figure Simulator");
        stage.setScene(scene);
        stage.show();
    }
}
