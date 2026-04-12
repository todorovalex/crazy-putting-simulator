package testsystems.ode.systems;

/**
 * Models the motion of a golf ball on a sloping terrain as a first-order ODE system.
 * State vector: [x, y, vx, vy]
 *   x  - horizontal position (m)
 *   y  - vertical position (m)
 *   vx - velocity in x direction (m/s)
 *   vy - velocity in y direction (m/s)
 */
public class GolfBallODE implements ODESystem {

    private final double muK; // kinetic friction coefficient
    private final double g = 9.81; // gravitational constant (m/s^2)

    /**
     * Constructs a GolfBallODE with the given kinetic friction coefficient.
     *
     * @param muK kinetic friction coefficient (recommended range: 0.05 - 0.1)
     */
    public GolfBallODE(double muK) {
        if (muK <= 0) {
            throw new IllegalArgumentException("Friction coefficient must be greater than zero.");
        }
        this.muK = muK;
    }

    /**
     * Computes the height of the terrain at position (x, y).
     * Replace this function with your actual course profile h(x, y).
     *
     * @param x horizontal position
     * @param y vertical position
     * @return height z = h(x, y)
     */
    private double h(double x, double y) {
        // Example: flat terrain — replace with actual height function
        return 0.0;
    }

    /**
     * Computes dh/dx at position (x, y) using numerical differentiation.
     *
     * @param x horizontal position
     * @param y vertical position
     * @return partial derivative of h with respect to x
     */
    private double dhdx(double x, double y) {
        double eps = 1e-5;
        return (h(x + eps, y) - h(x - eps, y)) / (2 * eps);
    }

    /**
     * Computes dh/dy at position (x, y) using numerical differentiation.
     *
     * @param x horizontal position
     * @param y vertical position
     * @return partial derivative of h with respect to y
     */
    private double dhdy(double x, double y) {
        double eps = 1e-5;
        return (h(x, y + eps) - h(x, y - eps)) / (2 * eps);
    }

    /**
     * Computes the derivative vector [vx, vy, ax, ay] at the given state.
     * Uses the equations of motion from Appendix B of the project manual.
     *
     * @param state state vector [x, y, vx, vy]
     * @return derivative vector [vx, vy, ax, ay]
     */
    @Override
    public double[] computeDerivatives(double[] state) {
        double x  = state[0];
        double y  = state[1];
        double vx = state[2];
        double vy = state[3];

        double slope_x = dhdx(x, y);
        double slope_y = dhdy(x, y);
        double speed = Math.sqrt(vx * vx + vy * vy);

        double ax, ay;

        if (speed < 1e-6) {
            // ball is at rest — check if slope overcomes static friction
            // (static friction handling can be extended here)
            ax = 0.0;
            ay = 0.0;
        } else {
            // equations of motion from project manual Appendix B
            ax = -g * slope_x - muK * g * (vx / speed);
            ay = -g * slope_y - muK * g * (vy / speed);
        }

        return new double[]{vx, vy, ax, ay};
    }
}