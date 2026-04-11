package testsystems.ode.solvers;

import testsystems.ode.systems.ODESystem;

import ode.systems.ODESystem;

public class RK4Solver implements ODESolver {

    /**
     * Advances the ODE system by one time step using the RK4 method.
     *
     * @param system the ODE system to solve, providing derivatives at any state
     * @param state  the current state vector x(t)
     * @param h      the time step size
     * @return       the updated state vector x(t + h)
     */
    public double[] step(ODESystem system, double[] state, double h) {
        int n = state.length;

        // k1: slope at the beginning of the interval
        double[] k1 = system.computeDerivatives(state);

        // k2: slope at the midpoint, using k1 to estimate
        double[] temp2 = new double[n];
        for (int i = 0; i < n; i++) {
            temp2[i] = state[i] + h / 2 * k1[i];
        }
        double[] k2 = system.computeDerivatives(temp2);

        // k3: slope at the midpoint, using k2 to estimate
        double[] temp3 = new double[n];
        for (int i = 0; i < n; i++) {
            temp3[i] = state[i] + h / 2 * k2[i];
        }
        double[] k3 = system.computeDerivatives(temp3);

        // k4: slope at the end of the interval, using k3 to estimate
        double[] temp4 = new double[n];
        for (int i = 0; i < n; i++) {
            temp4[i] = state[i] + h * k3[i];
        }
        double[] k4 = system.computeDerivatives(temp4);

        // combine: weighted average of the four slopes
        double[] newState = new double[n];
        for (int i = 0; i < n; i++) {
            newState[i] = state[i] + (h / 6) * (k1[i] + 2 * k2[i] + 2 * k3[i] + k4[i]);
        }
        return newState;
    }
}