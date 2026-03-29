package ode.solvers;

import model.Model;

public class EulerSolver implements ODESolver {

    /**
     * Uses the Euler solver to provide an approximation to the state of 
     * a system at a time t
     * @param system system we are trying to model 
     * @param state an array containing the initial condition of the system 
     * @param h the step size, i.e. how fast can the the system go
     * @return an array of approximated states at each time interval t
     */
    public static double[] step(Model system, double[] state, double h) {
        double t=0.0;
        double[] derivatives = system.evaluate(t,state); // computeDerivetives should be inside other systems well use
        double[] newStates = new double[state.length];

        for (int i = 0; i < state.length; i++) {
            newStates[i] = state[i] + h * derivatives[i];
        }
        return newStates;
    }
}