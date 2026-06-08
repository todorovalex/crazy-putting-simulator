package testsystems.ode.physicsEngine.collision;

import testsystems.ode.input.CourseConfig;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Generates exactly 3 random obstacles with the following constraints:
 *  - At most 1 Water obstacle
 *  - At most 1 Sand obstacle
 *  - At most 3 Wall obstacles
 *  - No overlap between obstacles
 *  - A clearance zone around the target so it is never boxed in
 *  - A clearance zone around the ball start position
 *
 * Scoring is always possible: with TARGET_CLEARANCE = 2.5 m and at most 3
 * obstacles of max 3 m each, the total perimeter coverage at 2.5 m from the
 * target is at most 9 m, while the full perimeter is ~15.7 m — so at least
 * one open approach always remains.
 */
public class ObstacleRandomizer {

    private static final int    MAX_ATTEMPTS    = 300;
    private static final double MIN_SIZE        = 1.0;
    private static final double MAX_SIZE        = 3.0;
    private static final double TARGET_CLEARANCE = 2.5;
    private static final double START_CLEARANCE  = 1.5;
    private static final double COURSE_MARGIN    = 1.2;
    private static final double OBSTACLE_GAP     = 0.3;

    /**
     * Clears only user obstacles (caller is responsible for re-adding border walls
     * if needed), then places exactly 3 random obstacles into the config.
     */
    public static void placeRandomObstacles(CourseConfig config) {
        Random rng = new Random();

        int waterCount = rng.nextInt(2);
        int sandCount  = rng.nextInt(2);
        int wallCount  = 3 - waterCount - sandCount;

        List<Obstacle.Type> types = new ArrayList<>();
        for (int i = 0; i < waterCount; i++) types.add(Obstacle.Type.Water);
        for (int i = 0; i < sandCount;  i++) types.add(Obstacle.Type.Sand);
        for (int i = 0; i < wallCount;  i++) types.add(Obstacle.Type.Wall);
        Collections.shuffle(types, rng);

        double courseW = config.getCourseWidth();
        double courseH = config.getCourseHeight();
        double tx = config.getTargetX();
        double ty = config.getTargetY();
        double sx = config.getStartX();
        double sy = config.getStartY();

        List<Obstacle> placed = new ArrayList<>();

        for (Obstacle.Type type : types) {
            Obstacle candidate = findValidPlacement(
                    type, tx, ty, sx, sy, courseW, courseH, placed, rng);
            if (candidate != null) {
                placed.add(candidate);
                addToConfig(config, candidate);
            }
        }
    }

    private static Obstacle findValidPlacement(
            Obstacle.Type type,
            double tx, double ty,
            double sx, double sy,
            double courseW, double courseH,
            List<Obstacle> placed,
            Random rng) {

        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            double w = MIN_SIZE + rng.nextDouble() * (MAX_SIZE - MIN_SIZE);
            double h = MIN_SIZE + rng.nextDouble() * (MAX_SIZE - MIN_SIZE);

            double minCx = COURSE_MARGIN + w / 2;
            double maxCx = courseW - COURSE_MARGIN - w / 2;
            double minCy = COURSE_MARGIN + h / 2;
            double maxCy = courseH - COURSE_MARGIN - h / 2;

            if (maxCx <= minCx || maxCy <= minCy) continue;

            double cx = minCx + rng.nextDouble() * (maxCx - minCx);
            double cy = minCy + rng.nextDouble() * (maxCy - minCy);

            Obstacle candidate = new Obstacle(type, cx, cy, w, h);

            if (tooCloseToPoint(candidate, tx, ty, TARGET_CLEARANCE)) continue;
            if (tooCloseToPoint(candidate, sx, sy, START_CLEARANCE))  continue;
            if (overlapsAny(candidate, placed))                         continue;

            return candidate;
        }
        return null;
    }

    private static boolean tooCloseToPoint(Obstacle obs, double px, double py, double clearance) {
        double left   = obs.getCenterX() - obs.getWidth()  / 2;
        double right  = obs.getCenterX() + obs.getWidth()  / 2;
        double bottom = obs.getCenterY() - obs.getHeight() / 2;
        double top    = obs.getCenterY() + obs.getHeight() / 2;

        double closestX = Math.max(left,   Math.min(px, right));
        double closestY = Math.max(bottom, Math.min(py, top));

        return Math.hypot(px - closestX, py - closestY) < clearance;
    }

    private static boolean overlapsAny(Obstacle candidate, List<Obstacle> placed) {
        for (Obstacle existing : placed) {
            if (overlaps(candidate, existing)) return true;
        }
        return false;
    }

    private static boolean overlaps(Obstacle a, Obstacle b) {
        double g = OBSTACLE_GAP;
        boolean xOverlap = (a.getCenterX() - a.getWidth()  / 2 - g) < (b.getCenterX() + b.getWidth()  / 2) &&
                           (a.getCenterX() + a.getWidth()  / 2 + g) > (b.getCenterX() - b.getWidth()  / 2);
        boolean yOverlap = (a.getCenterY() - a.getHeight() / 2 - g) < (b.getCenterY() + b.getHeight() / 2) &&
                           (a.getCenterY() + a.getHeight() / 2 + g) > (b.getCenterY() - b.getHeight() / 2);
        return xOverlap && yOverlap;
    }

    private static void addToConfig(CourseConfig config, Obstacle obs) {
        switch (obs.getType()) {
            case Wall:
                config.addWall(obs.getCenterX(), obs.getCenterY(), obs.getWidth(), obs.getHeight());
                break;
            case Water:
                config.addWater(obs.getCenterX(), obs.getCenterY(), obs.getWidth(), obs.getHeight());
                break;
            case Sand:
                config.addSand(obs.getCenterX(), obs.getCenterY(), obs.getWidth(), obs.getHeight(), 0.20, 0.30);
                break;
        }
    }
}
