module testsystems {
    requires javafx.controls;
    requires javafx.fxml;

    opens testsystems to javafx.fxml;
    opens testsystems.controllers to javafx.fxml;
    exports testsystems;
}
