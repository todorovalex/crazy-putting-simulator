package testsystems.ode.physicsEngine;

import java.util.Random;

/**
 * A bot that finds the best golf shot using hill climbing.
 *
 * Hill climbing works by starting from a guess and repeatedly trying
 * small random changes to the speed and angle. If a change gets the
 * ball closer to the target, we keep it. If not, we throw it away.
 * We repeat this many times across multiple random starting points
 * to avoid getting stuck on a bad solution.
 *
 * Water hazards are avoided automatically — any shot that lands in
 * water gets a large penalty score, so the search steers away from them.
 */
public class HillClimbingBot implements BotWithPosition {

    private static final double SPEED_MAX = 5.0;
    private static final double SPEED_MIN = 0.1;
    private static final double WATER_PENALTY = 1000.0;
    private static final double SPEED_STEP = 0.3; // Max step size for speed perturbation per iteration (m/s)
    private static final double ANGLE_STEP = 10.0; // Max step size for angle perturbation per iteration (degrees)
    private static final int ITERATIONS_PER_RESTART = 200;
    private static final int NUM_RESTARTS = 20;

    private final ShotSimulator simulator;
    private double startX;
    private double startY;
    private final double targetX;
    private final double targetY;
    private final Random rng;

    /**
     * Creates a HillClimbingBot.
     *
     * @param simulator the physics simulator used to evaluate candidate shots
     * @param startX initial ball x position
     * @param startY initial ball y position
     * @param targetX target hole x position
     * @param targetY target hole y position
     */
    public HillClimbingBot(ShotSimulator simulator, double startX, double startY,
                           double targetX, double targetY) {
        this.simulator = simulator;
        this.startX = startX;
        this.startY = startY;
        this.targetX = targetX;
        this.targetY = targetY;
        this.rng = new Random(42); // fixed seed for reproducibility
    }

    /**
     * Finds the best shot from the given position.
     *
     * Runs multiple hill-climbing searches and returns the best result overall.
     * The first search starts from a sensible guess : speed based on distance to the target, angle pointing straight at it.
     * The remaining searches start from random speed and angle values to explore different possibilities.
     *
     * @param startX current ball x position
     * @param startY current ball y position
     * @return the best {@link ShotInput} found
     */
    @Override
    public ShotInput findBestShot(double startX, double startY) {
        this.startX = startX;
        this.startY = startY;

        ShotInput bestShot  = null;
        double    bestScore = Double.MAX_VALUE;

        for (int r = 0; r < NUM_RESTARTS; r++) {
            double initSpeed;
            double initAngle;

            if (r == 0) {
                // Warm start: point straight at the target with a sensible speed
                double dist = Math.sqrt(Math.pow(targetX - startX, 2)
                        + Math.pow(targetY - startY, 2));
                initSpeed = Math.min(Math.max(dist * 0.3, SPEED_MIN), SPEED_MAX);
                initAngle = Math.toDegrees(Math.atan2(targetY - startY, targetX - startX));
            } else {
                // Random restart: uniform over the full parameter space
                initSpeed = SPEED_MIN + rng.nextDouble() * (SPEED_MAX - SPEED_MIN);
                initAngle = rng.nextDouble() * 360.0;
            }

            ShotInput candidate = hillClimb(initSpeed, initAngle);
            double score = scoreShot(candidate.getSpeed(), candidate.getDirectionDegrees());

            if (score < bestScore) {
                bestScore = score;
                bestShot  = candidate;
            }

            // Early exit if a hole-in-one is already found
            if (bestScore == 0.0) {
                break;
            }
        }

        return bestShot;
    }

    /**
     * Scores a single (speed, angle) pair.
     *
     * @param speed speed of the shot
     * @param angle direction of the shot (degrees, 0 = positive x-axis)
     * @return score (lower is better)
     */
    private double scoreShot(double speed, double angle) {
        ShotInput shot = ShotInput.fromSpeedAndDirection(speed, angle);
        double[]  init = shot.toInitialState(startX, startY);
        ShotSimulator.SimulationResult result = simulator.simulate(init);

        if (result.result == ShotSimulator.Result.IN_HOLE) {
            return 0.0;
        }

        double[] last = result.trajectory.get(result.trajectory.size() - 1);
        double dx = last[0] - targetX;
        double dy = last[1] - targetY;
        double dist = Math.sqrt(dx * dx + dy * dy);

        if (result.result == ShotSimulator.Result.IN_WATER) {
            return WATER_PENALTY + dist;
        }

        return dist;
    }

    /**
     * Runs one hillclimbing search from the given starting point
     *
     * Each step randomly tweaks the speed and angle by a small amount.
     * If the new shot gets closer to the target, we keep the change.
     * If not, we ignore it and try again.
     * Speed is always kept within the valid range after each step.
     *
     * @param startSpeed initial speed
     * @param startAngle initial direction
     * @return the best shot found in this run
     */
    private ShotInput hillClimb(double startSpeed, double startAngle) {
        double speed = startSpeed;
        double angle = startAngle;
        double score = scoreShot(speed, angle);

        for (int i = 0; i < ITERATIONS_PER_RESTART; i++) {
            double newSpeed = speed + (rng.nextDouble() * 2 - 1) * SPEED_STEP;
            double newAngle = angle + (rng.nextDouble() * 2 - 1) * ANGLE_STEP;

            // Clamp speed to the valid range
            newSpeed = Math.max(SPEED_MIN, Math.min(newSpeed, SPEED_MAX));

            double newScore = scoreShot(newSpeed, newAngle);
            if (newScore < score) {
                speed = newSpeed;
                angle = newAngle;
                score = newScore;
            }

            // Stop early if the ball is already in the hole
            if (score == 0.0) {
                break;
            }
        }

        return ShotInput.fromSpeedAndDirection(speed, angle);
    }

    /**
     * Quick smoke test: flat terrain, ball at origin, target at (10, 5)
     */
    public static void main(String[] args) {
        Terrain terrain   = PredefinedTerrain.fromName("flat");
        ShotSimulator simulator = new ShotSimulator(terrain, 0.1, 0.2, 10, 5, 0.5);
        HillClimbingBot bot = new HillClimbingBot(simulator, 0, 0, 10, 5);
        ShotInput best = bot.findBestShot(0, 0);
        System.out.printf("Best shot: speed=%.3f m/s, direction=%.1f deg%n",
                best.getSpeed(), best.getDirectionDegrees());
    }
}