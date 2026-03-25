package ode.solvers;

public class EulerSolver {

    public double[] step(ODESystem system, double[] state, double h) {
        double[] derivatives = system.computeDerivatives(state); // computeDerivetives should be inside other systems well use
        double[] newState = new double[state.length];

        for (int i = 0; i < state.length; i++) {
            newState[i] = state[i] + h * derivatives[i];
        }
        return newState;
    }
}