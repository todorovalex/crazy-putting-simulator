package testsystems.controllers;

import java.util.ArrayList;
import java.util.List;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import testsystems.ode.input.CourseConfig;
import testsystems.ode.physicsEngine.bots.HillClimbingBot;
import testsystems.ode.physicsEngine.bots.HybridBot;
import testsystems.ode.physicsEngine.bots.RuleBasedBot;
import testsystems.ode.physicsEngine.collision.Obstacle;
import testsystems.ode.physicsEngine.simulation.ShotInput;
import testsystems.ode.physicsEngine.simulation.ShotSimulator;
import testsystems.ode.physicsEngine.terrain.Terrain;

public class GameController {

    // FXML ELEMENTS
    @FXML private Canvas gameCanvas;
    @FXML private Slider speedSlider;
    @FXML private Slider angleSlider;
    @FXML private Label speedLabel;
    @FXML private Label angleLabel;
    @FXML private Label statusLabel;
    @FXML private Label shotCountLabel;

    // WORLD SIZE
    private static final double WORLD_WIDTH = 20.0;
    private static final double WORLD_HEIGHT = 20.0;

    // GAME DATA
    private Terrain terrain;
    private CourseConfig config;
    private double ballX;
    private double ballY;
    private int shots = 0;

    // ANIMATION
    private Timeline animation;

    // SETS UP THE GAME
    public void setup(Terrain terrain, CourseConfig config) {
        this.terrain = terrain;
        this.config = config;

        ballX = config.getStartX();
        ballY = config.getStartY();

        updateLabels();

        speedSlider.valueProperty().addListener((obs, oldValue, newValue) -> {
            updateLabels();
            drawGame();
        });

        angleSlider.valueProperty().addListener((obs, oldValue, newValue) -> {
            updateLabels();
            drawGame();
        });

        drawGame();
    }

    // SHOOTS THE BALL
    @FXML
    private void handleShoot() {
    stopAnimation();

    double speed = speedSlider.getValue();
    double angle = angleSlider.getValue();

    ShotInput shot = ShotInput.fromSpeedAndDirection(speed, angle);
    double[] initialState = shot.toInitialState(ballX, ballY);

    ShotSimulator simulator = new ShotSimulator(terrain, config.getKineticFriction(),
        config.getStaticFriction(), config.getTargetX(), config.getTargetY(), config.getTargetRadius(), config.getObstacles());

    ShotSimulator.SimulationResult result = simulator.simulate(initialState);
    shots++;
    updateLabels();
    statusLabel.setText("Shooting...");

    String finalMessage = getResultMessage(result);
    animateTrajectory(result.trajectory, finalMessage, result.result == ShotSimulator.Result.IN_WATER);
    }
    
    @FXML
    private void handlePlayBot() {
    ShotSimulator simulator = new ShotSimulator(terrain, config.getKineticFriction(),
        config.getStaticFriction(), config.getTargetX(), config.getTargetY(), config.getTargetRadius(), config.getObstacles());
    RuleBasedBot bot = new RuleBasedBot(simulator, ballX, ballY,
        config.getTargetX(), config.getTargetY());
    ShotInput bestShot = bot.tryShotsFindBest();
    
    if (bestShot == null) { statusLabel.setText("Bot couldn't find a shot."); return; }
    speedSlider.setValue(bestShot.getSpeed());
    double deg = bestShot.getDirectionDegrees();
    if (deg < 0) deg += 360;
    angleSlider.setValue(deg);
    executeShot(bestShot, "Bot: ");
    }

    @FXML
    private void handlePlayMLBot() {
    ShotSimulator simulator = new ShotSimulator(terrain, config.getKineticFriction(),
        config.getStaticFriction(), config.getTargetX(), config.getTargetY(), config.getTargetRadius(), config.getObstacles());
    HillClimbingBot mlBot = new HillClimbingBot(simulator, ballX, ballY, config.getTargetX(), config.getTargetY());
    //RaphtonNewton mlBot = new RaphtonNewton(simulator, ballX, ballY, config.getTargetX(), config.getTargetY());
    ShotInput bestShot = mlBot.findBestShot(ballX,ballY);

    speedSlider.setValue(bestShot.getSpeed());
    double deg = bestShot.getDirectionDegrees();
    if (deg < 0) deg += 360;
    angleSlider.setValue(deg);
    executeShot(bestShot, "ML Bot: ");
    }

