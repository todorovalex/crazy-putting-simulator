package model;

public interface Model {
    /**
     * @param t the current time
     * @param y the state vector of the system at time t.
     */
    double[] evaluate(double t , double[] y);
}
