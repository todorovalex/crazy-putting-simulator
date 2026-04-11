package testsystems.ode.solvers;


import testsystems.ode.systems.ODESystem;

public class EulerSolver implements ODESolver {

    /**
     * Uses the Euler solver to provide an approximation to the state of 
     * a system at a time t
     * @param system system we are trying to model 
     * @param state an array containing the initial condition of the system 
     * @param h the step size, i.e. how fast can the the system go
     * @return an array of approximated states at each time interval t
     */
     @Override
    public double[] step(ODESystem system, double[] state, double h) {
        double[] derivatives = system.computeDerivatives(state);
        double[] newStates = new double[state.length];

        for (int i = 0; i < state.length; i++) {
            newStates[i] = state[i] + h * derivatives[i];
        }
        return newStates;
    }
}