import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// base class
public class Main extends Application {
    @Override
    public void start(Stage stage) {
        Button button = new Button("Click me");

        // like doClick except.,. java
        button.setOnAction(event -> {
            button.setText("Clicked!");
        });

        // A box with 10px margin between items
        VBox layout = new VBox(10);

        layout.getChildren().add(button);

        // 400x300 window
        Scene scene = new Scene(layout, 400, 300);

        stage.setTitle("My First Java UI");

        stage.setScene(scene);

        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}