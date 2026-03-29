package model;

import java.util.Arrays;

import ode.solvers.EulerSolver;

public class LoktaVoltera implements Model {
    
    private final double alpha;
    private final double beta;
    private final double gamma;
    private final double delta;

    /**
     * Constructs a Lotka–Volterra model with the specified parameters.
     *
     * @param alpha intrinsic growth rate of the prey population (must be > 0)
     * @param beta  predation rate coefficient (must be > 0)
     * @param gamma natural death rate of the predator population (must be > 0)
     * @param delta predator reproduction rate per prey consumed (must be > 0)
     *
     * <p>All parameters must be initialized before the model is used by an ODE
     * solver. These values remain constant throughout the simulation and define
     * the interaction strengths between prey and predators.</p>
     */

     public LoktaVoltera(double alpha, double beta, double gamma, double delta) throws RuntimeException {

        if(alpha * beta * gamma * delta < 0){
            throw new RuntimeException (" Invalid parameters: All parameters should be greater than zero.");
        }
        this.alpha = alpha;
        this.beta = beta;
        this.gamma = gamma;
        this.delta = delta;
    }

    // /**
    //  * @param t the current time
    //  * @param u the state vector of the system at time t.
    //  *          For the Lotka–Volterra model:
    //  *          u[0] = x(t)  // prey population
    //  *          u[1] = y(t)  // predator population
    //  * @return an array containing the derivatives of the state variables:
    //  *         { dx/dt, dy/dt }
    //  */
    @Override
    public double [] evaluate (double t, double [] u){
        double x = u[0]; 
        double y = u[1];

        double dxdt = alpha * x - beta * x * y;
        double dydt = delta * x * y - gamma * y;

        return new double [] {dxdt, dydt};
    }


    public static void main(String [] args){

        LoktaVoltera lv = new LoktaVoltera(1, 0.5, 0.6, 0.2);
        double t = 1;
        double [] prey_predator = {5,7};
        double h = 0.1;

        double [][] prey_predator_Population = new double[(int)(t/h)][];


        prey_predator_Population[0] = lv.evaluate(0, prey_predator);
        for(int i = 1; i < prey_predator_Population.length; i++){
            prey_predator_Population[i] = EulerSolver.step(lv,prey_predator,h);
        }

        System.out.println(Arrays.deepToString(prey_predator_Population));

    }


    
    
}
