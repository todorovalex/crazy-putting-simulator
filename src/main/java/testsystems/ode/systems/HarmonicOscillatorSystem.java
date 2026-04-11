<<<<<<< HEAD:src/ode/systems/HarmonicOscillatorSystem.java
package ode.systems;
=======
package testsystems.ode.systems;
>>>>>>> david-test-model-graphs:src/main/java/testsystems/ode/systems/HarmonicOscillatorSystem.java

public class HarmonicOscillatorSystem implements ODESystem {

    private final double omega;

    public HarmonicOscillatorSystem(double omega) {
        this.omega = omega;
    }

    @Override
    public double[] computeDerivatives(double[] x) {
        double position = x[0];
        double velocity = x[1];

        return new double[] {
                velocity,
                -omega * omega * position
        };
    }
}