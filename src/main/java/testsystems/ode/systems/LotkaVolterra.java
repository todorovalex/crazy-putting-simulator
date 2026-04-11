package testsystems.ode.systems;

import java.util.Arrays;

<<<<<<< HEAD:src/ode/systems/LotkaVolterra.java
import ode.solvers.EulerSolver;

=======
>>>>>>> david-test-model-graphs:src/main/java/testsystems/ode/systems/LotkaVolterra.java
public class LotkaVolterra implements ODESystem {
    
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

     public LotkaVolterra(double alpha, double beta, double gamma, double delta) throws RuntimeException {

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
    public double [] computeDerivatives (double [] u){
        double x = u[0]; 
        double y = u[1];

        double dxdt = alpha * x - beta * x * y;
        double dydt = delta * x * y - gamma * y;

        return new double [] {dxdt, dydt};
    }



    
    
}
