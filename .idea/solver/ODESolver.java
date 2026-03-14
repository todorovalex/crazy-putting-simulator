package solver;

import model.Model;

// abstract class for all ODESolvers
public abstract class ODESolver {
    protected Model model;

    public ODESolver(Model model) {
        this.model = model;
    }

    // y0 = initial state, t0 = start time, tEnd = end time, dt = step size
    public abstract double[][] solve(double[] y0, double t0, double tEnd, double dt);

    public Model getModel() { return model; }

}