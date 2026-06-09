package testsystems.ode.physicsEngine.tests;

import java.util.ArrayList;
import java.util.List;

import testsystems.ode.input.CourseConfig;
import testsystems.ode.input.PredefinedCourse;
import testsystems.ode.physicsEngine.bots.HybridBot;
import testsystems.ode.physicsEngine.bots.RuleBasedBot;
import testsystems.ode.physicsEngine.bots.BotInterfaces.BotInterface;
import testsystems.ode.physicsEngine.collision.Obstacle;
import testsystems.ode.physicsEngine.simulation.ShotInput;
import testsystems.ode.physicsEngine.simulation.ShotSimulator;
import testsystems.ode.physicsEngine.terrain.PredefinedTerrain;
import testsystems.ode.physicsEngine.terrain.Terrain;

public class BotTestSuite {

    static class MapDef {
        String name;
        Terrain terrain;
        double startX, startY, targetX, targetY, targetRadius, muK, muS;
        List<Obstacle> obstacles;

        MapDef(String name, Terrain terrain,
               double startX, double startY,
               double targetX, double targetY,
               double targetRadius, double muK, double muS,
               List<Obstacle> obstacles) {
            this.name = name;
            this.terrain = terrain;
            this.startX = startX; this.startY = startY;
            this.targetX = targetX; this.targetY = targetY;
            this.targetRadius = targetRadius;
            this.muK = muK; this.muS = muS;
            this.obstacles = obstacles;
        }
    }

    public static void main(String[] args) {
        List<MapDef> maps = buildMaps();

        System.out.println("=".repeat(85));
        System.out.println("  BOT TEST SUITE  —  1 shot each to score a hole-in-one");
        System.out.println("=".repeat(85));

        for (MapDef map : maps) {
            System.out.println();
            System.out.printf("MAP: %s  |  start=(%.1f,%.1f)  target=(%.1f,%.1f)  radius=%.2fm  muK=%.3f%n",
                    map.name, map.startX, map.startY, map.targetX, map.targetY,
                    map.targetRadius, map.muK);
            System.out.println("-".repeat(85));
            testBot(map, "RuleBasedBot");
            testBot(map, "HybridBot");
        }

        System.out.println();
        System.out.println("=".repeat(85));
    }

    static void testBot(MapDef map, String botName) {
        ShotSimulator sim = new ShotSimulator(
                map.terrain, map.muK, map.muS,
                map.targetX, map.targetY, map.targetRadius,
                map.obstacles);

        BotInterface bot = botName.equals("RuleBasedBot")
                ? new RuleBasedBot(sim, map.startX, map.startY, map.targetX, map.targetY)
                : new HybridBot(sim, map.startX, map.startY, map.targetX, map.targetY);

        long t0 = System.currentTimeMillis();
        ShotInput shot = bot.findBestShot(map.startX, map.startY);
        long ms = System.currentTimeMillis() - t0;

        ShotSimulator.SimulationResult result =
                sim.simulate(shot.toInitialState(map.startX, map.startY));

        double[] last = result.trajectory.get(result.trajectory.size() - 1);
        double dist = Math.hypot(last[0] - map.targetX, last[1] - map.targetY);
        boolean hole = result.result == ShotSimulator.Result.IN_HOLE;

        System.out.printf("  %-15s  speed=%4.2f m/s  angle=%7.2f deg  dist=%6.3f m  %-10s  %s  [%dms]%n",
                botName,
                shot.getSpeed(),
                shot.getDirectionDegrees(),
                dist,
                result.result,
                hole ? "HOLE IN ONE!" : "MISS",
                ms);
    }

    static List<MapDef> buildMaps() {
        List<MapDef> maps = new ArrayList<>();

        // ── Flat bounce maps ────────────────────────────────────────────────
        for (String name : new String[]{"Map 1", "Map 2", "Map 3"}) {
            CourseConfig cfg = PredefinedCourse.load(name);
            Terrain terrain = PredefinedTerrain.fromName(cfg.getHeightFunctionName());
            maps.add(new MapDef(name, terrain,
                    cfg.getStartX(), cfg.getStartY(),
                    cfg.getTargetX(), cfg.getTargetY(),
                    cfg.getTargetRadius(),
                    cfg.getKineticFriction(), cfg.getStaticFriction(),
                    cfg.getObstacles()));
        }

        // ── Hilly maps ───────────────────────────────────────────────────────

        // Steep High Hill — h = 0.6·exp(-0.10·r²), peak 0.60 m at (10,10)
        // dh/dx = -0.12·(x-10)·exp(-0.10·r²)
        Terrain steepHill = new Terrain() {
            public double height(double x, double y) {
                return 0.6 * Math.exp(-0.10 * ((x-10)*(x-10) + (y-10)*(y-10)));
            }
            public double dhdx(double x, double y) {
                return -0.12 * (x-10) * Math.exp(-0.10 * ((x-10)*(x-10) + (y-10)*(y-10)));
            }
            public double dhdy(double x, double y) {
                return -0.12 * (y-10) * Math.exp(-0.10 * ((x-10)*(x-10) + (y-10)*(y-10)));
            }
        };
        maps.add(new MapDef("Steep High Hill", steepHill,
                4.0, 10.0, 10.0, 10.0, 0.5, 0.08, 0.2, new ArrayList<>()));

        // Small Gentle Hill — h = 0.2·exp(-0.04·r²), peak 0.20 m at (10,10)
        // dh/dx = -0.016·(x-10)·exp(-0.04·r²)
        Terrain gentleHill = new Terrain() {
            public double height(double x, double y) {
                return 0.2 * Math.exp(-0.04 * ((x-10)*(x-10) + (y-10)*(y-10)));
            }
            public double dhdx(double x, double y) {
                return -0.016 * (x-10) * Math.exp(-0.04 * ((x-10)*(x-10) + (y-10)*(y-10)));
            }
            public double dhdy(double x, double y) {
                return -0.016 * (y-10) * Math.exp(-0.04 * ((x-10)*(x-10) + (y-10)*(y-10)));
            }
        };
        maps.add(new MapDef("Small Gentle Hill", gentleHill,
                5.0, 10.0, 10.0, 10.0, 0.5, 0.08, 0.2, new ArrayList<>()));

        // Small Hill + Water obstacle blocking direct path
        List<Obstacle> hillObs = new ArrayList<>();
        hillObs.add(new Obstacle(Obstacle.Type.Water, 7.5, 10.0, 1.5, 2.0));
        maps.add(new MapDef("Small Hill + Obstacle", gentleHill,
                5.0, 10.0, 10.0, 10.0, 0.5, 0.08, 0.2, hillObs));

        return maps;
    }
}
