package app;

import input.InputModule;
import input.SimulationConfig;
import java.util.Scanner;

public class InputModuleTestApp {

    public static void main(String[] args) {

//SIMULATE USER INPUT BY CREATING A STRING WITH THE EXPECTED INPUT VALUES
        String fakeInput = String.join("\n",
                "sir",
                "euler",
                "3.5",
                "1.5",
                "0.001",
                "0.989",
                "0.001",
                "0.0",
                "0.0",
                "10.2",
                "0.2"
        );
//THIS SCANNER READS FROM THE STRING INSTEAD OF SYSTEM.IN, ALLOWING US TO TEST WITHOUT USER INTERACTION
        Scanner scanner = new Scanner(fakeInput);
        
//CREATE AN INSTANCE OF THE INPUT MODULE AND READ THE CONFIGURATION
        InputModule inputModule = new InputModule(scanner);
        SimulationConfig config = inputModule.readConfig();

//PRINT OUT THE CONFIG TO VERIFY IT WAS READ CORRECTLY
        System.out.println("TEST RESULT");
        System.out.println("Model: " + config.getModelName());
        System.out.println("Solver: " + config.getSolverName());

        System.out.print("Parameters: ");
        for (double p : config.getParameters()) {
            System.out.print(p + " ");
        }
        System.out.println();

        System.out.print("Initial state: ");
        for (double v : config.getInitialState()) {
            System.out.print(v + " ");
        }
        System.out.println();

        System.out.println("t0: " + config.getT0());
        System.out.println("tEnd: " + config.getTEnd());
        System.out.println("step size: " + config.getStepSize());
    }
}