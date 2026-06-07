package testsystems.ode.physicsEngine.bots;

import testsystems.ode.physicsEngine.simulation.ShotInput;
import testsystems.ode.physicsEngine.simulation.ShotSimulator;
import testsystems.ode.physicsEngine.terrain.PredefinedTerrain;
import testsystems.ode.physicsEngine.terrain.Terrain;

public class RaphtonNewtonWithAngle implements BotInterface {
    private ShotSimulator simulator;
    private double startX;
    private double startY;
    private double targetX;
    private double targetY;
    private double epsilon = 0.01;
    private double maxIterations = 50;
    private double tolerance = 0.1;
    private double initialSpeed = -1;
    private double initialAngle = Double.NaN;


    /**
     * Initializes the RaphtonNewton bot with the given simulator and positions.
     * @param simulator the ShotSimulator to use for simulating shots
     * @param startX the starting x position of the ball
     * @param startY the starting y position of the ball
     * @param targetX the x position of the hole
     * @param targetY the y position of the hole
     */
    public RaphtonNewtonWithAngle(ShotSimulator simulator, double startX, double startY, double targetX, double targetY) {
        this.simulator = simulator;
        this.startX = startX;
        this.startY = startY;
        this.targetX = targetX;
        this.targetY = targetY;
    }

    public RaphtonNewtonWithAngle(ShotSimulator simulator, double startX, double startY, double targetX, double targetY,double initialSpeed, double initialAngle) {
        this(simulator, startX, startY, targetX, targetY);
        this.initialSpeed = initialSpeed;
        this.initialAngle = initialAngle;
    }

    public double[] getErrorVectorForGivenSpeedAndAngle(double initialBallSpeed, double angle) {
        ShotInput shot = ShotInput.fromSpeedAndDirection(initialBallSpeed, angle);
        double[] initialState = shot.toInitialState(startX, startY);
        ShotSimulator.SimulationResult result = simulator.simulate(initialState);
        double[] finalPoint = result.trajectory.get(result.trajectory.size() - 1);
        return new double[]{ finalPoint[0] - targetX, finalPoint[1] - targetY };
    }

    public double getErrorForGivenSpeedAndAngle(double initialBallSpeed, double angle) {
        double[] e = getErrorVectorForGivenSpeedAndAngle(initialBallSpeed, angle);
        return Math.sqrt(e[0]*e[0] + e[1]*e[1]);
    }

    @Override
    public ShotInput findBestShot(double startX, double startY) {
        this.startX = startX;
        this.startY = startY;
        double dist = Math.sqrt(Math.pow(targetX - startX, 2) + Math.pow(targetY - startY, 2));
        double s = (initialSpeed > 0) ? initialSpeed : Math.min(Math.max(dist * 0.3, 0.5), 5.0);
        double angle = (!Double.isNaN(initialAngle)) ? initialAngle :  Math.toDegrees(Math.atan2(targetY - startY, targetX - startX));

        for (int i = 0; i < maxIterations; i++) {
            double error = getErrorForGivenSpeedAndAngle(s, angle);
            if (error < tolerance) break;

            double[] f0  = getErrorVectorForGivenSpeedAndAngle(s, angle);
            double[] fdv = getErrorVectorForGivenSpeedAndAngle(s + epsilon, angle);
            double[] fdt = getErrorVectorForGivenSpeedAndAngle(s, angle + epsilon);

            double dexdv = (fdv[0] - f0[0]) / epsilon;
            double deydv = (fdv[1] - f0[1]) / epsilon;
            double dexdt = (fdt[0] - f0[0]) / epsilon;
            double deydt = (fdt[1] - f0[1]) / epsilon;

            double det = dexdv * deydt - dexdt * deydv;
            if (Math.abs(det) < 1e-12) break;

            double ds = ( deydt * f0[0] - dexdt * f0[1]) / det;
            double dangle = (-deydv * f0[0] + dexdv * f0[1]) / det;

            s -= ds;
            angle -= dangle;

            s = Math.max(0.1, Math.min(s, 5.0));
        }

        return ShotInput.fromSpeedAndDirection(s, angle);
    }

    public static void main(String[] args) {
        Terrain terrain = PredefinedTerrain.fromName("flat");
        ShotSimulator simulator = new ShotSimulator(terrain, 0.1, 0.2, 10, 0, 0.5);
        RaphtonNewtonWithAngle bot = new RaphtonNewtonWithAngle(simulator, 0, 0, 10, 5);
        ShotInput bestShot = bot.findBestShot(0,0);
        System.out.println("Best shot: speed=" + bestShot.getSpeed() + " m/s, direction=" + bestShot.getDirectionDegrees() + " degrees");
    }
}
