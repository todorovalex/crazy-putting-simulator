package testsystems.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;


public class TestModelsController {
    @FXML private TextField loktaPreyBirthRate;
    @FXML private TextField loktaPredationRate;
    @FXML private TextField loktaPredatorDeathRate;
    @FXML private TextField loktaPredatorReproductionRate;

    @FXML
    private void handleClick() {
        System.out.println("Button clicked!");
    }

    @FXML
    private void handleLoktaVoltera() {
        System.out.println("LoktaVoltera model selected!");
    }

    @FXML
    private void handleFitzhughNagumo() {
        System.out.println("Fitzhugh-Nagumo model selected!");
    }

    @FXML
    private void handleSIR() {
        System.out.println("SIR model selected!");
    }


}
