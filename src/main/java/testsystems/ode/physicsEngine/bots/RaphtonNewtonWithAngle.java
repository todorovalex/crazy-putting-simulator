package testsystems.ode.physicsEngine.bots;

import testsystems.ode.physicsEngine.bots.BotInterfaces.BotWithAngle;
import testsystems.ode.physicsEngine.simulation.ShotInput;
import testsystems.ode.physicsEngine.simulation.ShotSimulator;
import testsystems.ode.physicsEngine.terrain.PredefinedTerrain;
import testsystems.ode.physicsEngine.terrain.Terrain;

public class RaphtonNewtonWithAngle implements BotWithAngle {
    private ShotSimulator simulator;
    private double startX;
    private double startY;
    private double targetX; 
    private double targetY;
    private double epsilon = 0.01;// for numerical slope calculation
    private double maxIterations = 50;// max iterations for Newton-Raphson
    private double tolerance = 0.1;// distance to hole considered "close enough"


    /**
     * Initializes the RaphtonNewton bot with the given simulator and positions.
     * @param simulator the ShotSimulator to use for simulating shots
     * @param startX the starting x position of the ball
     * @param startY the starting y position of the ball    
     * @param targetX the x position of the hole
     * @param targetY the y position of the hole
     */
    public RaphtonNewtonWithAngle(ShotSimulator simulator, double startX, double startY, double targetX, double targetY) {
        this.simulator = simulator;
        this.startX = startX;
        this.startY = startY;
        this.targetX = targetX;
        this.targetY = targetY;
    }

    /**
    * Simulates a shot and computes the error vector [ex, ey] between the final position and the target.
    *@param initialBallSpeed the speed of the shot to evaluate
    *@param angle the angle of the shot to evaluate
    *@return array of size 2: index 0 is the x-error, index 1 is the y-error
    */
    public double[] getErrorVectorForGivenSpeedAndAngle(double initialBallSpeed, double angle) {
        ShotInput shot = ShotInput.fromSpeedAndDirection(initialBallSpeed, angle);
        double[] initialState = shot.toInitialState(startX, startY);
        ShotSimulator.SimulationResult result = simulator.simulate(initialState);
        double[] finalPoint = result.trajectory.get(result.trajectory.size() - 1);
        return new double[]{ finalPoint[0] - targetX, finalPoint[1] - targetY };
    }
    /**
    *Pythagore used to go from a vectors with two composant to a distance in meter
    *e[0] and e[1] are two side of a triangle and our goal, the distance = hypothenuse
    **/
    public double getErrorForGivenSpeedAndAngle(double initialBallSpeed, double angle) {
        double[] e = getErrorVectorForGivenSpeedAndAngle(initialBallSpeed, angle);
        return Math.sqrt(e[0]*e[0] + e[1]*e[1]); 
    }
    
    public ShotInput findBestShot(double initialBallSpeed, double initialAngle) {
        double s = initialBallSpeed;
        // First guess for the angle: direct line-of-sight from start to target
        double angle = initialAngle;

        double[] speeds= {1.0, 2.0, 3.0, 4.0, 5.0}; //the speends that we will try
        double[] angleADDS= {-30, -20, -10, 0, 10, 20, 30}; // what we add to the angle

        //comparison variables for later in the loop
        double bestError= 999999999;
        double bestSpeed= initialBallSpeed;
        double bestAngle= angle;

        for(int a=0; a<speeds.length; a++)
        {
            for(int b=0; b<angleADDS.length; b++)
            {

                s = speeds[a];
                angle = angleADDS[b];
                for (int i = 0; i < maxIterations; i++) 
                {
                    double error = getErrorForGivenSpeedAndAngle(s, angle);
                    if (error < tolerance) break;

                    double[] f0  = getErrorVectorForGivenSpeedAndAngle(s, angle); 
                        //current error vector
                    double[] fdv = getErrorVectorForGivenSpeedAndAngle(s + epsilon, angle);
                        //Keep the same angle of f0 but change slightly the speed to analyze the difference it will make
                    double[] fdt = getErrorVectorForGivenSpeedAndAngle(s, angle + epsilon);
                        //Same but changing the angle
            

                        // Calculate the 4 partial derivatives (slopes) forming the 2x2 Jacobian Matrix:
                        // J = [ dexdv  dexdt ]
                        //     [ deydv  deydt ]
                    double dexdv = (fdv[0] - f0[0]) / epsilon;
                    double deydv = (fdv[1] - f0[1]) / epsilon;
                    double dexdt = (fdt[0] - f0[0]) / epsilon;
                    double deydt = (fdt[1] - f0[1]) / epsilon;
            
                    double det = dexdv * deydt - dexdt * deydv; //determinant of the Jacobian matrix
                    if (Math.abs(det) < 1e-12) break; //Checks if matrice inversible. if it is, det>0
            
            /** Cramer rule : formula that takes as input the current error vector (f0) and the slopes
            * At the end, Cramer will give you the changement that you need to do on the current angle and s
            * 1. First random try (f0) : gives the error
            * 2. Observation : mini-test are done ( deydt,... ) to understand the comportement
            *  exemple : Since I am 3 meters too far and 4 meters too hight, using the slopes, how can I adjust ?
            **/
                    double ds     = ( deydt * f0[0] - dexdt * f0[1]) / det;
                    double dangle = (-deydv * f0[0] + dexdv * f0[1]) / det;
            
            /** If Cramer give you a positive answer, the shoot was too far or strong
            * and will be soustract from the current s/angle
            * if Cramer gives a negative anwer, the shoot was too short/weak and will be additionned on the current s/angle
            **/
                    s     -= ds; 
                    angle -= dangle;

                    s = Math.max(0.1, Math.min(s, 5.0));
                }

                double finalError= getErrorForGivenSpeedAndAngle(s, angle);
                if (finalError<bestError) 
                {
                    bestError= finalError;
                    bestSpeed= s;
                    bestAngle= angle;
                }
            }
        }

        return ShotInput.fromSpeedAndDirection(s, angle);
    }

    public static void main(String[] args) {
        Terrain terrain = PredefinedTerrain.fromName("flat");
        ShotSimulator simulator = new ShotSimulator(terrain, 0.1, 0.2, 10, 0, 0.5);
        RaphtonNewtonWithAngle bot = new RaphtonNewtonWithAngle(simulator, 0, 0, 10, 5);
        ShotInput bestShot = bot.findBestShot(2.5, 45.0);
        System.out.println("Best shot: speed=" + bestShot.getSpeed() + " m/s, direction=" + bestShot.getDirectionDegrees() + " degrees");
    }
}
