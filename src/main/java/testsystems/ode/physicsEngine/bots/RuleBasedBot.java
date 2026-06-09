package testsystems.ode.physicsEngine.bots;

import testsystems.ode.physicsEngine.bots.BotInterfaces.BotInterface;
import testsystems.ode.physicsEngine.simulation.ShotInput;
import testsystems.ode.physicsEngine.simulation.ShotSimulator;

public class RuleBasedBot implements BotInterface{

    private final ShotSimulator simulator;
    private final double targetX;
    private final double targetY;
    private double startX;
    private double startY;


    private static final int ANGLE_STEPS= 72;   //360(degrees of a circle) / 5 (degrees diference of shots) = 72 so 72 angles we'll try
    private static final int SPEED_STEPS= 10;   // 10 speeds from slower to faster to try
    private static final double MAX_SPEED= 5.0;

    /**
     * Initializes the RuleBasedBot with the given ShotSimulator and positions.
     * @param simulator the ShotSimulator to use for simulating shots
     * @param startX the starting x position of the ball
     * @param startY the starting y position of the ball
     * @param targetX the x position of the hole
     * @param targetY the y position of the hole

    */
    public RuleBasedBot(ShotSimulator simulator, double startX, double startY, double targetX, double targetY)
    {
        this.simulator= simulator;
        this.startX= startX;
        this.startY= startY;
        this.targetX= targetX;
        this.targetY= targetY;
    }

    /**
    * Updates the ball position and returns the best shot via grid search
    *
    * @param startX current x position of the ball
    * @param startY current y position of the ball
    * @return ShotInput with the recommended speed and direction
    */
    @Override
    public ShotInput findBestShot(double startX, double startY) {
        this.startX = startX;
        this.startY = startY;
        return tryShotsFindBest();
    }

    /**
     * Tries a range of shot angles and speeds to find the one that gets closest to the hole.
     */
    public ShotInput tryShotsFindBest()
    {
        double startang= Math.toDegrees(Math.atan2(targetY-startY, targetX-startX));

        ShotInput bestShot= null;
        double bestScore= Double.MAX_VALUE;
        for (int i=0; i<ANGLE_STEPS; i++)
        {
            double stepang= startang-180.0+(360.0/ANGLE_STEPS)*i;

            for (int j=1; j<= SPEED_STEPS; j++)
            {
                double speed= MAX_SPEED*j / SPEED_STEPS;

                ShotInput shot= ShotInput.fromSpeedAndDirection(speed, stepang);
                double[] initialState= shot.toInitialState(startX, startY);
                ShotSimulator.SimulationResult result= simulator.simulate(initialState);

                double score= scorerez(result);
                if (score<bestScore)
                {
                    bestScore= score;
                    bestShot= shot;
                }
            }
        }
        return bestShot;
    }

    private double scorerez(ShotSimulator.SimulationResult result)
    {
        if (result.result==ShotSimulator.Result.IN_HOLE)
            return 0.0;

        if (result.trajectory.isEmpty())
            return Double.MAX_VALUE;

        double[] lastState= result.trajectory.get(result.trajectory.size()-1);
        double finalX= lastState[0];
        double finalY= lastState[1];

        double dx=finalX-targetX;
        double dy=finalY-targetY;
        return Math.sqrt(dx*dx + dy*dy);

    }
}
