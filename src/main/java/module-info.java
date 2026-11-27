module com.groupeight.aegis {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.groupeight.aegis to javafx.fxml;
    exports com.groupeight.aegis;
}