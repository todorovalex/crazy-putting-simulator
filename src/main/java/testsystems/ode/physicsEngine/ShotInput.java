package testsystems.ode.physicsEngine;

/**
 * Represents the input for a single golf shot.
 * Use fromSpeedAndDirection() for speed+degrees, or the constructor for vx/vy directly.
 * Direction 0 degrees = positive x-axis, increases counter-clockwise.
 */
public class ShotInput {
    private static final double VMAX = 5.0;
    private final double vx;
    private final double vy;

    /**
     * Creates a ShotInput from velocity components directly.
     * Speed is capped at 5.0 m/s if it exceeds it.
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
     * Creates a ShotInput from a speed and direction in degrees.
     * Speed is capped at 5.0 m/s.
     *
     * @param speed   speed of the shot in m/s
     * @param degrees direction of the shot (0 = positive x-axis)
     * @return a new ShotInput
     */
    public static ShotInput fromSpeedAndDirection(double speed, double degrees) {
        speed = Math.min(Math.abs(speed), VMAX);
        double radians = Math.toRadians(degrees);
        return new ShotInput(speed * Math.cos(radians), speed * Math.sin(radians));
    }


    /**
     * Creates a ShotInput from a speed and direction in degrees, with human error.
     * Speed is capped at 5.0 m/s.
     *
     * @param speed   speed of the shot in m/s
     * @param degrees direction of the shot (0 = positive x-axis)
     * @param velocityErrorBound maximum random error in meters per second to add to the shot velocity on both components
     * @return a new ShotInput
     */
    public static ShotInput humanErroredSpeedAndDirection(double speed, double degrees, double velocityErrorBound) {
        speed = Math.min(Math.abs(speed), VMAX);
        double radians = Math.toRadians(degrees);
        double velocityError = (Math.random() * 2 - 1) * velocityErrorBound; // random error in range [-velocityErrorBound, velocityErrorBound]
        double vx = speed * Math.cos(radians) + velocityError; 
        double vy = speed * Math.sin(radians) + velocityError;

        // Cap the final velocity to VMAX if it exceeds it after adding error
        double finalSpeed = Math.sqrt(vx * vx + vy * vy);
        if (finalSpeed > VMAX) {
            double scale = VMAX / finalSpeed;
            vx *= scale;
            vy *= scale;
        }
        
        return new ShotInput(vx, vy);
    }

    /**
     * Returns the initial state vector [x, y, vx, vy] for the simulator.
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
    public double getSpeed() { return Math.sqrt(vx * vx + vy * vy); }
    public double getDirectionDegrees() { return Math.toDegrees(Math.atan2(vy, vx)); }
}
