package input;

public class SimulationConfig {
    private final String modelName;
    private final String solverName;
    private final double[] parameters;
    private final double[] initialState;
    private final double t0;
    private final double tEnd;
    private final double stepSize;
    
//CONSTRUCTOR
    public SimulationConfig(String modelName, String solverName, double[] parameters, double[] initialState, double t0, double tEnd, double stepSize) {
        this.modelName = modelName;
        this.solverName = solverName;
        this.parameters = parameters;
        this.initialState = initialState;
        this.t0 = t0;
        this.tEnd = tEnd;
        this.stepSize = stepSize;
    }

//GETTERS FOR ALL FIELDS
    public String getModelName() {
        return modelName;
    }

    public String getSolverName() {
        return solverName;
    }

    public double[] getParameters() {
        return parameters;
    }

    public double[] getInitialState() {
        return initialState;
    }

    public double getT0() {
        return t0;
    }

    public double getTEnd() {
        return tEnd;
    }

    public double getStepSize() {
        return stepSize;
    }

    public double getDt() {
        return stepSize;
    }

    public double getH() {
        return stepSize;
    }

}