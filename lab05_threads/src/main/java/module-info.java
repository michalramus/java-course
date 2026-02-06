module ovh.ramus.lab05_threads {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;

    opens ovh.ramus.lab05_threads to javafx.fxml;
    opens ovh.ramus.lab05_threads.board to javafx.fxml;
    opens ovh.ramus.lab05_threads.figures to javafx.fxml;
    
    exports ovh.ramus.lab05_threads;
    exports ovh.ramus.lab05_threads.board;
    exports ovh.ramus.lab05_threads.figures;
}
