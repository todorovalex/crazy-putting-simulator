package testsystems.controllers;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import testsystems.ode.input.CourseConfig;
import testsystems.ode.physicsEngine.PredefinedTerrain;
import testsystems.ode.physicsEngine.Terrain;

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

    private Terrain currentTerrain;
    private CourseConfig courseConfig = new CourseConfig();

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

        // 1. Calculate the bounding box for the viewport
        double bX = courseConfig.getStartX();
        double bY = courseConfig.getStartY();
        double tX = courseConfig.getTargetX();
        double tY = courseConfig.getTargetY();
        double tR = courseConfig.getTargetRadius();

        double minX = Math.min(bX, tX - tR);
        double maxX = Math.max(bX, tX + tR);
        double minY = Math.min(bY, tY - tR);
        double maxY = Math.max(bY, tY + tR);

        double worldWidth = maxX - minX;
        double worldHeight = maxY - minY;

        // Ensure the viewport isn't zero-sized for identical points
        if (worldWidth < 0.1) worldWidth = 1.0;
        if (worldHeight < 0.1) worldHeight = 1.0;

        // Add 15% padding
        double padX = worldWidth * 0.15;
        double padY = worldHeight * 0.15;

        double vMinX = minX - padX;
        double vMaxX = maxX + padX;
        double vMinY = minY - padY;
        double vMaxY = maxY + padY;

        double vWidth = vMaxX - vMinX;
        double vHeight = vMaxY - vMinY;

        // 2. Render Heightmap
        WritableImage image = new WritableImage((int) cw, (int) ch);
        PixelWriter pw = image.getPixelWriter();

        for (int x = 0; x < (int) cw; x++) {
            for (int y = 0; y < (int) ch; y++) {
                double worldX = vMinX + (x / cw) * vWidth;
                double worldY = vMinY + (y / ch) * vHeight;
                double h = currentTerrain.height(worldX, worldY);

                
                Color color = getColorForHeight(h);
                int r = (int) (color.getRed() * 255);
                int g = (int) (color.getGreen() * 255);
                int b = (int) (color.getBlue() * 255);

                pw.setColor(x, y, Color.rgb(r, g, b));
                
                
            }
        }

        GraphicsContext gc = terrainCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, cw, ch);
        gc.drawImage(image, 0, 0);
        
        // 3. Draw Overlays using the same viewport mapping
        drawOverlays(gc, cw, ch, vMinX, vMinY, vWidth, vHeight);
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

        // 0 → 3 : Light green (144,238,144) → Medium green (34,139,34)
        if (hNorm < 3) {
            double t = hNorm / 3.0;

            int r = (int) ((1 - t) * 144 + t * 34);
            int g = (int) ((1 - t) * 238 + t * 139);
            int b = (int) ((1 - t) * 144 + t * 34);

            return Color.rgb(r, g, b);
        }

        // 3 → 6 : Medium green -> Yellow
        if (hNorm < 6) {
            double t = (hNorm - 3) / 3.0;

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

    private void drawOverlays(GraphicsContext gc, double cw, double ch, double vMinX, double vMinY, double vW, double vH) {
        // Ball position (Red Circle)
        double bx = ((courseConfig.getStartX() - vMinX) / vW) * cw;
        double by = ((courseConfig.getStartY() - vMinY) / vH) * ch;
        gc.setFill(Color.RED);
        gc.fillOval(bx - 5, by - 5, 10, 10);

        // Target Center (Blue Dot) and Radius (Blue Circle)
        double tx = ((courseConfig.getTargetX() - vMinX) / vW) * cw;
        double ty = ((courseConfig.getTargetY() - vMinY) / vH) * ch;
        double tr = (courseConfig.getTargetRadius() / vW) * cw;

        gc.setStroke(Color.BLUE);
        gc.setLineWidth(2);
        gc.strokeOval(tx - tr, ty - tr, tr * 2, tr * 2);
        
        gc.setFill(Color.BLUE);
        gc.fillOval(tx - 3, ty - 3, 6, 6);
    }
}
