module com.example.proyecto_examen_transversal_alonso_gajardo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.proyecto_examen_transversal_alonso_gajardo to javafx.fxml;
    opens com.example.proyecto_examen_transversal_alonso_gajardo.controller to javafx.fxml;
    opens com.example.proyecto_examen_transversal_alonso_gajardo.model to javafx.base;

    exports com.example.proyecto_examen_transversal_alonso_gajardo;
}
