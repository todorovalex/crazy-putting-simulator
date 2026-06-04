package testsystems.ode.physicsEngine;

/**
 * Interface for a golf bot that computes the best shot
 * given a terrain and current ball position.
 */
public interface BotInterface {
    /**
     * Computes the best initial velocity to reach the target.
     * @param speed the initial speed of the shot in m/s
     * @return a ShotInput with the recommended speed and  direction    
     */
    ShotInput findBestShotFromSpeed(double speed);
}