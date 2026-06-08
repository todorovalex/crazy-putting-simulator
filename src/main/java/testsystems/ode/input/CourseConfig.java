package testsystems.ode.input;

import java.util.ArrayList;
import java.util.List;

import testsystems.ode.physicsEngine.collision.Obstacle;

public class CourseConfig {

    //height profile
    private String heightFunctionName;

    //friction coefficients
    private double kineticFriction;
    private double staticFriction;

    //start position
    private double startX;
    private double startY;

    //target position and radius
    private double targetX;
    private double targetY;
    private double targetRadius;

    //course dimensions (in meters)
    private double courseWidth = 20.0;
    private double courseHeight = 20.0;

    //max speed allowed
    private double maxSpeed = 5.0;

    //obstacles: each one is {x, y, radius, type} where type 0=tree, 1=sand pit
    private List<Obstacle> obstacles = new ArrayList<>();


    //default constructor (values from the project manual test course)
    public CourseConfig() {
        this.heightFunctionName = "flat";
        this.kineticFriction = 0.08;
        this.staticFriction = 0.2;
        this.startX = 7.0;
        this.startY = 8.0;
        this.targetX = 14.0;
        this.targetY = 1.0;
        this.targetRadius = 0.1;
    }

    //obstacle management
    public void addWall(double centerX, double centerY, double width, double height) {
    obstacles.add(new Obstacle(Obstacle.Type.Wall, centerX, centerY, width, height));
    }

    public void addWater(double centerX, double centerY, double width, double height) {
    obstacles.add(new Obstacle(Obstacle.Type.Water, centerX, centerY, width, height));
    }

    public void addSand(double centerX, double centerY, double width, double height, double muK, double muS) {
    obstacles.add(new Obstacle(centerX, centerY, width, height, muK, muS));
    }       

    public void clearObstacles() {
        obstacles.clear();
    }

    //predefined height functions 
    public static String[] getAvailableFunctions() {
        return new String[]{"flat"}; //add functions here 
    }

    //getters and setters
    public String getHeightFunctionName() { return heightFunctionName; }
    public void setHeightFunctionName(String v) { this.heightFunctionName = v; }

    public double getKineticFriction() { return kineticFriction; }
    public void setKineticFriction(double v) { this.kineticFriction = v; }

    public double getStaticFriction() { return staticFriction; }
    public void setStaticFriction(double v) { this.staticFriction = v; }

    public double getStartX() { return startX; }
    public void setStartX(double v) { this.startX = v; }

    public double getStartY() { return startY; }
    public void setStartY(double v) { this.startY = v; }

    public double getTargetX() { return targetX; }
    public void setTargetX(double v) { this.targetX = v; }

    public double getTargetY() { return targetY; }
    public void setTargetY(double v) { this.targetY = v; }

    public double getTargetRadius() { return targetRadius; }
    public void setTargetRadius(double v) { this.targetRadius = v; }

    public double getCourseWidth() { return courseWidth; }
    public double getCourseHeight() { return courseHeight; }

    public double getMaxSpeed() { return maxSpeed; }

    public List<Obstacle> getObstacles() { return obstacles; }
}
