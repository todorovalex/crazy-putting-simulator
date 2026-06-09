package testsystems.ode.physicsEngine.bots.BotInterfaces;

import testsystems.ode.physicsEngine.simulation.ShotInput;

/**
 * Interface for a golf bot that computes the best shot
 * given a terrain and current ball position.
 */
public interface BotInterface {
    /**
     * Computes the best initial velocity to reach the target.
     * @param startX current ball x position
     * @param startY current ball y position
     * @return ShotInput containing the recommended vx and vy
     */
    ShotInput findBestShot(double startX, double startY);
}
