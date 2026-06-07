package testsystems.ode.physicsEngine;

/**
 * A hybrid bot that combines hill climbing with Newton-Raphson refinement.
 * Hill climbing performs a global search to find a good starting region,
 * then Newton-Raphson refines that result for precise convergence.
 */
public class HybridBot implements BotInterface {

    private final ShotSimulator simulator;
    private final double targetX;
    private final double targetY;
    private final HillClimbingBot hillClimber;
    private final RaphtonNewtonWithAngle newtonRaphson;

    /**
     * Creates a HybridBot.
     *
     * @param simulator the physics simulator
     * @param startX initial ball x position
     * @param startY initial ball y position
     * @param targetX target x position
     * @param targetY target y position
     */
    public HybridBot(ShotSimulator simulator, double startX, double startY, double targetX, double targetY) {
        this.simulator = simulator;
        this.targetX = targetX;
        this.targetY = targetY;
        this.hillClimber = new HillClimbingBot(simulator, startX, startY, targetX, targetY);
        this.newtonRaphson = new RaphtonNewtonWithAngle(simulator, startX, startY, targetX, targetY);
    }

    /**
     * Finds the best shot by first running hill climbing for a global estimate,
     * then refining with Newton-Raphson from that starting point.
     * Returns whichever result is closer to the target.
     *
     * @param startX current ball x position
     * @param startY current ball y position
     * @return the best ShotInput found
     */
    @Override
    public ShotInput findBestShot(double startX, double startY) {
        // Step 1: hill climbing gives a robust global estimate
        ShotInput rough = hillClimber.findBestShot(startX, startY);

        // Step 2: use that as the starting point for Newton-Raphson refinement
        RaphtonNewtonWithAngle refiner = new RaphtonNewtonWithAngle(simulator, startX, startY, targetX, targetY, rough.getSpeed(), rough.getDirectionDegrees());
        ShotInput refined = refiner.findBestShot(startX, startY);

        // Step 3: return whichever is actually closer to the target
        double roughDist   = distanceToTarget(rough, startX, startY);
        double refinedDist = distanceToTarget(refined, startX, startY);
        return refinedDist < roughDist ? refined : rough;
    }

    /**
     * Simulates a shot and returns the final distance to the target.
     */
    private double distanceToTarget(ShotInput shot, double startX, double startY) {
        double[] state = shot.toInitialState(startX, startY);
        ShotSimulator.SimulationResult result = simulator.simulate(state);
        if (result.result == ShotSimulator.Result.IN_HOLE) return 0.0;
        double[] last = result.trajectory.get(result.trajectory.size() - 1);
        double dx = last[0] - targetX;
        double dy = last[1] - targetY;
        return Math.sqrt(dx * dx + dy * dy);
    }
}