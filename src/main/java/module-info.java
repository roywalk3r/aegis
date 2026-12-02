module com.groupeight.aegis {
    requires javafx.base;
    requires javafx.graphics;
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;
    requires mysql.connector.j;
    requires io.github.cdimascio.dotenv.java;


    opens com.groupeight.aegis to javafx.fxml;
    exports com.groupeight.aegis;
    exports com.groupeight.aegis.model;
    opens com.groupeight.aegis.model to javafx.fxml;
    exports com.groupeight.aegis.controller;
    opens com.groupeight.aegis.controller to javafx.fxml;
}
