package testsystems.ode.physicsEngine;

/**
Obstacle class which defines th e water, sand and also the walls. Ricochet is in CollisionHandler file
 */
public class Obstacle {

    public enum Type {
        Water,
        Sand,
        Wall
    }

    private Type type;

    private double centerX;
    private double centerY;

    private double width;
    private double height;

    // SAND ONLY
    private double muK;
    private double muS;

    public Obstacle(Type type, double centerX, double centerY, double width, double height) {
        this.type = type;
        this.centerX = centerX;
        this.centerY = centerY;
        this.width = width;
        this.height = height;
    }

    public Obstacle(double centerX, double centerY, double width, double height, double muK, double muS) {
        this.type = Type.Sand;
        this.centerX = centerX;
        this.centerY = centerY;
        this.width = width;
        this.height = height;
        this.muK = muK;
        this.muS = muS;
    }

    public boolean contains(double x, double y) {
        return x >= centerX - width / 2 &&
                x <= centerX + width / 2 &&
                y >= centerY - height / 2 &&
                y <= centerY + height / 2;
    }

    public Type getType() { return type; }

    public double getCenterX() { return centerX; }
    public double getCenterY() { return centerY; }

    public double getWidth() { return width; }
    public double getHeight() { return height; }

    public double getMuK() { return muK; }
    public double getMuS() { return muS; }
}