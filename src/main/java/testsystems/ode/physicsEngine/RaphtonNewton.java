package testsystems.ode.physicsEngine;

public class RaphtonNewton implements BotInterface {
    private ShotSimulator simulator;
    private final double startX;
    private final double startY;
    private final double targetX;
    private final double targetY;
    private double epsilon = 0.01; // for numerical slope calculation
    private double maxIterations = 50; // max iterations for Newton-Raphson
    private double tolerance = 0.1; // distance to hole considered "close enough"

    /**
     * Initializes the RaphtonNewton bot with the given simulator and positions.
     * @param simulator the ShotSimulator to use for simulating shots
     * @param startX the starting x position of the ball
     * @param startY the starting y position of the ball    
     * @param targetX the x position of the hole
     * @param targetY the y position of the hole
     */
    public RaphtonNewton(ShotSimulator simulator, double startX, double startY, double targetX, double targetY) {
        this.simulator = simulator;
        this.startX = startX;
        this.startY = startY;
        this.targetX = targetX;
        this.targetY = targetY;
    }


    /**
     * Calculates the distance from the hole for a given shot speed by simulating the shot and 
     * measuring the final position relative to the target.
     * 
     * @param initialBallSpeed the speed of the shot to evaluate
     */
    public double getErrorForGivenSpeed(double initialBallSpeed) {

        // Calculate the angle towards the hole
        double angle = Math.toDegrees(Math.atan2(targetY - startY, targetX - startX));
        ShotInput shot = ShotInput.fromSpeedAndDirection(initialBallSpeed, angle);
        double[] initialState = shot.toInitialState(startX, startY);
        ShotSimulator.SimulationResult result = simulator.simulate(initialState);
        
        // We take the last point on the list
        double[] finalPoint = result.trajectory.get(result.trajectory.size() - 1);
        
        // Calculate the distance from hole
        double distance = Math.sqrt(Math.pow(finalPoint[0] - targetX, 2) + Math.pow(finalPoint[1] - targetY, 2));
        
        return distance;
    }

    /**
     * Calculates the numerical slope of the error function at a given shot strength using a small epsilon for finite difference approximation.
     * This is used in the Newton-Raphson method to find the optimal shot strength.
     * 
     * @param initialBallSpeed the strength of the shot to evaluate
     */
    public double calculateSlope(double initialBallSpeed) {
        double epsilon = this.epsilon;
        double error1 = getErrorForGivenSpeed(initialBallSpeed);
        double error2 = getErrorForGivenSpeed(initialBallSpeed + epsilon);
        return (error2 - error1) / epsilon;
    }
    
    // /**
    // * Finds the best shot from the given position using the Newton-Raphson method.
    // * Computes an initial speed guess based on distance to target, then iteratively refines it by minimizing the error (distance from hole at rest).
    // *
    // * @param startX current x position of the ball
    // * @param startY current y position of the ball
    // * @return ShotInput with the recommended speed and direction
    // */
    // @Override
    // public ShotInput findBestShot(double startX, double startY) {
    //     this.startX = startX;
    //     this.startY = startY;
    //     double initialGuess = Math.sqrt(Math.pow(targetX - startX, 2) + Math.pow(targetY - startY, 2)) / 3.0; 
    //     return findBestShotFromSpeed(initialGuess);
    // }

    /**
     * Uses the Newton-Raphson method to iteratively find the shot strength that minimizes the distance to the hole.
     * Starts with an initial guess and updates it based on the error and slope until it conver
     * ges to a solution within the specified tolerance or reaches the maximum number of iterations.
     * 
     * @param initialBallSpeed the initial strength of the shot to start the optimization from
     * @return a ShotInput representing the best shot found
     */
    public ShotInput findBestShotFromSpeed(double initialBallSpeed) {
        double s = initialBallSpeed;
        for (int i = 0; i < maxIterations; i++) {
            double error = getErrorForGivenSpeed(s);
            if (error < tolerance) break; //close enough

            double slope = calculateSlope(s);
            if (slope == 0) break;

            s = s - (error / slope);
        }
       s = Math.max(0.1, Math.min(s, 5.0));
       double angle = Math.toDegrees(Math.atan2(targetY - startY, targetX - startX));
       return ShotInput.fromSpeedAndDirection(s, angle);
    }

    public static void main(String[] args) {
        // Example usage:
        Terrain terrain =PredefinedTerrain.fromName("flat");
        ShotSimulator simulator = new ShotSimulator(terrain, 0.1, 0.2, 10, 0, 0.5);
        RaphtonNewton bot = new RaphtonNewton(simulator, 0, 0, 10, 0);
        ShotInput bestShot = bot.findBestShotFromSpeed(3.0);
        System.out.println("Best shot: speed=" + bestShot.getSpeed() + " m/s, direction=" + bestShot.getDirectionDegrees() + " degrees");
    }
}