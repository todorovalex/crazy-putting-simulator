package testsystems.ode.physicsEngine;

public class RaphtonNewton {
    private ShotSimulator simulator;
    private double startX;
    private double startY;
    private double targetX; 
    private double targetY;

    public RaphtonNewton(ShotSimulator simulator, double startX, double startY, double targetX, double targetY) {
        this.simulator = simulator;
        this.startX = startX;
        this.startY = startY;
        this.targetX = targetX;
        this.targetY = targetY;
    }

    public double getErrorForStrength(double s) {
        double angle = Math.toDegrees(Math.atan2(targetY - startY, targetX - startX));
        ShotInput shot = ShotInput.fromSpeedAndDirection(s, angle);
        double[] initialState = shot.toInitialState(startX, startY);
        ShotSimulator.SimulationResult result = simulator.simulate(initialState);
        
        // We take the last point on the list
        double[] finalPoint = result.trajectory.get(result.trajectory.size() - 1);
        
        // Calculate the distance from hole
        double distance = Math.sqrt(Math.pow(finalPoint[0] - targetX, 2) + Math.pow(finalPoint[1] - targetY, 2));
        
        return distance;
    }

    public double calculateSlope(double s) {
        double epsilon = 0.01;
        double error1 = getErrorForStrength(s);
        double error2 = getErrorForStrength(s + epsilon);
        return (error2 - error1) / epsilon;
    }

    public ShotInput findBestShot(double startS) {
        double s = startS;
        for (int i = 0; i < 50; i++) {
            double error = getErrorForStrength(s);
            if (error < 0.1) break; //close enough

            double slope = calculateSlope(s);
            if (slope == 0) break;

            s = s - (error / slope);
        }
       s = Math.max(0.1, Math.min(s, 5.0));
       double angle = Math.toDegrees(Math.atan2(targetY - startY, targetX - startX));
       return ShotInput.fromSpeedAndDirection(s, angle);
    }
}