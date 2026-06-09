package testsystems.ode.physicsEngine.bots.BotInterfaces;

import testsystems.ode.physicsEngine.simulation.ShotInput;

public interface BotWithPosition {
    
    /**
     * Computes the best initial velocity and angle to reach the target, given the current position of the ball.
     * @param x the current x position of the ball in meters
     * @param y the current y position of the ball in meters
     * @return a ShotInput with the recommended speed and direction
     */
    ShotInput findBestShot(double x, double y);
}
