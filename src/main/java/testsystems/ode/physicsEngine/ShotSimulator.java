package testsystems.ode.physicsEngine;
import java.util.ArrayList;
import java.util.List;

import testsystems.ode.solvers.RK4Solver;

/**
 * Simulates a golf shot using RK4 solver.
 */
public class ShotSimulator {
    private final Terrain terrain;
    private final double muK;
    private final double muS;
    private final double dt = 0.01; // fixed time step
    private final double targetX;
    private final double targetY;
    private final double targetRadius;
    private final List<Obstacle> obstacles;
    private final double maxTime = 30.0; // seconds

    public enum Result { STOPPED, IN_WATER, IN_HOLE, TIMEOUT }

    public static class SimulationResult {
        public final List<double[]> trajectory;
        public final Result result;
        public final double finalTime;
        private final int strokes;
        private final int penalties;

        public SimulationResult(List<double[]> trajectory, Result result, double finalTime, int strokes, int penalties) {
            this.trajectory = trajectory;
            this.result = result;
            this.finalTime = finalTime;
            this.strokes = strokes;
            this.penalties = penalties;
        }

        /**
         * Returns the total number of strokes (shots taken).
         */
        public int getTotalStrokes() {
            return strokes;
        }

        /**
         * Returns the total number of penalties (e.g., water hazards).
         */
        public int getPenalties() {
            return penalties;
        }

        /**
         * Returns the total score (strokes + penalties).
         */
        public int getTotalScore() {
            return strokes + penalties;
        }
    }

    public ShotSimulator(Terrain terrain, double muK, double muS, double targetX, double targetY, double targetRadius) {
        this(terrain, muK, muS, targetX, targetY, targetRadius, new ArrayList<>());
    }
    public ShotSimulator(Terrain terrain, double muK, double muS, double targetX, double targetY, double targetRadius, List<Obstacle> obstacles) {
        this.terrain = terrain;
        this.muK = muK;
        this.muS = muS;
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetRadius = targetRadius;
        this.obstacles = obstacles;
    }

   
    /**
     * Simulates the shot from the given initial state.
     * @param initialState [x, y, vx, vy]
     * @return SimulationResult containing trajectory, result, and final time
     */
    public SimulationResult simulate(double[] initialState) {
        List<double[]> trajectory = new ArrayList<>();
        double[] state = initialState.clone();
        RK4Solver solver = new RK4Solver();
        GolfBallODE ode = new GolfBallODE(terrain, muK, muS);
        double time = 0.0;
        Result result = Result.STOPPED;
        int strokes = 1; // Each simulate() call is one shot
        int penalties = 0;
        while (time < maxTime) {
            trajectory.add(state.clone());
            double x = state[0];
            double y = state[1];
            double vx = state[2];
            double vy = state[3];
            double speed = Math.sqrt(vx * vx + vy * vy);
            double h = terrain.height(x, y);

            for (Obstacle obstacle : obstacles) {
                if (!obstacle.contains(x, y)) {
                continue;
             }

                if (obstacle.getType() == Obstacle.Type.Water) {
                result = Result.IN_WATER;
                penalties++;
                break;
            }

                if (obstacle.getType() == Obstacle.Type.Wall) {
                CollisionHandler.handleObstacleCollision(state, obstacle);
                x = state[0];
                y = state[1];
                vx = state[2];
                vy = state[3];
                speed = Math.sqrt(vx * vx + vy * vy);
            }

                if (obstacle.getType() == Obstacle.Type.Sand) {
                state[2] *= 0.96;
                state[3] *= 0.96;
                vx = state[2];
                vy = state[3];
                speed = Math.sqrt(vx * vx + vy * vy);
            }
        }
        if (result == Result.IN_WATER) {
        break;
        }
            // Check for water
            if (h < 0) {
                result = Result.IN_WATER;
                penalties++;
                break;
            }
            // Check for hole
            double dx = x - targetX;
            double dy = y - targetY;
            if (Math.sqrt(dx * dx + dy * dy) <= targetRadius) {
                result = Result.IN_HOLE;
                break;
            }
            // Check for stop
            if (speed < 1e-3) {
                result = Result.STOPPED;
                break;
            }
            state = solver.step(ode, state, dt);
            time += dt;
        }
       if (time >= maxTime) {
          trajectory.add(state.clone());
          result = Result.STOPPED;
        }
        return new SimulationResult(trajectory, result, time, strokes, penalties);
    }
}
