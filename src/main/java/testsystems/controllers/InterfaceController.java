package testsystems.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import testsystems.ode.input.CourseConfig;

public class InterfaceController {

    //shot parameters
    @FXML private TextField speedField;
    @FXML private TextField angleField;

    //status label
    @FXML private Label statusLabel;


    //states
    private CourseConfig courseConfig = new CourseConfig();
    private double savedSpeed = 0;
    private double savedAngle = 0;
    private boolean shotReady = false;


    @FXML
    public void initialize() {
        speedField.setText("2.0");
        angleField.setText("45");
        updateStatus("Enter speed and angle, then click Save.");
    }

    //save button
    @FXML
    private void handleSave() {
        try {
            double speed = Double.parseDouble(speedField.getText().trim());
            double angle = Double.parseDouble(angleField.getText().trim());
            
            //simple validation
            if (speed <= 0) {
                updateStatus("Error: Speed must be > 0");
                return;
            }
            if (speed > courseConfig.getMaxSpeed()) {
                updateStatus("Error: Speed cannot exceed " + courseConfig.getMaxSpeed() + " m/s");
                return;
            }

            savedSpeed = speed;
            savedAngle = angle;
            shotReady = true;

            updateStatus("Shot saved: " + speed + " m/s at " + angle + ". Click Shoot!");

        } catch (NumberFormatException e) {
            updateStatus("Error: Enter valid numbers.");
        }
    }

    //shoot button (converts speed + angle into vx, vy)
    @FXML
    private void handleShoot() {
        if (!shotReady) {
            updateStatus("Save your shot first!");
            return;
        }

        double angleRad = Math.toRadians(savedAngle);
        double vx = savedSpeed * Math.cos(angleRad);
        double vy = savedSpeed * Math.sin(angleRad);

        shotReady = false;
        updateStatus("Shot fired! vx=" + String.format("%.2f", vx)
                + ", vy=" + String.format("%.2f", vy));  //physics engine picks up vx, vy from here during integration
    }

    //reset button
    @FXML
    private void handleReset() {
        speedField.setText("2.0");
        angleField.setText("45");
        savedSpeed = 0;
        savedAngle = 0;
        shotReady = false;
        updateStatus("Reset. Enter speed and angle.");
    }

    //helpers
    private void updateStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }

    //getters
    public CourseConfig getCourseConfig() { return courseConfig; }
    public void setCourseConfig(CourseConfig config) { this.courseConfig = config; }
    public double getSavedSpeed() { return savedSpeed; }
    public double getSavedAngle() { return savedAngle; }

    //returns velocity components [vx, vy] for  physics engine
    public double[] getShotVelocity() {
        double angleRad = Math.toRadians(savedAngle);
        return new double[]{
            savedSpeed * Math.cos(angleRad),
            savedSpeed * Math.sin(angleRad)
        };
    }
}
