package testsystems.ode.systems;

/**
 * Models the motion of a golf ball on a sloping terrain as a first-order ODE system.
 * uses the equations of motion from appendix B of the project manual.
 * State vector: [x, y, vx, vy]
 *  x  - horizontal position (m)
 *  y  - vertical position (m)
 *  vx - velocity in x direction (m/s)
 *  vy - velocity in y direction (m/s)
 *  ax - acceleration in x direction (m/s^2)
 *  ay - acceleration in y direction (m/s^2)
 */
public class GolfBallODE implements ODESystem {
    
    private final TerrainFunction terrain;
    private final double muK; 
    private final double muS; 
    private final double g = 9.81; 

    /**
     * Constructs a GolfBallODE with the given kinetic friction coefficient.
     * @param terrain the terrain height function
     * @param muK     kinetic friction coefficient (range: 0.05 - 0.1)
     * @param muS     static friction coefficient (range: 0.1 - 0.2, must be > muK)
     */
    public GolfBallODE(double muK) {
        if (muK <= 0 || muS <= muK) {
            throw new IllegalArgumentException("Static friction coefficient must be greater than kinetic, which must be larger zero.");
        }
        this.terrain = terrain;
        this.muK = muK;
        this.musS = muS;
    }

    /**
     * Computes the derivative vector [vx, vy, ax, ay] at the given state.
     * When moving: kinetic friction opposes velocity direction.
     * When at rest: checks static friction against slope magnitude.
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

        double slope_x =  NumericalDifferentiator.dhdx(terrain, x, y);
        double slope_y = NumericalDifferentiator.dhdy(terrain, x, y);
        double speed = Math.sqrt(vx * vx + vy * vy);

        double ax, ay;

        if (speed < 1e-6) {
            // ball is at rest — check static friction
            double slopeM = NumericalDifferentiator.slopeMagnitude(terrain, x, y);
            if (slopeM < muS) {
                // static friction holds — ball stays still
                ax = 0.0;
                ay = 0.0;
            } else {
                // slope overcomes static friction — ball slides downhill
                ax = -g * slope_x - muK * g * (slope_x / slopeM);
                ay = -g * slope_y - muK * g * (slope_y / slopeM);
            }
        } else {
            // equations of motion from project manual Appendix B
            ax = -g * slope_x - muK * g * (vx / speed);
            ay = -g * slope_y - muK * g * (vy / speed);
        }

        return new double[]{vx, vy, ax, ay};
    }
    
    public TerrainFunction getTerrain() {
        return terrain;
    }

    public double getMuK() {
        return muK;
    }

    public double getMuS() {
        return muS;
    }
}