    @FXML
    private void handlePlayHybridBot() {
        ShotSimulator simulator = new ShotSimulator(terrain, config.getKineticFriction(),
                config.getStaticFriction(), config.getTargetX(), config.getTargetY(), config.getTargetRadius(), config.getObstacles());
        HybridBot hybridBot = new HybridBot(simulator, ballX, ballY,
                config.getTargetX(), config.getTargetY());
        ShotInput bestShot = hybridBot.findBestShot(ballX, ballY);

        speedSlider.setValue(bestShot.getSpeed());
        double deg = bestShot.getDirectionDegrees();
        if (deg < 0) deg += 360;
        angleSlider.setValue(deg);
        executeShot(bestShot, "Hybrid Bot: ");
    }
    private void executeShot(ShotInput shot, String prefix) {
    stopAnimation();

    double[] initialState = shot.toInitialState(ballX, ballY);
    ShotSimulator simulator = new ShotSimulator(terrain, config.getKineticFriction(),
        config.getStaticFriction(), config.getTargetX(), config.getTargetY(), config.getTargetRadius(), config.getObstacles());
    ShotSimulator.SimulationResult result = simulator.simulate(initialState);
    shots++;
    updateLabels();
    statusLabel.setText(prefix + "Shooting...");

    String finalMessage;
    switch (result.result) {
        case IN_HOLE:  finalMessage = prefix + "IN THE HOLE!"; break;
        case IN_WATER: finalMessage = prefix + "Ball fell in water!"; break;
        case TIMEOUT:  finalMessage = prefix + "Ball timed out."; break;
        default:
            double[] fs = result.trajectory.get(result.trajectory.size() - 1);
            ballX = fs[0]; ballY = fs[1];
            finalMessage = String.format(prefix + "Stopped at (%.2f, %.2f)", ballX, ballY);
            break;
    }
    animateTrajectory(result.trajectory, finalMessage, result.result == ShotSimulator.Result.IN_WATER);
    }

    // RESETS THE GAME
    @FXML
    private void handleReset() {
        stopAnimation();

        ballX = config.getStartX();
        ballY = config.getStartY();
        shots = 0;

        speedSlider.setValue(2.0);
        angleSlider.setValue(45);

        updateLabels();
        statusLabel.setText("Reset. Adjust and shoot!");

        drawGame();
    }

    @FXML
    private void handleBack() {
        stopAnimation();
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/testsystems/puttingGameInterface/terrainInputInterface.fxml")
            );
            Scene scene = gameCanvas.getScene();
            scene.setRoot(loader.load());
            TerrainInputInterfaceController ctrl = loader.getController();
            ctrl.restoreState(config, terrain);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // DRAWS THE WHOLE GAME
    private void drawGame() {
    GraphicsContext gc = gameCanvas.getGraphicsContext2D();

    clearCanvas(gc);
    drawObstacles(gc);
    drawTarget(gc);
    drawBall(gc, ballX, ballY);
    drawArrow(gc);
    }

