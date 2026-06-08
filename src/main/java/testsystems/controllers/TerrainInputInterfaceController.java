package testsystems.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import testsystems.ode.input.CourseConfig;
import testsystems.ode.input.PredefinedCourse;
import testsystems.ode.physicsEngine.collision.Obstacle;
import testsystems.ode.physicsEngine.terrain.PredefinedTerrain;
import testsystems.ode.physicsEngine.terrain.Terrain;

public class TerrainInputInterfaceController {

    @FXML private Canvas terrainCanvas;
    @FXML private ComboBox<String> heightFunctionCombo;
    @FXML private Slider ballPositionSliderX;
    @FXML private Slider ballPositionSliderY;
    @FXML private Slider targetPositionSliderX;
    @FXML private Slider targetPositionSliderY;
    @FXML private Slider targetRadiusSlider;
    @FXML private Label ballPositionLabelX;
    @FXML private Label ballPositionLabelY;
    @FXML private Label targetPositionLabelX;
    @FXML private Label targetPositionLabelY;
    @FXML private Label targetRadiusLabel;
    @FXML private ComboBox<String> obstacleTypeCombo;
    @FXML private Slider obstacleXSlider;
    @FXML private Slider obstacleYSlider;
    @FXML private Slider obstacleWidthSlider;
    @FXML private Slider obstacleHeightSlider;
    @FXML private Label obstacleXLabel;
    @FXML private Label obstacleYLabel;
    @FXML private Label obstacleWidthLabel;
    @FXML private Label obstacleHeightLabel;

    private Terrain currentTerrain;
    private CourseConfig courseConfig = new CourseConfig();
    private boolean suppressPreview = false;

    @FXML
    private void initialize() {
        // Set up slider values from defaults
        ballPositionSliderX.setValue(courseConfig.getStartX());
        ballPositionSliderY.setValue(courseConfig.getStartY());
        targetPositionSliderX.setValue(courseConfig.getTargetX());
        targetPositionSliderY.setValue(courseConfig.getTargetY());
        targetRadiusSlider.setValue(courseConfig.getTargetRadius());

        // Update labels when sliders change
        ballPositionSliderX.valueProperty().addListener((obs, old, nw) -> {
            ballPositionLabelX.setText(String.format("%.2f", nw.doubleValue()));
            handlePreview();
        });
        ballPositionSliderY.valueProperty().addListener((obs, old, nw) -> {
            ballPositionLabelY.setText(String.format("%.2f", nw.doubleValue()));
            handlePreview();
        });
        targetPositionSliderX.valueProperty().addListener((obs, old, nw) -> {
            targetPositionLabelX.setText(String.format("%.2f", nw.doubleValue()));
            handlePreview();
        });
        targetPositionSliderY.valueProperty().addListener((obs, old, nw) -> {
            targetPositionLabelY.setText(String.format("%.2f", nw.doubleValue()));
            handlePreview();
        });
        targetRadiusSlider.valueProperty().addListener((obs, old, nw) -> {
            targetRadiusLabel.setText(String.format("%.2f", nw.doubleValue()));
            handlePreview();
        });

        obstacleTypeCombo.setValue("Wall");

        obstacleXSlider.valueProperty().addListener((obs, old, nw) -> { 
            obstacleXLabel.setText(String.format("%.2f", nw.doubleValue()));
            renderTerrain();
        });

        obstacleYSlider.valueProperty().addListener((obs, old, nw) -> {
            obstacleYLabel.setText(String.format("%.2f", nw.doubleValue()));
            renderTerrain();
        });

        obstacleWidthSlider.valueProperty().addListener((obs, old, nw) -> {
            obstacleWidthLabel.setText(String.format("%.2f", nw.doubleValue()));
            renderTerrain();
        });

        obstacleHeightSlider.valueProperty().addListener((obs, old, nw) -> {
            obstacleHeightLabel.setText(String.format("%.2f", nw.doubleValue()));
            renderTerrain();
        });

        obstacleTypeCombo.valueProperty().addListener((obs, old, nw) -> {
        renderTerrain();
        });

        courseConfig.clearObstacles();
        addBorderWalls();

        heightFunctionCombo.setValue("Flat");
        updateTerrain();
        handlePreview();

     }

