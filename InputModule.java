package input;

import java.util.Scanner;

public class InputModule {

    private final Scanner scanner;

    public InputModule() {
        this(new Scanner(System.in));
    }

    public InputModule(Scanner scanner) {
        this.scanner = scanner;
    }

    public SimulationConfig readConfig() {
        System.out.println("Choose model: lotka / sir / fitzhugh");
        String modelName = readModelName();

        System.out.println("Choose solver: euler / rk4");
        String solverName = readSolverName();

        double[] parameters = readParametersForModel(modelName);
        double[] initialState = readInitialStateForModel(modelName);

        double t0 = readAnyDoubleWithMessage("Enter start time t0: ");
        double tEnd = readDoubleGreaterThan("Enter end time tEnd: ", t0);
        double stepSize = readStrictlyPositiveDouble("Enter step size h (or dt): ");

        return new SimulationConfig(
                modelName,
                solverName,
                parameters,
                initialState,
                t0,
                tEnd,
                stepSize
        );
    }

    private String readModelName() {
        while (true) {
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("lotka") || input.equals("sir") || input.equals("fitzhugh")) {
                return input;
            }
            System.out.println("Invalid model. Choose: lotka / sir / fitzhugh");
        }
    }

    private String readSolverName() {
        while (true) {
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("euler") || input.equals("rk4")) {
                return input;
            }
            System.out.println("Invalid solver. Choose: euler / rk4");
        }
    }
//DEPENDING ON THE MODEL SELECTED, ASK FOR THE APPROPRIATE PARAMETERS AND INITIAL CONDITIONS

    private double[] readParametersForModel(String modelName) { 
        switch (modelName) {
            case "lotka":
                double alpha = readAnyDoubleWithMessage("Enter alpha: ");
                double beta = readAnyDoubleWithMessage("Enter beta: ");
                double gamma = readAnyDoubleWithMessage("Enter gamma: ");
                double delta = readAnyDoubleWithMessage("Enter delta: ");
                return new double[]{alpha, beta, gamma, delta};

            case "sir":
                double k = readAnyDoubleWithMessage("Enter k: ");
                double gammaSir = readAnyDoubleWithMessage("Enter gamma: ");
                double miu = readAnyDoubleWithMessage("Enter miu: ");
                return new double[]{k, gammaSir, miu};

            case "fitzhugh":
                double a = readAnyDoubleWithMessage("Enter a: ");
                double b = readAnyDoubleWithMessage("Enter b: ");
                double epsilon = readAnyDoubleWithMessage("Enter epsilon: ");
                double iExt = readAnyDoubleWithMessage("Enter Iext: ");
                return new double[]{a, b, epsilon, iExt};

            default:
                throw new IllegalArgumentException("Unknown model: " + modelName);
        }
    }
//
    private double[] readInitialStateForModel(String modelName) {
        switch (modelName) {
            case "lotka":
                double x0 = readAnyDoubleWithMessage("Enter initial prey x0: ");
                double y0Lotka = readAnyDoubleWithMessage("Enter initial predator y0: ");
                return new double[]{x0, y0Lotka};

            case "sir":
                double s0 = readAnyDoubleWithMessage("Enter initial S0: ");
                double i0 = readAnyDoubleWithMessage("Enter initial I0: ");
                double r0 = readAnyDoubleWithMessage("Enter initial R0: ");
                return new double[]{s0, i0, r0};

            case "fitzhugh":
                double v0 = readAnyDoubleWithMessage("Enter initial V0: ");
                double w0 = readAnyDoubleWithMessage("Enter initial W0: ");
                return new double[]{v0, w0};

            default:
                throw new IllegalArgumentException("Unknown model: " + modelName);
        }
    }
//UTILITY FUNCTIONS TO READ DOUBLES WITH VALIDATION AND ERROR HANDLING

    //FUNCTION TO READ ANY DOUBLE WITH A PROMPT, WITH ERROR HANDLING
    private double readAnyDoubleWithMessage(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again");
            }
        }
    }
    //FUNCTION TO READ A DOUBLE THAT MUST BE STRICTLY POSITIVE, WITH ERROR HANDLING
    private double readStrictlyPositiveDouble(String message) {
        while (true) {
            double value = readAnyDoubleWithMessage(message);
            if (value > 0) {
                return value;
            }
            System.out.println("Step size must be > 0");
        }
    }
    //FUNCTION TO READ A DOUBLE THAT MUST BE GREATER THAN A SPECIFIED VALUE, WITH ERROR HANDLING
    private double readDoubleGreaterThan(String message, double minExclusive) {
        while (true) {
            double value = readAnyDoubleWithMessage(message);
            if (value > minExclusive) {
                return value;
            }
            System.out.println("Value must be greater than " + minExclusive);
        }
    }
}