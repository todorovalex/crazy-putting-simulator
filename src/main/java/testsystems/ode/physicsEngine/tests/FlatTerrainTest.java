package testsystems.ode.physicsEngine.tests;

import testsystems.ode.physicsEngine.bots.RaphtonNewton;
import testsystems.ode.physicsEngine.bots.RuleBasedBot;
import testsystems.ode.physicsEngine.bots.BotInterfaces.BotInterface;
import testsystems.ode.physicsEngine.simulation.ShotInput;
import testsystems.ode.physicsEngine.simulation.ShotSimulator;
import testsystems.ode.physicsEngine.terrain.Terrain;

/**
 * Tests both BotInterface implementations on a flat terrain (h=0 everywhere).
 * On a flat course, friction is the only force, so the bot purely needs to
 * find the right speed in the direction of the target.
 * Expected result for both bots: IN_HOLE or distance to target within radius.
 */
public class FlatTerrainTest {

    static final Terrain flatTerrain = new Terrain() {
        @Override public double height(double x, double y) { return 0; }
        @Override public double dhdx(double x, double y)   { return 0; }
        @Override public double dhdy(double x, double y)   { return 0; }
    };

    /**
     * Runs a bot, prints results, and returns true if the shot reached the hole.
     *
     * @param botName    display name for the bot
     * @param bot        the bot to test
     * @param simulator  the simulator to use
     * @param startX     ball start x
     * @param startY     ball start y
     * @param targetX    hole x
     * @param targetY    hole y
     * @param targetRadius hole radius
     * @return true if result is IN_HOLE
     */
    public static boolean testBot(String botName, BotInterface bot,
                                  ShotSimulator simulator,
                                  double startX, double startY,
                                  double targetX, double targetY,
                                  double targetRadius) {
        ShotInput shot = bot.findBestShot(startX, startY);
        double[] initialState = shot.toInitialState(startX, startY);
        ShotSimulator.SimulationResult result = simulator.simulate(initialState);
        double[] last = result.trajectory.get(result.trajectory.size() - 1);
        double dist = Math.sqrt(Math.pow(last[0] - targetX, 2) + Math.pow(last[1] - targetY, 2));

        System.out.println("=== " + botName + " ===");
        System.out.printf("Shot:          speed=%.3f m/s, angle=%.1f deg%n",
                shot.getSpeed(), shot.getDirectionDegrees());
        System.out.printf("Final pos:     (%.3f, %.3f)%n", last[0], last[1]);
        System.out.printf("Dist to hole:  %.4f m  (radius=%.2f m)%n", dist, targetRadius);
        System.out.println("Result:        " + result.result);
        System.out.println("PASS: " + (result.result == ShotSimulator.Result.IN_HOLE));
        System.out.println();

        return result.result == ShotSimulator.Result.IN_HOLE;
    }

    public static void main(String[] args) {
        double muK = 0.08, muS = 0.2;
        double startX = 0, startY = 0;
        double targetX = 10, targetY = 0;
        double targetRadius = 0.1;

        ShotSimulator simulator = new ShotSimulator(
                flatTerrain, muK, muS, targetX, targetY, targetRadius);

        BotInterface newtonBot = new RaphtonNewton(simulator, startX, startY, targetX, targetY);
        BotInterface ruleBot   = new RuleBasedBot(simulator, startX, startY, targetX, targetY);

        boolean newtonPass = testBot("Newton-Raphson bot", newtonBot, simulator,
                startX, startY, targetX, targetY, targetRadius);
        boolean rulePass   = testBot("Rule-based bot", ruleBot, simulator,
                startX, startY, targetX, targetY, targetRadius);

        System.out.println("=== Summary ===");
        System.out.println("Newton-Raphson: " + (newtonPass ? "PASS" : "FAIL"));
        System.out.println("Rule-based:     " + (rulePass   ? "PASS" : "FAIL"));
    }
}
