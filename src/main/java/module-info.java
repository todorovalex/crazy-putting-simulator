module testsystems {
    requires javafx.controls;
    requires javafx.fxml;

    opens testsystems to javafx.fxml;
    exports testsystems;
}
