package testsystems.ode.physicsEngine;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides comprehensive head-to-head testing between RuleBasedBot and RaphtonNewton bot.
 * Runs both bots on multiple test scenarios and generates detailed comparison statistics.
 */
public class BotComparisonTester {

    private static final double TARGET_RADIUS = 0.5;
    private static final double HOLE_SUCCESS_DISTANCE = 0.5;
    private List<TestResult> results = new ArrayList<>();
    public boolean inWater;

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

        // Define test scenarios
        List<TestScenario> scenarios = createTestScenarios();

        System.out.println("Total test scenarios: " + scenarios.size());
        System.out.println();

        // Run each scenario
        for (int i = 0; i < scenarios.size(); i++) {
            TestScenario scenario = scenarios.get(i);
            System.out.printf("Running scenario %d/%d: %s%n", i + 1, scenarios.size(), scenario.name);

            // Test RuleBasedBot
            testRuleBasedBot(scenario);

            // Test RaphtonNewton
            testRaphtonNewton(scenario);

            // Test HillClimbingBot
            testHillClimbingBot(scenario);

            // Test HybritBot
            testHybridBot(scenario);

            System.out.println();
        }

        // Generate summary statistics
        generateSummaryStats();

        // Save results to CSV
        saveResultsToCSV();
    }

    /**
     * Creates predefined test scenarios with various terrain types and difficulties
     */
    private List<TestScenario> createTestScenarios() {
        List<TestScenario> scenarios = new ArrayList<>();

        // Scenario 1: Flat terrain, short distance (easy)
        scenarios.add(new TestScenario("Flat Short", "flat", 2.0, 2.0, 5.0, 2.0, 0.1, 0.15, false));

        // Scenario 2: Flat terrain, medium distance
        scenarios.add(new TestScenario("Flat Medium", "flat", 2.0, 2.0, 12.0, 2.0, 0.1, 0.15, false));

        // Scenario 3: Flat terrain, long distance
        scenarios.add(new TestScenario("Flat Long", "flat", 2.0, 2.0, 10.0, 10.0, 0.1, 0.15, false));

        // Scenario 4: Hill terrain, short distance
        scenarios.add(new TestScenario("Hill Short", "hill", 2.0, 2.0, 5.0, 5.0, 0.1, 0.15, false));

        // Scenario 5: Hill terrain, medium distance
        scenarios.add(new TestScenario("Hill Medium", "hill", 2.0, 2.0, 12.0, 12.0, 0.1, 0.15, false));

        // Scenario 6: Valley terrain, short distance with slope
        scenarios.add(new TestScenario("Valley Short", "valley", 2.0, 10.0, 18.0, 10.0, 0.1, 0.15, false));

        // Scenario 7: Valley terrain, medium distance
        scenarios.add(new TestScenario("Valley Medium", "valley", 2.0, 10.0, 12.0, 10.0, 0.1, 0.15, false));

        // Scenario 8: Saddle terrain (challenging angles)
        if (isTerrainAvailable("saddle")) {
            scenarios.add(new TestScenario("Saddle", "saddle", 10.0, 10.0, 15.0, 5.0, 0.1, 0.15, false));
        }
        // Scenario 9: water
        scenarios.add(new TestScenario("Water Hazard", "flat", 2.0, 10.0, 18.0, 10.0, 0.1, 0.15, true));

        return scenarios;
    }

    /**
     * Tests the RuleBasedBot on a given scenario
     */
    private void testRuleBasedBot(TestScenario scenario) {
        Terrain terrain = PredefinedTerrain.fromName(scenario.terrain);
        List<Obstacle> obstacles = buildObstacles(scenario);
        ShotSimulator simulator = new ShotSimulator(
                terrain,
                scenario.kineticFriction,
                scenario.staticFriction,
                scenario.targetX,
                scenario.targetY,
                TARGET_RADIUS, obstacles
        );

        RuleBasedBot bot = new RuleBasedBot(
                simulator,
                scenario.startX,
                scenario.startY,
                scenario.targetX,
                scenario.targetY
        );

        // Measure execution time
        long startTime = System.currentTimeMillis();
        ShotInput bestShot = bot.tryShotsFindBest();
        long endTime = System.currentTimeMillis();
        long computationTime = endTime - startTime;

        // Evaluate the shot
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
        testResult.simulationsRun = 72 * 10; // ANGLE_STEPS * SPEED_STEPS

        results.add(testResult);

        System.out.printf("  RuleBasedBot: %dms | Distance: %.3fm | Success: %s | Shots evaluated: %d%n",
                computationTime, finalDistance, success, testResult.simulationsRun);
    }

    /**
     * Tests the RaphtonNewton bot on a given scenario
     */
    private void testRaphtonNewton(TestScenario scenario) {
        Terrain terrain = PredefinedTerrain.fromName(scenario.terrain);
        List<Obstacle> obstacles = buildObstacles(scenario);
        ShotSimulator simulator = new ShotSimulator(
                terrain,
                scenario.kineticFriction,
                scenario.staticFriction,
                scenario.targetX,
                scenario.targetY,
                TARGET_RADIUS, obstacles
        );

        RaphtonNewton bot = new RaphtonNewton(
                simulator,
                scenario.startX,
                scenario.startY,
                scenario.targetX,
                scenario.targetY
        );

        // Measure execution time with various initial speeds
        long startTime = System.currentTimeMillis();
        ShotInput bestShot = bot.findBestShot(0,0); // Standard initial speed
        long endTime = System.currentTimeMillis();
        long computationTime = endTime - startTime;

        // Evaluate the shot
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
        testResult.simulationsRun = 8; // Approximate - typically 5-15 iterations

        results.add(testResult);

        System.out.printf("  RaphtonNewton: %dms | Distance: %.3fm | Success: %s | Iterations: ~%d%n",
                computationTime, finalDistance, success, testResult.simulationsRun);
    }
    /**
     * Tests the HillClimbingBot on a given scenario
     */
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

    /**
     * Tests the HybridBot on a given scenario
     */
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

        System.out.printf("  HybridBot: %dms | Distance: %.3fm | Success: %s%n",endTime - startTime, finalDistance, success);
    }

    /**
     * Calculates final distance from target based on simulation result
     */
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

    /**
     * Generates and prints summary statistics
     */
    private void generateSummaryStats() {
        System.out.println();
        System.out.println("=".repeat(70));
        System.out.println("COMPARISON SUMMARY STATISTICS");
        System.out.println("=".repeat(70));

        // Group results by bot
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

            // Min/max analysis
            double minDistance = botResults.stream().mapToDouble(r -> r.finalDistance).min().orElse(0);
            double maxDistance = botResults.stream().mapToDouble(r -> r.finalDistance).max().orElse(0);
            long maxTime = botResults.stream().mapToLong(r -> r.computationTimeMs).max().orElse(0);

            System.out.printf("  Best Shot Distance: %.3f m%n", minDistance);
            System.out.printf("  Worst Shot Distance: %.3f m%n", maxDistance);
            System.out.printf("  Max Computation Time: %d ms%n", maxTime);
        }

        // Head-to-head comparison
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

    /**
     * Saves all results to a CSV file for further analysis
     */
    private void saveResultsToCSV() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        String filename = "bot_comparison_results_" + timestamp + ".csv";

        try (FileWriter writer = new FileWriter(filename)) {
            // Write header
            writer.write("Terrain,Bot,StartX,StartY,TargetX,TargetY,ComputationTimeMs,FinalDistanceM,Success,SimulationsRun\n");

            // Write data
            for (TestResult result : results) {
                writer.write(String.format("%s,%s,%.2f,%.2f,%.2f,%.2f,%d,%.4f,%s,%d%n",
                        result.terrain,
                        result.botName,
                        result.startX,
                        result.startY,
                        result.targetX,
                        result.targetY,
                        result.computationTimeMs,
                        result.finalDistance,
                        result.success,
                        result.simulationsRun
                ));
            }

            System.out.println("Results saved to: " + filename);
        } catch (IOException e) {
            System.err.println("Error writing CSV file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Checks if a terrain is available
     */
    private boolean isTerrainAvailable(String terrainName) {
        try {
            PredefinedTerrain.fromName(terrainName);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * builds obstacles, here just water
     */
    private List<Obstacle> buildObstacles(TestScenario scenario) {
        List<Obstacle> obstacles = new ArrayList<>();
        if (scenario.inWater) {
           obstacles.add(new Obstacle(Obstacle.Type.Water, 9, 10.0, 1.5, 1.5));
        }
        return obstacles;
    }

    /**
     * Test scenario definition
     */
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

    /**
     * Main method - runs the test suite
     */
    public static void main(String[] args) {
        BotComparisonTester tester = new BotComparisonTester();
        tester.runComparisonTests();
        System.out.println("\n✓ Test suite completed successfully!");
    }
}
