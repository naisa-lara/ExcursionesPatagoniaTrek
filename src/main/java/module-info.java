module org.example.excursionespatagoniatrek {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.excursionespatagoniatrek to javafx.fxml;
    exports org.example.excursionespatagoniatrek;
}