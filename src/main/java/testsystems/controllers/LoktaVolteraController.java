package testsystems.controllers;

import java.util.ArrayList;
import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import testsystems.ode.solvers.EulerSolver;
import testsystems.ode.solvers.ODESolver;
import testsystems.ode.solvers.RK4Solver;
import testsystems.ode.systems.LotkaVolterra;

public class LoktaVolteraController {
    @FXML private TextField loktaPreyBirthRate;
    @FXML private TextField loktaPredationRate;
    @FXML private TextField loktaPredatorDeathRate;
    @FXML private TextField loktaPredatorReproductionRate;
    @FXML private TextField loktaInitialPrey;
    @FXML private TextField loktaInitialPredator;
    @FXML private Slider timeStepSlider;
    @FXML private Slider cyclesSlider;
    @FXML private BarChart<String, Number> computeTimeChart;
    @FXML private ScatterChart<Number, Number> phaseSpaceChart;
    @FXML private LineChart<Number, Number> driftChart;
    
    private ODESolver currentSolver = new EulerSolver();
    
    
    @FXML
    private void handleEuler() {
        currentSolver = new EulerSolver();
        System.out.println("Euler method selected!");
    }

    @FXML
    private void handleRungeKutta() {
        currentSolver = new RK4Solver();
        System.out.println("Runge-Kutta method selected!");
    }

    @FXML
    private void handleInput() {
        try {
            double preyBirthRate = Double.parseDouble(loktaPreyBirthRate.getText());
            double predationRate = Double.parseDouble(loktaPredationRate.getText());
            double predatorDeathRate = Double.parseDouble(loktaPredatorDeathRate.getText());
            double predatorReproductionRate = Double.parseDouble(loktaPredatorReproductionRate.getText());

            System.out.println("Lokta-Volterra Parameters:");
            System.out.println("Prey Birth Rate: " + preyBirthRate);
            System.out.println("Predation Rate: " + predationRate);
            System.out.println("Predator Death Rate: " + predatorDeathRate);
            System.out.println("Predator Reproduction Rate: " + predatorReproductionRate);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter valid numbers.");
        }
    }

    @FXML
    private void handleReset() {
        loktaPreyBirthRate.clear();
        loktaPredationRate.clear();
        loktaPredatorDeathRate.clear();
        loktaPredatorReproductionRate.clear();
        loktaInitialPrey.clear();
        loktaInitialPredator.clear();
        timeStepSlider.setValue(0.1);
        cyclesSlider.setValue(100);
        computeTimeChart.getData().clear();
        phaseSpaceChart.getData().clear();
        driftChart.getData().clear();
        
        System.out.println("Inputs reset!");
    }

    @FXML
    private void handleRunSimulation() {
        try {
            double alpha = Double.parseDouble(loktaPreyBirthRate.getText());
            double beta = Double.parseDouble(loktaPredationRate.getText());
            double gamma = Double.parseDouble(loktaPredatorDeathRate.getText());
            double delta = Double.parseDouble(loktaPredatorReproductionRate.getText());
            double initialPrey = Double.parseDouble(loktaInitialPrey.getText());
            double initialPred = Double.parseDouble(loktaInitialPredator.getText());
            double step = timeStepSlider.getValue();
            int cycles = (int) cyclesSlider.getValue();

            LotkaVolterra system = new LotkaVolterra(alpha, beta, gamma, delta);
            double[] u = {initialPrey, initialPred};

            // Clear previous data
            computeTimeChart.getData().clear();
            phaseSpaceChart.getData().clear();
            driftChart.getData().clear();

            // Compute time for different step sizes
            double[] stepSizes = {0.01, 0.05, 0.1, 0.2, 0.5, 1.0};
            XYChart.Series<String, Number> eulerSeries = new XYChart.Series<>();
            eulerSeries.setName("Euler");
            XYChart.Series<String, Number> rk4Series = new XYChart.Series<>();
            rk4Series.setName("RK4");

            for (double h : stepSizes) {
                // Euler
                long start = System.nanoTime();
                double[] u_temp = {initialPrey, initialPred};
                for (int i = 0; i < 100; i++) {
                    u_temp = new EulerSolver().step(system, u_temp, h);
                }
                long end = System.nanoTime();
                double timeEuler = (end - start) / 1e6; // ms
                eulerSeries.getData().add(new XYChart.Data<>(String.valueOf(h), timeEuler));

                // RK4
                start = System.nanoTime();
                u_temp = new double[]{initialPrey, initialPred};
                for (int i = 0; i < 100; i++) {
                    u_temp = new RK4Solver().step(system, u_temp, h);
                }
                end = System.nanoTime();
                double timeRK4 = (end - start) / 1e6;
                rk4Series.getData().add(new XYChart.Data<>(String.valueOf(h), timeRK4));
            }
            computeTimeChart.getData().addAll(eulerSeries, rk4Series);

            // Run simulation for phase space and drift
            List<Double> times = new ArrayList<>();
            List<Double> preys = new ArrayList<>();
            List<Double> preds = new ArrayList<>();
            List<Double> driftXs = new ArrayList<>();
            List<Double> driftYs = new ArrayList<>();
            double t = 0;
            for (int i = 0; i < cycles; i++) {
                times.add(t);
                preys.add(u[0]);
                preds.add(u[1]);
                double[] deriv = system.computeDerivatives(u);
                driftXs.add(deriv[0]);
                driftYs.add(deriv[1]);
                u = currentSolver.step(system, u, step);
                t += step; 
            }

            // Phase space
            XYChart.Series<Number, Number> phaseSeries = new XYChart.Series<>();
            phaseSeries.setName("Trajectory");
            for (int i = 0; i < preys.size(); i++) {
                phaseSeries.getData().add(new XYChart.Data<>(preys.get(i), preds.get(i)));
            }
            phaseSpaceChart.getData().add(phaseSeries);

            // Time series -> Drift
            XYChart.Series<Number, Number> driftXSeries = new XYChart.Series<>();
            driftXSeries.setName("dPrey/dt");
            XYChart.Series<Number, Number> driftYSeries = new XYChart.Series<>();
            driftYSeries.setName("dPredator/dt");
            for (int i = 0; i < times.size(); i++) {
                driftXSeries.getData().add(new XYChart.Data<>(times.get(i), driftXs.get(i)));
                driftYSeries.getData().add(new XYChart.Data<>(times.get(i), driftYs.get(i)));
            }
            driftChart.getData().addAll(driftXSeries, driftYSeries);

            System.out.println("Simulation completed.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter valid numbers.");
        } catch (Exception e) {
            System.out.println("Error during simulation: " + e.getMessage());
        }
    }

}
