package testsystems.ode.physicsEngine;

/**
 * Represents the input for a single golf shot.
 * GUI can pass either a speed and direction in degrees or vx and vy directly
 * Direction 0 degrees = positive x-axis, increases counter-clockwise.
 */
public class ShotInput {

    private static final double VMAX = 5.0;

    private final double vx;
    private final double vy;

    /**
     * Creates a ShotInput from a speed and direction.
     *
     * @param speed of the shot in m/s, capped at 5.0
     * @param degrees direction of the shot 
     */
    public static ShotInput shotInputFromSpeedAndDirection(double speed, double degrees) {
        speed = Math.min(Math.abs(speed), VMAX);
        double radians = Math.toRadians(degrees);
        return new ShotInput(speed * Math.cos(radians), speed * Math.sin(radians));
    }

    /**
     * Creates a ShotInput from velocity components directly.
     * The resulting speed is capped at vmax if it exceeds it.
     *
     * @param vx velocity in x direction (m/s)
     * @param vy velocity in y direction (m/s)
     */
    public ShotInput(double vx, double vy) {
        double speed = Math.sqrt(vx * vx + vy * vy);
        if (speed > VMAX) {
            double scale = VMAX / speed;
            this.vx = vx * scale;
            this.vy = vy * scale;
        } else {
            this.vx = vx;
            this.vy = vy;
        }
    }

    /**
     * Returns the initial state vector [x0, y0, vx, vy] for the simulator,
     * given the starting position from the course config.
     *
     * @param startX starting x position
     * @param startY starting y position
     * @return state vector [x, y, vx, vy]
     */
    public double[] toInitialState(double startX, double startY) {
        return new double[]{startX, startY, vx, vy};
    }

    public double getVx() { return vx; }
    public double getVy() { return vy; }

    public double getSpeed() {
        return Math.sqrt(vx * vx + vy * vy);
    }

    public double getDirectionDegrees() {
        return Math.toDegrees(Math.atan2(vy, vx));
    }
}