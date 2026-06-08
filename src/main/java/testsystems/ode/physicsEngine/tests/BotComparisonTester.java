package testsystems.ode.physicsEngine.tests;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import testsystems.ode.physicsEngine.bots.HillClimbingBot;
import testsystems.ode.physicsEngine.bots.HybridBot;
import testsystems.ode.physicsEngine.bots.RaphtonNewton;
import testsystems.ode.physicsEngine.bots.RuleBasedBot;
import testsystems.ode.physicsEngine.collision.Obstacle;
import testsystems.ode.physicsEngine.simulation.ShotInput;
import testsystems.ode.physicsEngine.simulation.ShotSimulator;
import testsystems.ode.physicsEngine.terrain.PredefinedTerrain;
import testsystems.ode.physicsEngine.terrain.Terrain;

/**
 * Provides comprehensive head-to-head testing between RuleBasedBot and RaphtonNewton bot.
 * Runs both bots on multiple test scenarios and generates detailed comparison statistics.
 */
public class BotComparisonTester {

    private static final double TARGET_RADIUS = 0.5;
    private static final double HOLE_SUCCESS_DISTANCE = 0.5;
    private List<TestResult> results = new ArrayList<>();

    /**
     * Represents a single test scenario result
     */
    public static class TestResult {
        public String terrain;
        public double startX, startY, targetX, targetY;
        public String botName;
        public long computationTimeMs;
        public double finalDistance;
        public boolean success;
        public int simulationsRun;

        @Override
        public String toString() {
            return String.format("%s | Terrain: %s | Time: %dms | Distance: %.3fm | Success: %s",
                    botName, terrain, computationTimeMs, finalDistance, success);
        }
    }

    /**
     * Runs a complete test suite comparing both bots
     */
    public void runComparisonTests() {
        System.out.println("=".repeat(70));
        System.out.println("STARTING BOT COMPARISON TEST SUITE");
        System.out.println("=".repeat(70));

        List<TestScenario> scenarios = createTestScenarios();

        System.out.println("Total test scenarios: " + scenarios.size());
        System.out.println();

        for (int i = 0; i < scenarios.size(); i++) {
            TestScenario scenario = scenarios.get(i);
            System.out.printf("Running scenario %d/%d: %s%n", i + 1, scenarios.size(), scenario.name);

            testRuleBasedBot(scenario);
            testRaphtonNewton(scenario);
            testHillClimbingBot(scenario);
            testHybridBot(scenario);

            System.out.println();
        }

        generateSummaryStats();
        saveResultsToCSV();
    }

    private List<TestScenario> createTestScenarios() {
        List<TestScenario> scenarios = new ArrayList<>();

        scenarios.add(new TestScenario("Flat Short", "flat", 2.0, 2.0, 5.0, 2.0, 0.1, 0.15, false));
        scenarios.add(new TestScenario("Flat Medium", "flat", 2.0, 2.0, 12.0, 2.0, 0.1, 0.15, false));
        scenarios.add(new TestScenario("Flat Long", "flat", 2.0, 2.0, 10.0, 10.0, 0.1, 0.15, false));
        scenarios.add(new TestScenario("Hill Short", "hill", 2.0, 2.0, 5.0, 5.0, 0.1, 0.15, false));
        scenarios.add(new TestScenario("Hill Medium", "hill", 2.0, 2.0, 12.0, 12.0, 0.1, 0.15, false));
        scenarios.add(new TestScenario("Valley Short", "valley", 2.0, 15.0, 18.0, 15.0, 0.1, 0.15, false));
        scenarios.add(new TestScenario("Valley Medium", "valley", 2.0, 15.0, 12.0, 15.0, 0.1, 0.15, false));

        if (isTerrainAvailable("saddle")) {
            scenarios.add(new TestScenario("Saddle", "saddle", 10.0, 10.0, 15.0, 5.0, 0.1, 0.15, false));
        }
        scenarios.add(new TestScenario("Water Hazard", "flat", 2.0, 10.0, 18.0, 10.0, 0.1, 0.15, true));

        return scenarios;
    }

