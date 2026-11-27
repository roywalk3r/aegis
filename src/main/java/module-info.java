module com.groupeight.aegisfx {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.groupeight.aegisfx to javafx.fxml;
    exports com.groupeight.aegisfx;
}