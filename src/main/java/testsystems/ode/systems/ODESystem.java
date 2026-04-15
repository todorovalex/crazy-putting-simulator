package testsystems.ode.systems;
 
public interface ODESystem {
    /**
     * Computes the derivatives at the given state.
     * @param x state vector
     * @return derivatives vector
     */
    double[] computeDerivatives(double[] x);
}