    private void testRuleBasedBot(TestScenario scenario) {
        Terrain terrain = PredefinedTerrain.fromName(scenario.terrain);
        List<Obstacle> obstacles = buildObstacles(scenario);
        ShotSimulator simulator = new ShotSimulator(
                terrain, scenario.kineticFriction, scenario.staticFriction,
                scenario.targetX, scenario.targetY, TARGET_RADIUS, obstacles);

        RuleBasedBot bot = new RuleBasedBot(
                simulator, scenario.startX, scenario.startY, scenario.targetX, scenario.targetY);

        long startTime = System.currentTimeMillis();
        ShotInput bestShot = bot.tryShotsFindBest();
        long endTime = System.currentTimeMillis();
        long computationTime = endTime - startTime;

        double[] initialState = bestShot.toInitialState(scenario.startX, scenario.startY);
        ShotSimulator.SimulationResult result = simulator.simulate(initialState);

        double finalDistance = calculateFinalDistance(result, scenario.targetX, scenario.targetY);
        boolean success = result.result == ShotSimulator.Result.IN_HOLE || finalDistance <= HOLE_SUCCESS_DISTANCE;

        TestResult testResult = new TestResult();
        testResult.terrain = scenario.name;
        testResult.startX = scenario.startX;
        testResult.startY = scenario.startY;
        testResult.targetX = scenario.targetX;
        testResult.targetY = scenario.targetY;
        testResult.botName = "RuleBasedBot";
        testResult.computationTimeMs = computationTime;
        testResult.finalDistance = finalDistance;
        testResult.success = success;
        testResult.simulationsRun = 72 * 10;

        results.add(testResult);

        System.out.printf("  RuleBasedBot: %dms | Distance: %.3fm | Success: %s | Shots evaluated: %d%n",
                computationTime, finalDistance, success, testResult.simulationsRun);
    }

    private void testRaphtonNewton(TestScenario scenario) {
        Terrain terrain = PredefinedTerrain.fromName(scenario.terrain);
        List<Obstacle> obstacles = buildObstacles(scenario);
        ShotSimulator simulator = new ShotSimulator(
                terrain, scenario.kineticFriction, scenario.staticFriction,
                scenario.targetX, scenario.targetY, TARGET_RADIUS, obstacles);

        RaphtonNewton bot = new RaphtonNewton(
                simulator, scenario.startX, scenario.startY, scenario.targetX, scenario.targetY);

        long startTime = System.currentTimeMillis();
        ShotInput bestShot = bot.findBestShot(0,0);
        long endTime = System.currentTimeMillis();
        long computationTime = endTime - startTime;

        double[] initialState = bestShot.toInitialState(scenario.startX, scenario.startY);
        ShotSimulator.SimulationResult result = simulator.simulate(initialState);

        double finalDistance = calculateFinalDistance(result, scenario.targetX, scenario.targetY);
        boolean success = result.result == ShotSimulator.Result.IN_HOLE || finalDistance <= HOLE_SUCCESS_DISTANCE;

        TestResult testResult = new TestResult();
        testResult.terrain = scenario.name;
        testResult.startX = scenario.startX;
        testResult.startY = scenario.startY;
        testResult.targetX = scenario.targetX;
        testResult.targetY = scenario.targetY;
        testResult.botName = "RaphtonNewton";
        testResult.computationTimeMs = computationTime;
        testResult.finalDistance = finalDistance;
        testResult.success = success;
        testResult.simulationsRun = 8;

        results.add(testResult);

        System.out.printf("  RaphtonNewton: %dms | Distance: %.3fm | Success: %s | Iterations: ~%d%n",
                computationTime, finalDistance, success, testResult.simulationsRun);
    }

    private void testHillClimbingBot(TestScenario scenario) {
        Terrain terrain = PredefinedTerrain.fromName(scenario.terrain);
        List<Obstacle> obstacles = buildObstacles(scenario);
        ShotSimulator simulator = new ShotSimulator(terrain, scenario.kineticFriction, scenario.staticFriction, scenario.targetX, scenario.targetY, TARGET_RADIUS, obstacles);
        HillClimbingBot bot = new HillClimbingBot(simulator, scenario.startX, scenario.startY, scenario.targetX, scenario.targetY);

        long startTime = System.currentTimeMillis();
        ShotInput bestShot = bot.findBestShot(scenario.startX, scenario.startY);
        long endTime = System.currentTimeMillis();

        double[] initialState = bestShot.toInitialState(scenario.startX, scenario.startY);
        ShotSimulator.SimulationResult result = simulator.simulate(initialState);

        double finalDistance = calculateFinalDistance(result, scenario.targetX, scenario.targetY);
        boolean success = result.result == ShotSimulator.Result.IN_HOLE || finalDistance <= HOLE_SUCCESS_DISTANCE;

        TestResult testResult = new TestResult();
        testResult.terrain = scenario.name;
        testResult.startX = scenario.startX;
        testResult.startY = scenario.startY;
        testResult.targetX = scenario.targetX;
        testResult.targetY = scenario.targetY;
        testResult.botName = "HillClimbingBot";
        testResult.computationTimeMs = endTime - startTime;
        testResult.finalDistance = finalDistance;
        testResult.success = success;
        testResult.simulationsRun = 20 * 200;
        results.add(testResult);

        System.out.printf("  HillClimbingBot: %dms | Distance: %.3fm | Success: %s | Simulations: ~%d%n", endTime - startTime, finalDistance, success, testResult.simulationsRun);
    }

