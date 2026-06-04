package testsystems.ode.physicsEngine;

public class RuleBasedBot implements BotNoGuess {

    private final ShotSimulator simulator;
    private final double targetX;
    private final double targetY;
    private final double startX;
    private final double startY;

    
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

    // /**
    // * Updates the ball position and returns the best shot via grid search
    // *
    // * @param startX current x position of the ball
    // * @param startY current y position of the ball
    // * @return ShotInput with the recommended speed and direction
    // */
    // @Override
    // public ShotInput findBestShot(double startX, double startY) {
    //     this.startX = startX;
    //     this.startY = startY;
    //     return tryShotsFindBest();
    // }

    /**
     * Tries a range of shot angles and speeds to find the one that gets closest to the hole.
     */
    public ShotInput tryFindBestShot() 
    {
        //double startang;
        double startang= Math.toDegrees(Math.atan2(targetY-startY, targetX-startX)); 

        ShotInput bestShot= null;
        double bestScore= Double.MAX_VALUE; 
        for (int i=0; i<ANGLE_STEPS; i++) 
        {
            double stepang= startang-180.0+(360.0/ANGLE_STEPS)*i; //angle of the step changes with step

            for (int j=1; j<= SPEED_STEPS; j++) 
            {
                double speed= MAX_SPEED*j / SPEED_STEPS;

                ShotInput shot= ShotInput.fromSpeedAndDirection(speed, stepang);
                double[] initialState= shot.toInitialState(startX, startY);
                ShotSimulator.SimulationResult result= simulator.simulate(initialState);

                double score= scorerez(result); //if we find a better shot we replace the old best and compare the next ones to it until we run out of angles and speeds
                if (score<bestScore) 
                {
                    bestScore= score;
                    bestShot= shot;
                }
            }
        }
        return bestShot;
    }

    /**
     * Calculates a score for a given simulation result based on how close the final position is to the hole.
     * A score of 0 means the ball is in the hole, and higher scores indicate greater distance from the hole. 
     * This is used to evaluate and compare different shots.
     */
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





    /*public static void main(String[] args) { //PROBA NUMAI

        Terrain terrain = new Terrain() {
            @Override
            public double height(double x, double y) 
            {
                return 0.25 * Math.sin((x + y) / 10.0) + 1.0;
            }
            @Override
            public double dhdx(double x, double y) 
            {
                return 0.25 * Math.cos((x + y) / 10.0) * (1.0 / 10.0);
            }
            @Override
            public double dhdy(double x, double y) 
            {
                return 0.25 * Math.cos((x + y) / 10.0) * (1.0 / 10.0);
            }
        };

        double miuK= 0.08;
        double miuS= 0.2;
        double startX= 7.0;
        double startY= 8.0;
        double targetX= 14.0;
        double targetY= 1.0;
        double targetRadius= 0.1;

        ShotSimulator simulator= new ShotSimulator(terrain, miuK, miuS, targetX, targetY, targetRadius);
        RuleBasedBot bot= new RuleBasedBot(simulator, startX, startY, targetX, targetY);
        ShotInput bestShot= bot.tryShotsFindBest();

        System.out.printf("Bot recommends: speed=%.3f m/s, angle=%.1f degrees%n", bestShot.getSpeed(), bestShot.getDirectionDegrees());
        System.out.printf("  vx=%.4f, vy=%.4f%n", bestShot.getVx(), bestShot.getVy());

        double[] initialState= bestShot.toInitialState(startX, startY);
        ShotSimulator.SimulationResult result= simulator.simulate(initialState);

        double[] last= result.trajectory.get(result.trajectory.size()-1);
        double dx= last[0]-targetX;
        double dy=last[1]-targetY;
        double distToHole=Math.sqrt(dx*dx + dy*dy);

        System.out.printf("Result: %s%n", result.result);
        System.out.printf("Final position: (%.3f, %.3f)%n", last[0], last[1]);
        System.out.printf("Distance to hole: %.4f m (target radius: %.2f m)%n",distToHole, targetRadius);
    }*/
}
