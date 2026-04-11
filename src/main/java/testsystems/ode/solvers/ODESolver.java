package testsystems.ode.solvers;

import testsystems.ode.systems.ODESystem;

import ode.systems.ODESystem;

public interface ODESolver {

    /**
     * Advances the ODE system by one time step.
     * @param system the ODE system to solve, providing derivatives at any state
     * @param state  the current state vector x(t)
     * @param h      the time step size
     * @return       the updated state vector x(t + h)
     */
    double[] step(ODESystem system, double[] state, double h);
}