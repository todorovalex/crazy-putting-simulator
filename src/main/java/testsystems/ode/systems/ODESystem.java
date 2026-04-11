package testsystems.ode.systems;


//  Interface for a general ODE system.
 
public interface ODESystem {
    /**
     * Computes the derivatives at the given state.
     * @param x state vector
     * @return derivatives vector
     */
    double[] computeDerivatives(double[] x);
}
