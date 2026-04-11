package ode.solvers;

import java.util.ArrayList;
import java.util.List;

import ode.systems.HarmonicOscillatorSystem;
import ode.systems.ODESystem;

import org.knowm.xchart.SwingWrapper;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;

public class Oscilatortest {

    public static void main(String[] args) {
        double omega = 1.0;
        double x0 = 1.0;
        double v0 = 0.0;
        double tEnd = 10.0;

        double[] stepSizes = {0.5, 0.2, 0.1, 0.05, 0.01, 0.005};

        ODESystem system = new HarmonicOscillatorSystem(omega);
        ODESolver euler = new EulerSolver();
        ODESolver rk4 = new RK4Solver();

        List<Double> hValues = new ArrayList<>();
        List<Double> eulerErrors = new ArrayList<>();
        List<Double> rk4Errors = new ArrayList<>();
        List<Double> eulerTimes = new ArrayList<>();
        List<Double> rk4Times = new ArrayList<>();

        System.out.println("Harmonic Oscillator Test");
        System.out.println("Initial conditions: x(0) = " + x0 + ", v(0) = " + v0);
        System.out.println("omega = " + omega + ", tEnd = " + tEnd);
        System.out.println();

        for (double h : stepSizes) {
            Result eulerResult = runExperiment(system, euler, h, tEnd, x0, v0, omega);
            Result rk4Result = runExperiment(system, rk4, h, tEnd, x0, v0, omega);

            hValues.add(h);
            eulerErrors.add(eulerResult.totalError);
            rk4Errors.add(rk4Result.totalError);
            eulerTimes.add(eulerResult.timeMs);
            rk4Times.add(rk4Result.timeMs);

            System.out.printf(
                    "h = %-8.5f | Euler error = %-14.10f time = %-10.5f ms | RK4 error = %-14.10f time = %-10.5f ms%n",
                    h,
                    eulerResult.totalError, eulerResult.timeMs,
                    rk4Result.totalError, rk4Result.timeMs
            );
        }

        showErrorChart(hValues, eulerErrors, rk4Errors);
        showTimeChart(hValues, eulerTimes, rk4Times);
    }

    private static Result runExperiment(ODESystem system, ODESolver solver, double h,
                                        double tEnd, double x0, double v0, double omega) {

        int repetitions = 2000;
        double[] finalState = null;

        long start = System.nanoTime();

        for (int r = 0; r < repetitions; r++) {
            double[] state = {x0, v0};
            double t = 0.0;

            while (t < tEnd) {
                double actualStep = Math.min(h, tEnd - t);
                state = solver.step(system, state, actualStep);
                t += actualStep;
            }

            finalState = state;
        }

        long end = System.nanoTime();

        double exactX = exactPosition(tEnd, x0, v0, omega);
        double exactV = exactVelocity(tEnd, x0, v0, omega);

        double positionError = Math.abs(finalState[0] - exactX);
        double velocityError = Math.abs(finalState[1] - exactV);
        double totalError = Math.sqrt(positionError * positionError + velocityError * velocityError);

        double timeMs = (end - start) / 1_000_000.0;

        return new Result(totalError, timeMs);
    }

    private static double exactPosition(double t, double x0, double v0, double omega) {
        return x0 * Math.cos(omega * t) + (v0 / omega) * Math.sin(omega * t);
    }

    private static double exactVelocity(double t, double x0, double v0, double omega) {
        return -x0 * omega * Math.sin(omega * t) + v0 * Math.cos(omega * t);
    }

    private static void showErrorChart(List<Double> hValues, List<Double> eulerErrors, List<Double> rk4Errors) {
        XYChart chart = new XYChartBuilder()
                .width(900)
                .height(600)
                .title("Accuracy Comparison: Euler vs RK4 (log-log)")
                .xAxisTitle("Step size h (log)")
                .yAxisTitle("Total error (log)")
                .build();

        chart.getStyler().setXAxisLogarithmic(true);
        chart.getStyler().setYAxisLogarithmic(true);

        chart.addSeries("Euler Error", hValues, eulerErrors);
        chart.addSeries("RK4 Error", hValues, rk4Errors);

        new SwingWrapper<>(chart).displayChart();
    }

    private static void showTimeChart(List<Double> hValues, List<Double> eulerTimes, List<Double> rk4Times) {
        XYChart chart = new XYChartBuilder()
                .width(900)
                .height(600)
                .title("Speed Comparison: Euler vs RK4")
                .xAxisTitle("Step size h")
                .yAxisTitle("Execution time (ms)")
                .build();

        chart.addSeries("Euler Time", hValues, eulerTimes);
        chart.addSeries("RK4 Time", hValues, rk4Times);

        new SwingWrapper<>(chart).displayChart();
    }

    private static class Result {
        double totalError;
        double timeMs;

        Result(double totalError, double timeMs) {
            this.totalError = totalError;
            this.timeMs = timeMs;
        }
    }
}