    @FXML
    private void handleTerrainTypeChange() {
        updateTerrain();
        renderTerrain();
    }

    @FXML
    private void handlePreview() {
        if (suppressPreview) return;
        try {
            courseConfig.setStartX(ballPositionSliderX.getValue());
            courseConfig.setStartY(ballPositionSliderY.getValue());
            courseConfig.setTargetX(targetPositionSliderX.getValue());
            courseConfig.setTargetY(targetPositionSliderY.getValue());
            courseConfig.setTargetRadius(targetRadiusSlider.getValue());
            
            renderTerrain();
        } catch (NumberFormatException e) {
            // Ignore parsing errors
        }
    }

   @FXML
    private void handlePlay() {
    try {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/testsystems/puttingGameInterface/gameInterface.fxml")
        );
        Scene scene = terrainCanvas.getScene();
        scene.setRoot(loader.load());

        GameController gameController = loader.getController();
        gameController.setup(currentTerrain, courseConfig);
    } catch (Exception e) {
        e.printStackTrace();
    }
    }

    @FXML
    private void handleCanvasClick(MouseEvent event) {
        double courseW = courseConfig.getCourseWidth();
        double courseH = courseConfig.getCourseHeight();
        double worldX = (event.getX() / terrainCanvas.getWidth()) * courseW;
        double worldY = (event.getY() / terrainCanvas.getHeight()) * courseH;
        
        double height = currentTerrain.height(worldX, worldY);
        System.out.println(String.format("Height at (%.2f, %.2f): %.2f", worldX, worldY, height));
    }

    private void updateTerrain() {
            String selectedType = heightFunctionCombo.getValue();
            if (selectedType == null) {
                    selectedType = "Flat"; // Fallback default
                }        
            switch (selectedType) {
            case "Hill":
                currentTerrain = PredefinedTerrain.fromName("hill");
                break;
            case "Valley":
                currentTerrain = PredefinedTerrain.fromName("valley");
                break;
            case "phase2test":
                currentTerrain = PredefinedTerrain.fromName("phase2test");
                break;
            case "gentleSlope":
                currentTerrain = PredefinedTerrain.fromName("gentle_slope");
                break;
            case "golf_course":
                currentTerrain = PredefinedTerrain.fromName("golf_course");
                break;
            default:
                currentTerrain = PredefinedTerrain.fromName("flat");
        }
    }

    private void renderTerrain() {
    if (currentTerrain == null) return;

        double cw = terrainCanvas.getWidth();
        double ch = terrainCanvas.getHeight();

        GraphicsContext gc = terrainCanvas.getGraphicsContext2D();

        gc.clearRect(0, 0, cw, ch);

        // TERRAIN
        int gridSize = 5;
        for (int x = 0; x < cw; x += gridSize) {
            for (int y = 0; y < ch; y += gridSize) {
                double worldX = (x / cw) * courseConfig.getCourseWidth();
                double worldY = ((ch - y) / ch) * courseConfig.getCourseHeight();
                double height = currentTerrain.height(worldX, worldY);
                gc.setFill(texturizedColor(getColorForHeight(height), x / gridSize, y / gridSize, height));
                gc.fillRect(x, y, gridSize, gridSize);
            }
        }
        // OVERLAYS

   drawObstacles(gc);
   drawPreviewObstacle(gc);
       drawOverlays(gc);
       }

   private void drawObstacles(GraphicsContext gc) {
    for (Obstacle obstacle : courseConfig.getObstacles()) {
        drawObstacle(gc, obstacle);
    }
    }

    private void drawObstacle(GraphicsContext gc, Obstacle obstacle) {
    double x = toScreenX(obstacle.getCenterX());
    double y = toScreenY(obstacle.getCenterY());

    double w = (obstacle.getWidth() / courseConfig.getCourseWidth()) * terrainCanvas.getWidth();
    double h = (obstacle.getHeight() / courseConfig.getCourseHeight()) * terrainCanvas.getHeight();

   if (obstacle.getType() == Obstacle.Type.Wall) {
    gc.setFill(Color.rgb(105, 61, 16));
    } else if (obstacle.getType() == Obstacle.Type.Water) {
    gc.setFill(Color.rgb(0, 191, 255));
    } else {
    gc.setFill(Color.rgb(222, 189, 41));
    }
    gc.fillRect(x - w / 2, y - h / 2, w, h);

    gc.setStroke(Color.BLACK);
    gc.setLineWidth(1);
    gc.strokeRect(x - w / 2, y - h / 2, w, h);
    }

    private void drawPreviewObstacle(GraphicsContext gc) {
    if (obstacleTypeCombo == null || obstacleTypeCombo.getValue() == null) {
        return;
    }

    double x = toScreenX(obstacleXSlider.getValue());
    double y = toScreenY(obstacleYSlider.getValue());

    double w = (obstacleWidthSlider.getValue() / courseConfig.getCourseWidth()) * terrainCanvas.getWidth();
    double h = (obstacleHeightSlider.getValue() / courseConfig.getCourseHeight()) * terrainCanvas.getHeight();

    String type = obstacleTypeCombo.getValue();

    if (type.equals("Wall")) {
        gc.setFill(Color.rgb(80, 80, 80, 0.4));
    } else if (type.equals("Water")) {
        gc.setFill(Color.rgb(0, 191, 255, 0.4));
    } else {
        gc.setFill(Color.rgb(244, 164, 96, 0.4));
    }

    gc.fillRect(x - w / 2, y - h / 2, w, h);

    gc.setStroke(Color.BLACK);
    gc.setLineWidth(2);
    gc.strokeRect(x - w / 2, y - h / 2, w, h);
    }

    @FXML
    private void handleAddObstacle() {
    String type = obstacleTypeCombo.getValue();

    double x = obstacleXSlider.getValue();
    double y = obstacleYSlider.getValue();
    double width = obstacleWidthSlider.getValue();
    double height = obstacleHeightSlider.getValue();

    if (type == null) {
        return;
    }

    switch (type) {
        case "Wall":
            courseConfig.addWall(x, y, width, height);
            break;
        case "Water":
            courseConfig.addWater(x, y, width, height);
            break;
        case "Sand":
            courseConfig.addSand(x, y, width, height, 0.20, 0.30);
            break;
    }

    renderTerrain();
    }

    @FXML
    private void handleRandomMap() {
        String selected = heightFunctionCombo.getValue();
        String[] pool = "Hill".equals(selected)
                ? PredefinedCourse.getHillyCourses()
                : PredefinedCourse.getFlatCourses();

        String courseName = pool[(int)(Math.random() * pool.length)];

        CourseConfig loaded = PredefinedCourse.load(courseName);
        if (loaded == null) return;

        courseConfig = loaded;

        // Set combo to a valid display value, then override terrain precisely
        String fn = loaded.getHeightFunctionName().toLowerCase();
        heightFunctionCombo.setValue(fn.contains("hill") ? "Hill" : "Flat");
        currentTerrain = PredefinedTerrain.fromName(loaded.getHeightFunctionName());

        suppressPreview = true;
        ballPositionSliderX.setValue(loaded.getStartX());
        ballPositionSliderY.setValue(loaded.getStartY());
        targetPositionSliderX.setValue(loaded.getTargetX());
        targetPositionSliderY.setValue(loaded.getTargetY());
        targetRadiusSlider.setValue(loaded.getTargetRadius());
        suppressPreview = false;

        renderTerrain();
    }

    @FXML
    private void handleClearObstacles() {
        courseConfig.clearObstacles();
        addBorderWalls();
        renderTerrain();
    }

    public void restoreState(CourseConfig config, Terrain terrain) {
        this.courseConfig = config;
        this.currentTerrain = terrain;
        suppressPreview = true;
        String fn = config.getHeightFunctionName().toLowerCase();
        heightFunctionCombo.setValue(fn.contains("hill") ? "Hill" : "Flat");
        ballPositionSliderX.setValue(config.getStartX());
        ballPositionSliderY.setValue(config.getStartY());
        targetPositionSliderX.setValue(config.getTargetX());
        targetPositionSliderY.setValue(config.getTargetY());
        targetRadiusSlider.setValue(config.getTargetRadius());
        suppressPreview = false;
        renderTerrain();
    }

    public Color getColorForHeight(double h) {
        // Clamp height to [-10, 10]

        if (Double.isNaN(h) || Double.isInfinite(h) || h < -10 || h > 10) {
            return Color.GRAY; // Invalid height
        }


        double hNorm = Math.max(-10, Math.min(10, h));


        // negative heights water
        if (hNorm < 0) {
            // Normalize [-10, 0] → [1, 0]
            double t = -hNorm / 10.0;

            // Sky blue (135,206,235) → Deep blue (0,0,139)
            int r = (int) ((1 - t) * 135 + t * 0);
            int g = (int) ((1 - t) * 206 + t * 0);
            int b = (int) ((1 - t) * 235 + t * 139);

            return Color.rgb(r, g, b);
        }

        //positive heights land

        // 0 → 0.7 : Light green (144,238,144) → Medium green (34,139,34)
        if (hNorm < 0.7) {
            double t = hNorm / 0.7;

            int r = (int) ((1 - t) * 144 + t * 34);
            int g = (int) ((1 - t) * 238 + t * 139);
            int b = (int) ((1 - t) * 144 + t * 34);

            return Color.rgb(r, g, b);
        }

        // 0.7 → 6 : Medium green -> Yellow
        if (hNorm < 6) {
            double t = (hNorm - 0.7) / 5.3;

            int r = (int) ((1 - t) * 34 + t * 255);
            int g = (int) ((1 - t) * 139 + t * 255);
            int b = (int) ((1 - t) * 34 + t * 0);

            return Color.rgb(r, g, b);
        }

        // 6 → 8 : Yellow -> Brown
        if (hNorm < 8) {
            double t = (hNorm - 6) / 2.0;

            int r = (int) ((1 - t) * 255 + t * 139);
            int g = (int) ((1 - t) * 255 + t * 69);
            int b = (int) ((1 - t) * 0 + t * 19);

            return Color.rgb(r, g, b);
        }

        // 8 -> 10 : Brown -> White (mountain peaks)
        double t = (hNorm - 8) / 2.0;

        int r = (int) ((1 - t) * 139 + t * 255);
        int g = (int) ((1 - t) * 69 + t * 255);
        int b = (int) ((1 - t) * 19 + t * 255);

        return Color.rgb(r, g, b);
    }

   private void drawOverlays(GraphicsContext gc) {
    // BALL
    double bx = toScreenX(courseConfig.getStartX());
    double by = toScreenY(courseConfig.getStartY());

    gc.setFill(Color.RED);
    gc.fillOval(bx - 6, by - 6, 12, 12);

    // TARGET
    double tx = toScreenX(courseConfig.getTargetX());
    double ty = toScreenY(courseConfig.getTargetY());
    double tr = (courseConfig.getTargetRadius() / courseConfig.getCourseWidth()) * terrainCanvas.getWidth();

    gc.setStroke(Color.BLUE);
    gc.setLineWidth(2);
    gc.strokeOval(tx - tr, ty - tr, tr * 2, tr * 2);

    gc.setFill(Color.BLUE);
    gc.fillOval(tx - 3, ty - 3, 6, 6);
    }

    private double toScreenX(double x) {
    return (x / courseConfig.getCourseWidth()) * terrainCanvas.getWidth();
    }

    private double toScreenY(double y) {
    return terrainCanvas.getHeight() - (y / courseConfig.getCourseHeight()) * terrainCanvas.getHeight();
    }

    private void addBorderWalls() {
    double thickness = 0.4;
    courseConfig.addWall(10.0, 0.0, 20.0, thickness);
    courseConfig.addWall(10.0, 20.0, 20.0, thickness);
    courseConfig.addWall(0.0, 10.0, thickness, 20.0);
    courseConfig.addWall(20.0, 10.0, thickness, 20.0);
    }

    private Color texturizedColor(Color base, int gx, int gy, double height) {
        if (height < 0) return base;
        double wave = Math.sin(gx * 0.63 + gy * 0.41) * 5.0
                    + Math.sin(gx * 1.31 - gy * 0.97) * 3.5;
        int n = ((gx * 374761) ^ (gy * 6857)) & 0xFF;
        double grain = ((n & 0x0F) - 7) * 0.4;
        double v = wave + grain;
        return Color.rgb(
            clamp255(base.getRed()   * 255 + v * 0.3),
            clamp255(base.getGreen() * 255 + v * 0.9),
            clamp255(base.getBlue()  * 255 + v * 0.2)
        );
    }

    private int clamp255(double v) {
        return (int) Math.max(0, Math.min(255, v));
    }
    }