    private void testHybridBot(TestScenario scenario) {
        Terrain terrain = PredefinedTerrain.fromName(scenario.terrain);
        List<Obstacle> obstacles = buildObstacles(scenario);
        ShotSimulator simulator = new ShotSimulator(terrain, scenario.kineticFriction, scenario.staticFriction, scenario.targetX, scenario.targetY, TARGET_RADIUS, obstacles);
        HybridBot bot = new HybridBot(simulator, scenario.startX, scenario.startY, scenario.targetX, scenario.targetY);

        long startTime = System.currentTimeMillis();
        ShotInput bestShot = bot.findBestShot(scenario.startX, scenario.startY);
        long endTime = System.currentTimeMillis();

        double[] initialState = bestShot.toInitialState(scenario.startX, scenario.startY);
        ShotSimulator.SimulationResult result = simulator.simulate(initialState);

        double finalDistance = calculateFinalDistance(result, scenario.targetX, scenario.targetY);
        boolean success = result.result == ShotSimulator.Result.IN_HOLE || finalDistance <= HOLE_SUCCESS_DISTANCE;

        TestResult testResult = new TestResult();
        testResult.terrain = scenario.name;
        testResult.startX = scenario.startX;
        testResult.startY = scenario.startY;
        testResult.targetX = scenario.targetX;
        testResult.targetY = scenario.targetY;
        testResult.botName = "HybridBot";
        testResult.computationTimeMs = endTime - startTime;
        testResult.finalDistance = finalDistance;
        testResult.success = success;
        testResult.simulationsRun = 20 * 200 + 50;
        results.add(testResult);

        System.out.printf("  HybridBot: %dms | Distance: %.3fm | Success: %s%n", endTime - startTime, finalDistance, success);
    }

    private double calculateFinalDistance(ShotSimulator.SimulationResult result, double targetX, double targetY) {
        if (result.result == ShotSimulator.Result.IN_HOLE) {
            return 0.0;
        }
        if (result.trajectory.isEmpty()) {
            return Double.MAX_VALUE;
        }
        double[] lastState = result.trajectory.get(result.trajectory.size() - 1);
        double dx = lastState[0] - targetX;
        double dy = lastState[1] - targetY;
        return Math.sqrt(dx * dx + dy * dy);
    }

