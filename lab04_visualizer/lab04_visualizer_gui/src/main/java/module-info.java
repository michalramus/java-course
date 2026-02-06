module ovh.ramus.lab04_visualizer_gui {
    requires javafx.controls;
    requires javafx.fxml;
    requires lab04.visualizer.client;
    requires com.google.gson;
    requires java.net.http;
    requires static lombok;


    opens ovh.ramus.lab04_visualizer_gui to javafx.fxml;
    exports ovh.ramus.lab04_visualizer_gui;
}
