package testsystems.ode.physicsEngine.bots;

import testsystems.ode.physicsEngine.bots.BotInterfaces.BotInterface;
import testsystems.ode.physicsEngine.simulation.ShotInput;
import testsystems.ode.physicsEngine.simulation.ShotSimulator;
import testsystems.ode.physicsEngine.terrain.PredefinedTerrain;
import testsystems.ode.physicsEngine.terrain.Terrain;

public class RaphtonNewton implements BotInterface {
    private ShotSimulator simulator;
    private double startX;
    private double startY;
    private double targetX;
    private double targetY;
    private double epsilon = 0.01;
    private double maxIterations = 50;
    private double tolerance = 0.1;

    /**
     * Initializes the RaphtonNewton bot with the given simulator and positions.
     * @param simulator the ShotSimulator to use for simulating shots
     * @param startX the starting x position of the ball
     * @param startY the starting y position of the ball
     * @param targetX the x position of the hole
     * @param targetY the y position of the hole
     */
    public RaphtonNewton(ShotSimulator simulator, double startX, double startY, double targetX, double targetY) {
        this.simulator = simulator;
        this.startX = startX;
        this.startY = startY;
        this.targetX = targetX;
        this.targetY = targetY;
    }

    public double getErrorForGivenSpeed(double initialBallSpeed) {
        double angle = Math.toDegrees(Math.atan2(targetY - startY, targetX - startX));
        ShotInput shot = ShotInput.fromSpeedAndDirection(initialBallSpeed, angle);
        double[] initialState = shot.toInitialState(startX, startY);
        ShotSimulator.SimulationResult result = simulator.simulate(initialState);
        double[] finalPoint = result.trajectory.get(result.trajectory.size() - 1);
        double distance = Math.sqrt(Math.pow(finalPoint[0] - targetX, 2) + Math.pow(finalPoint[1] - targetY, 2));
        return distance;
    }

    public double calculateSlope(double initialBallSpeed) {
        double epsilon = this.epsilon;
        double error1 = getErrorForGivenSpeed(initialBallSpeed);
        double error2 = getErrorForGivenSpeed(initialBallSpeed + epsilon);
        return (error2 - error1) / epsilon;
    }

    @Override
    public ShotInput findBestShot(double startX, double startY) {
        this.startX = startX;
        this.startY = startY;
        double initialGuess = Math.sqrt(Math.pow(targetX - startX, 2) + Math.pow(targetY - startY, 2)) / 3.0;
        return findBestShotFromSpeed(initialGuess);
    }

    public ShotInput findBestShotFromSpeed(double initialBallSpeed) {
        double s = initialBallSpeed;
        for (int i = 0; i < maxIterations; i++) {
            double error = getErrorForGivenSpeed(s);
            if (error < tolerance) break;

            double slope = calculateSlope(s);
            if (slope == 0) break;

            s = s - (error / slope);
        }
       s = Math.max(0.1, Math.min(s, 5.0));
       double angle = Math.toDegrees(Math.atan2(targetY - startY, targetX - startX));
       return ShotInput.fromSpeedAndDirection(s, angle);
    }

    public static void main(String[] args) {
        Terrain terrain = PredefinedTerrain.fromName("flat");
        ShotSimulator simulator = new ShotSimulator(terrain, 0.1, 0.2, 10, 0, 0.5);
        RaphtonNewton bot = new RaphtonNewton(simulator, 0, 0, 10, 0);
        ShotInput bestShot = bot.findBestShotFromSpeed(0);
        System.out.println("Best shot: speed=" + bestShot.getSpeed() + " m/s, direction=" + bestShot.getDirectionDegrees() + " degrees");
    }
}
