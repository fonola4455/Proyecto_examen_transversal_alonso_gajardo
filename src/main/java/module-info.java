module com.example.proyecto_examen_transversal_alonso_gajardo {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.proyecto_examen_transversal_alonso_gajardo to javafx.fxml;
    exports com.example.proyecto_examen_transversal_alonso_gajardo;
}