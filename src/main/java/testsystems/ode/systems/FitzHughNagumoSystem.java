<<<<<<< HEAD:src/ode/systems/FitzHughNagumoSystem.java
package ode.systems;
=======
package testsystems.ode.systems;
>>>>>>> david-test-model-graphs:src/main/java/testsystems/ode/systems/FitzHughNagumoSystem.java


public class FitzHughNagumoSystem implements ODESystem {
    private final double a;
    private final double b;
    private final double epsilon;
    private final double I_ext;

    /**
     * Constructor for FitzHughNagumoSystem.
     * @param a parameter a
     * @param b parameter b
     * @param epsilon parameter epsilon
     * @param I_ext external current
     */
    public FitzHughNagumoSystem(double a, double b, double epsilon, double I_ext) {
        this.a = a;
        this.b = b;
        this.epsilon = epsilon;
        this.I_ext = I_ext;
    }

    /**
     * Computes the derivatives [dV/dt, dW/dt] at given state x = [V, W].
     * @param t current time (not used included for generality)
     * @param x state vector [V, W]
     * @return derivatives [dV/dt, dW/dt]
     */
    @Override
    public double[] computeDerivatives(double[] x) {
        double V = x[0];
        double W = x[1];
        double dVdt = V - Math.pow(V, 3) / 3.0 - W + I_ext;
        double dWdt = epsilon * (V + a - b * W);
        return new double[] { dVdt, dWdt };
    }
}
