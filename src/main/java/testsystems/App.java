package testsystems;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/testsystems/puttingGameInterface/terrainInputInterface.fxml")
            // getClass().getResource("/testsysteloktaVolteraace.fxml")
        );

        Scene scene = new Scene(loader.load(), 600, 600);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("My JavaFX App");
        stage.setMaximized(true);
        stage.show();
    }

    
    public static void main(String[] args) {
        launch();
    }
}
