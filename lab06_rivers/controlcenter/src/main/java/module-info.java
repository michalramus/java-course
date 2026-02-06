module ovh.ramus.controlcenter {
    requires javafx.controls;
    requires javafx.fxml;
    requires ovh.ramus.common;
    requires static lombok;
    requires org.apache.logging.log4j;

    opens ovh.ramus.controlcenter to javafx.fxml;
    exports ovh.ramus.controlcenter;
}