    // CLEARS THE CANVAS AND DRAWS BACKGROUND
    private void clearCanvas(GraphicsContext gc) {
        double w = gameCanvas.getWidth();
        double h = gameCanvas.getHeight();
        gc.clearRect(0, 0, w, h);
        for (int x = 0; x < w; x += 5) {
            for (int y = 0; y < h; y += 5) {
                double worldX = (x / w) * WORLD_WIDTH;
                double worldY = ((h - y) / h) * WORLD_HEIGHT;
                double height = terrain.height(worldX, worldY);
                gc.setFill(texturizedColor(getColorForHeight(height), x / 5, y / 5, height));
                gc.fillRect(x, y, 5, 5);
            }
        }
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

    // DRAWS THE AIMING ARROW
    private void drawArrow(GraphicsContext gc) {
        double speed = speedSlider.getValue();
        double angle = Math.toRadians(angleSlider.getValue());

        double startX = toScreenX(ballX);
        double startY = toScreenY(ballY);

        double length = (speed / 5.0) * 80;

        double endX = startX + length * Math.cos(angle);
        double endY = startY - length * Math.sin(angle);

        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeLine(startX, startY, endX, endY);

        double headLength = 10;
        double leftAngle = angle + Math.toRadians(150);
        double rightAngle = angle - Math.toRadians(150);

        gc.strokeLine(
            endX,
            endY,
            endX + headLength * Math.cos(leftAngle),
            endY - headLength * Math.sin(leftAngle)
        );

        gc.strokeLine(
            endX,
            endY,
            endX + headLength * Math.cos(rightAngle),
            endY - headLength * Math.sin(rightAngle)
        );
    }

    // DRAWS THE BALL
    private void drawBall(GraphicsContext gc, double x, double y) {
        double screenX = toScreenX(x);
        double screenY = toScreenY(y);

        gc.setFill(Color.RED);
        gc.fillOval(screenX - 6, screenY - 6, 12, 12);

        gc.setStroke(Color.DARKRED);
        gc.setLineWidth(1);
        gc.strokeOval(screenX - 6, screenY - 6, 12, 12);
    }

    // DRAWS THE TARGET
    private void drawTarget(GraphicsContext gc) {
        double screenX = toScreenX(config.getTargetX());
        double screenY = toScreenY(config.getTargetY());

        double radius = (config.getTargetRadius() / WORLD_WIDTH) * gameCanvas.getWidth();

        gc.setStroke(Color.BLUE);
        gc.setLineWidth(2);
        gc.strokeOval(screenX - radius, screenY - radius, radius * 2, radius * 2);

        gc.setFill(Color.BLUE);
        gc.fillOval(screenX - 3, screenY - 3, 6, 6);
    }

    // ANIMATES THE TRAJECTORY
    private void animateTrajectory(List<double[]> trajectory, String finalMessage, boolean waterPenalty) {
        if (trajectory == null || trajectory.isEmpty()) {
            statusLabel.setText(finalMessage);
            if (waterPenalty) { shots++; updateLabels(); }
            return;
        }

        int skip = Math.max(1, trajectory.size() / 300);

        List<double[]> frames = new ArrayList<>();

        for (int i = 0; i < trajectory.size(); i += skip) {
            frames.add(trajectory.get(i));
        }

        if (frames.get(frames.size() - 1) != trajectory.get(trajectory.size() - 1)) {
            frames.add(trajectory.get(trajectory.size() - 1));
        }

        animation = new Timeline();
        animation.setCycleCount(1);

        for (int i = 0; i < frames.size(); i++) {
            final int frameIndex = i;
            final int trailEnd = Math.min((frameIndex + 1) * skip, trajectory.size());

            KeyFrame frame = new KeyFrame(Duration.millis(i * 16), event -> {
                drawAnimationFrame(trajectory, trailEnd, frames.get(frameIndex));
            });

            animation.getKeyFrames().add(frame);
        }

        KeyFrame finalFrame = new KeyFrame(Duration.millis(frames.size() * 16), event -> {
            double[] lastPosition = trajectory.get(trajectory.size() - 1);
            drawAnimationFrame(trajectory, trajectory.size(), lastPosition);
            statusLabel.setText(finalMessage);
            if (waterPenalty) { shots++; updateLabels(); }
        });

        animation.getKeyFrames().add(finalFrame);
        animation.play();
    }

    // DRAWS ONE ANIMATION FRAME
    private void drawAnimationFrame(List<double[]> trajectory, int trailEnd, double[] currentPosition) {
        GraphicsContext gc = gameCanvas.getGraphicsContext2D();

        clearCanvas(gc);
        drawObstacles(gc);
        drawTarget(gc);
        drawTrajectory(gc, trajectory, trailEnd);
        drawBall(gc, currentPosition[0], currentPosition[1]);
    }

    private void drawObstacles(GraphicsContext gc) {
    for (Obstacle obstacle : config.getObstacles()) {
        drawObstacle(gc, obstacle);
    }
   }

    private void drawObstacle(GraphicsContext gc, Obstacle obstacle) {
    double x = toScreenX(obstacle.getCenterX());
    double y = toScreenY(obstacle.getCenterY());

    double w = (obstacle.getWidth() / WORLD_WIDTH) * gameCanvas.getWidth();
    double h = (obstacle.getHeight() / WORLD_HEIGHT) * gameCanvas.getHeight();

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

    // DRAWS THE YELLOW TRAJECTORY LINE
    private void drawTrajectory(GraphicsContext gc, List<double[]> trajectory, int trailEnd) {
        if (trailEnd <= 1) {
            return;
        }

        gc.setStroke(Color.YELLOW);
        gc.setLineWidth(2);
        gc.beginPath();

        double[] first = trajectory.get(0);
        gc.moveTo(toScreenX(first[0]), toScreenY(first[1]));

        for (int i = 1; i < trailEnd && i < trajectory.size(); i++) {
            double[] point = trajectory.get(i);
            gc.lineTo(toScreenX(point[0]), toScreenY(point[1]));
        }

        gc.stroke();
    }

    // RETURNS THE RESULT MESSAGE
    private String getResultMessage(ShotSimulator.SimulationResult result) {
        switch (result.result) {
            case IN_HOLE:
                return "IN THE HOLE!";

            case IN_WATER:
                return "Ball fell in water! +1 penalty.";

            case TIMEOUT:
                return "Ball timed out.";

            case STOPPED:
            default:
                double[] finalState = result.trajectory.get(result.trajectory.size() - 1);
                ballX = finalState[0];
                ballY = finalState[1];
                return String.format("Ball stopped at (%.2f, %.2f)", ballX, ballY);
        }
    }

    // STOPS THE CURRENT ANIMATION
    private void stopAnimation() {
        if (animation != null) {
            animation.stop();
        }
    }

    // UPDATES LABELS
    private void updateLabels() {
        speedLabel.setText(String.format("%.2f", speedSlider.getValue()));
        angleLabel.setText(String.format("%.0f", angleSlider.getValue()));
        shotCountLabel.setText("Shots: " + shots);
    }

    // CONVERTS WORLD X TO SCREEN X
    private double toScreenX(double x) {
        return (x / WORLD_WIDTH) * gameCanvas.getWidth();
    }

    // CONVERTS WORLD Y TO SCREEN Y
    private double toScreenY(double y) {
        return gameCanvas.getHeight() - (y / WORLD_HEIGHT) * gameCanvas.getHeight();
    }
}