    private void generateSummaryStats() {
        System.out.println();
        System.out.println("=".repeat(70));
        System.out.println("COMPARISON SUMMARY STATISTICS");
        System.out.println("=".repeat(70));

        Map<String, List<TestResult>> resultsByBot = new HashMap<>();
        for (TestResult r : results) {
            resultsByBot.computeIfAbsent(r.botName, k -> new ArrayList<>()).add(r);
        }

        for (Map.Entry<String, List<TestResult>> entry : resultsByBot.entrySet()) {
            String botName = entry.getKey();
            List<TestResult> botResults = entry.getValue();

            double avgTime = botResults.stream().mapToLong(r -> r.computationTimeMs).average().orElse(0);
            double avgDistance = botResults.stream().mapToDouble(r -> r.finalDistance).average().orElse(0);
            long successCount = botResults.stream().filter(r -> r.success).count();
            double successRate = (successCount / (double) botResults.size()) * 100;

            System.out.println();
            System.out.println("Bot: " + botName);
            System.out.println("-".repeat(70));
            System.out.printf("  Average Computation Time: %.2f ms%n", avgTime);
            System.out.printf("  Average Final Distance: %.3f m%n", avgDistance);
            System.out.printf("  Success Rate: %d/%d (%.1f%%)%n", successCount, botResults.size(), successRate);

            double minDistance = botResults.stream().mapToDouble(r -> r.finalDistance).min().orElse(0);
            double maxDistance = botResults.stream().mapToDouble(r -> r.finalDistance).max().orElse(0);
            long maxTime = botResults.stream().mapToLong(r -> r.computationTimeMs).max().orElse(0);

            System.out.printf("  Best Shot Distance: %.3f m%n", minDistance);
            System.out.printf("  Worst Shot Distance: %.3f m%n", maxDistance);
            System.out.printf("  Max Computation Time: %d ms%n", maxTime);
        }

        System.out.println();
        System.out.println("HEAD-TO-HEAD COMPARISON BY SCENARIO");
        System.out.println("-".repeat(70));

        Map<String, List<TestResult>> resultsByTerrain = new HashMap<>();
        for (TestResult r : results) {
            resultsByTerrain.computeIfAbsent(r.terrain, k -> new ArrayList<>()).add(r);
        }

        for (Map.Entry<String, List<TestResult>> entry : resultsByTerrain.entrySet()) {
            String terrain = entry.getKey();
            List<TestResult> terrainResults = entry.getValue();

            if (terrainResults.size() >= 2) {
                TestResult ruleResult = terrainResults.stream().filter(r -> r.botName.equals("RuleBasedBot")).findFirst().orElse(null);
                TestResult raphtonResult = terrainResults.stream().filter(r -> r.botName.equals("RaphtonNewton")).findFirst().orElse(null);

                if (ruleResult != null && raphtonResult != null) {
                    System.out.printf("%n%s:%n", terrain);
                    System.out.printf("  RuleBasedBot: Distance=%.3fm, Time=%dms%n", ruleResult.finalDistance, ruleResult.computationTimeMs);
                    System.out.printf("  RaphtonNewton: Distance=%.3fm, Time=%dms%n", raphtonResult.finalDistance, raphtonResult.computationTimeMs);

                    double distanceDiff = ruleResult.finalDistance - raphtonResult.finalDistance;
                    if (distanceDiff > 0.01) {
                        System.out.printf("  -> RaphtonNewton is CLOSER by %.3fm%n", distanceDiff);
                    } else if (distanceDiff < -0.01) {
                        System.out.printf("  -> RuleBasedBot is CLOSER by %.3fm%n", -distanceDiff);
                    } else {
                        System.out.printf("  -> Results are EQUAL (within margin)%n");
                    }

                    long timeDiff = ruleResult.computationTimeMs - raphtonResult.computationTimeMs;
                    if (timeDiff > 0) {
                        System.out.printf("  -> RaphtonNewton is FASTER by %dms (%.1fx)%n",
                                timeDiff, (double) ruleResult.computationTimeMs / raphtonResult.computationTimeMs);
                    }
                }
            }
        }

        System.out.println();
        System.out.println("=".repeat(70));
    }

    private void saveResultsToCSV() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        String filename = "bot_comparison_results_" + timestamp + ".csv";

        try (FileWriter writer = new FileWriter(filename)) {
            writer.write("Terrain,Bot,StartX,StartY,TargetX,TargetY,ComputationTimeMs,FinalDistanceM,Success,SimulationsRun\n");

            for (TestResult result : results) {
                writer.write(String.format("%s,%s,%.2f,%.2f,%.2f,%.2f,%d,%.4f,%s,%d%n",
                        result.terrain, result.botName,
                        result.startX, result.startY, result.targetX, result.targetY,
                        result.computationTimeMs, result.finalDistance,
                        result.success, result.simulationsRun));
            }

            System.out.println("Results saved to: " + filename);
        } catch (IOException e) {
            System.err.println("Error writing CSV file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean isTerrainAvailable(String terrainName) {
        try {
            PredefinedTerrain.fromName(terrainName);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private List<Obstacle> buildObstacles(TestScenario scenario) {
        List<Obstacle> obstacles = new ArrayList<>();
        if (scenario.inWater) {
           obstacles.add(new Obstacle(Obstacle.Type.Water, 9, 10.0, 1.5, 1.5));
        }
        return obstacles;
    }

    private static class TestScenario {
        String name;
        String terrain;
        double startX, startY, targetX, targetY;
        double kineticFriction, staticFriction;
        boolean inWater;

        TestScenario(String name, String terrain, double startX, double startY,
                     double targetX, double targetY, double kf, double sf, boolean inWater) {
            this.name = name;
            this.terrain = terrain;
            this.startX = startX;
            this.startY = startY;
            this.targetX = targetX;
            this.targetY = targetY;
            this.kineticFriction = kf;
            this.staticFriction = sf;
            this.inWater = inWater;
        }
    }

    public static void main(String[] args) {
        BotComparisonTester tester = new BotComparisonTester();
        tester.runComparisonTests();
        System.out.println("\nTest suite completed successfully!");
    }
}
