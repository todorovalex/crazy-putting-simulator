package testsystems.ode.physicsEngine.collision;

public class CollisionHandler {

    public static void handleObstacleCollision(double[] state, Obstacle obstacle) {

        if (obstacle.getType() != Obstacle.Type.Wall) {
            return;
        }

        double x  = state[0];
        double y  = state[1];
        double vx = state[2];
        double vy = state[3];

        double ballRadius = 0.05;

        double left   = obstacle.getCenterX() - obstacle.getWidth() / 2.0;
        double right  = obstacle.getCenterX() + obstacle.getWidth() / 2.0;
        double bottom = obstacle.getCenterY() - obstacle.getHeight() / 2.0;
        double top    = obstacle.getCenterY() + obstacle.getHeight() / 2.0;

        double closestX = Math.max(left, Math.min(x, right));
        double closestY = Math.max(bottom, Math.min(y, top));

        double dx = x - closestX;
        double dy = y - closestY;

        double distanceSquared = dx * dx + dy * dy;

        if (distanceSquared <= ballRadius * ballRadius) {

            double nx;
            double ny;

            if (distanceSquared == 0.0) {

                double distLeft = Math.abs(x - left);
                double distRight = Math.abs(right - x);
                double distBottom = Math.abs(y - bottom);
                double distTop = Math.abs(top - y);

                double min = Math.min(
                        Math.min(distLeft, distRight),
                        Math.min(distBottom, distTop)
                );

                if (min == distLeft) {
                    nx = -1.0;
                    ny = 0.0;
                    x = left - ballRadius;
                } else if (min == distRight) {
                    nx = 1.0;
                    ny = 0.0;
                    x = right + ballRadius;
                } else if (min == distBottom) {
                    nx = 0.0;
                    ny = -1.0;
                    y = bottom - ballRadius;
                } else {
                    nx = 0.0;
                    ny = 1.0;
                    y = top + ballRadius;
                }

            } else {

                double distance = Math.sqrt(distanceSquared);

                nx = dx / distance;
                ny = dy / distance;

                double overlap = ballRadius - distance;

                x += nx * overlap;
                y += ny * overlap;
            }

            double dot = vx * nx + vy * ny;

            if (dot < 0.0) {
                double restitution = 0.9;

                vx = (vx - 2.0 * dot * nx) * restitution;
                vy = (vy - 2.0 * dot * ny) * restitution;
            }

            state[0] = x;
            state[1] = y;
            state[2] = vx;
            state[3] = vy;
        }
    }
}
