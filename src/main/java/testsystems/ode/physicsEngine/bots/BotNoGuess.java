package testsystems.ode.physicsEngine.bots;
import testsystems.ode.physicsEngine.simulation.ShotInput;

public interface BotNoGuess {
    
    /*
    * Computes the best initial velocity and angle to reach the target without any guess.
     * @return a ShotInput with the recommended speed and direction
    */
    ShotInput tryFindBestShot();
}
