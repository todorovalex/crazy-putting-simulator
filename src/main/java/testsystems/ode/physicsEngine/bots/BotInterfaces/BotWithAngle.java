package testsystems.ode.physicsEngine.bots.BotInterfaces;
import testsystems.ode.physicsEngine.simulation.ShotInput;

public interface BotWithAngle {
    /**
     * Computes the best initial velocity to reach the target.
     * @param speed the initial speed of the shot in m/s
     * @param angle the initial angle of the shot in degrees
     * @return a ShotInput with the recommended speed and direction    
     */
    ShotInput findBestShot(double speed, double angle);
}