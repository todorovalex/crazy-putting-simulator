package testsystems.controllers;

import java.util.Random;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import testsystems.ode.input.CourseConfig;

public class TerrainController {

    //course parameters
    @FXML private ComboBox<String> heightFunctionCombo; //height function dropdown for functions defined in CourseConfig
    @FXML private TextField kineticFrictionField;
    @FXML private TextField staticFrictionField;

    //position parameters
    @FXML private TextField startXField;
    @FXML private TextField startYField;
    @FXML private TextField targetXField;
    @FXML private TextField targetYField;
    @FXML private TextField targetRadiusField;

    //sand pit size
    @FXML private TextField sandPitRadiusField;

    //terrain canvas
    @FXML private Canvas terrainCanvas;

    //status label
    @FXML private Label statusLabel;

    
    //states
    private CourseConfig courseConfig = new CourseConfig();
    private Random random = new Random();

    //placement states
    private boolean placingTrees = false;
    private boolean placingSandPits = false;


    @FXML
    public void initialize() {
        //populate height function dropdown
        for (String name : CourseConfig.getAvailableFunctions()) {
            heightFunctionCombo.getItems().add(name);
        }
        heightFunctionCombo.setValue("flat");

        //default values from manual project
        kineticFrictionField.setText("0.08");
        staticFrictionField.setText("0.2");
        startXField.setText("7.0");
        startYField.setText("8.0");
        targetXField.setText("14.0");
        targetYField.setText("1.0");
        targetRadiusField.setText("0.1");
        sandPitRadiusField.setText("1.0");

        //canvas click handler
        if (terrainCanvas != null) {
            terrainCanvas.setOnMouseClicked(this::handleCanvasClick);
        }

        updateStatus("Fill in parameters and click Preview.");
    }

    @FXML
    private void handlePreview() {
        try {
            double muK = Double.parseDouble(kineticFrictionField.getText().trim());
            double muS = Double.parseDouble(staticFrictionField.getText().trim());

            if (muK <= 0 || muS <= 0 || muS <= muK) {
                updateStatus("Error: Need 0 < muK < muS");
                return;
            }

            double sx = Double.parseDouble(startXField.getText().trim());
            double sy = Double.parseDouble(startYField.getText().trim());
            double tx = Double.parseDouble(targetXField.getText().trim());
            double ty = Double.parseDouble(targetYField.getText().trim());
            double tr = Double.parseDouble(targetRadiusField.getText().trim());

            if (tr <= 0) {
                updateStatus("Error: Target radius must be > 0");
                return;
            }

            // Save to config
            courseConfig.setHeightFunctionName(heightFunctionCombo.getValue());
            courseConfig.setKineticFriction(muK);
            courseConfig.setStaticFriction(muS);
            courseConfig.setStartX(sx);
            courseConfig.setStartY(sy);
            courseConfig.setTargetX(tx);
            courseConfig.setTargetY(ty);
            courseConfig.setTargetRadius(tr);

            updateStatus("Parameters saved. You can now place obstacles or click Play.");
          
        } catch (NumberFormatException e) {
            updateStatus("Error: Invalid number in one or more of the fields."); //simple validation, must be changed (david)
        }
    }

    //trees placement
    @FXML
    private void handlePlaceTrees() {
        placingTrees = true;
        placingSandPits = false;
        updateStatus("Click on the terrain to place trees. Click 'Save Trees' when done.");
    }

    @FXML
    private void handleSaveTrees() {
        placingTrees = false;
        updateStatus("Trees saved.");
    }

    //sand pits obstacles 
    @FXML
    private void handlePlaceSandPits() {
        placingSandPits = true;
        placingTrees = false;
        updateStatus("Click on the terrain to place sand pits. Click 'Save Sand Pits' when done.");
    }

    
    @FXML
    private void handleSaveSandPits() {
        placingSandPits = false;
        updateStatus("Sand pits saved. Click Play to start!");
    }

    //play button
    @FXML
    private void handlePlay() {
        System.out.println("Play pressed. Course config ready.");
        updateStatus("Starting game...");
    }


    //reset button in case we want to start over
    @FXML
    private void handleReset() {
        courseConfig = new CourseConfig();
        placingTrees = false;
        placingSandPits = false;

        heightFunctionCombo.setValue("flat");
        kineticFrictionField.setText("0.08");
        staticFrictionField.setText("0.2");
        startXField.setText("7.0");
        startYField.setText("8.0");
        targetXField.setText("14.0");
        targetYField.setText("1.0");
        targetRadiusField.setText("0.1");
        sandPitRadiusField.setText("1.0");

        updateStatus("Reset to defaults.");
        System.out.println("Terrain editor reset.");
    }


    //terrain click handler
    private void handleCanvasClick(MouseEvent event) {
        if (!placingTrees && !placingSandPits) {
            return;
        }
        
        //terrain size
        double canvasW = terrainCanvas.getWidth();
        double canvasH = terrainCanvas.getHeight();

        double courseX = (event.getX() / canvasW) * courseConfig.getCourseWidth();
        double courseY = (event.getY() / canvasH) * courseConfig.getCourseHeight();


        //random radius (0.2-0.8) 
        if (placingTrees) {
        
            double radius = 0.2 + random.nextDouble() * 0.6;
            courseConfig.addTree(courseX, courseY, radius);
            System.out.println("Tree added at (" + String.format("%.2f", courseX)
                    + ", " + String.format("%.2f", courseY) + ") r=" + String.format("%.2f", radius));
            updateStatus("Tree placed.");

        } else if (placingSandPits) {
            double radius = 1.0;
            try {
                radius = Double.parseDouble(sandPitRadiusField.getText().trim());
                if (radius <= 0) radius = 1.0;
            } catch (NumberFormatException e) {
                radius = 1.0;
            }
            courseConfig.addSandPit(courseX, courseY, radius);
            System.out.println("Sand pit added at (" + String.format("%.2f", courseX)
                    + ", " + String.format("%.2f", courseY) + ") r=" + radius);
            updateStatus("Sand pit placed.");
        }
    }

    //helpers
    private void updateStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }

    //getters
    public CourseConfig getCourseConfig() {
        return courseConfig;
    }
}
