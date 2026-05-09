module com.example.demo2 {
    requires javafx.controls;
    requires javafx.fxml;

    opens controller to javafx.fxml;
    exports aplication;

}