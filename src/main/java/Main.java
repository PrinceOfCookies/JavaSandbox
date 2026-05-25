import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.HashSet;
import java.util.Set;

// base class
public class Main extends Application {
    // Stays in namespace, can't be reassigned
    private final Set<KeyCode> keysDown = new HashSet<>();

    // Woo have to type, kinda why i stayed away from TypeScript but honestly, would be good to learn :shrug:
    private Canvas canvas;
    private GraphicsContext graphics;
    private Label statusLabel;

    // Position relative to the canvas size, on a 200x200 canvas, 84x84 would visually center a 32px player
    private double playerX = 84;
    private double playerY = 84;
    private final double playerSize = 32; // Player size in px
    private final double playerSpeed = 220; // Pixels moved per second

    @Override
    public void start(Stage stage) {
        BorderPane root = createLayout();

        Scene scene = new Scene(root, 900, 600);

        setupInput(scene);
        startGameLoop();

        stage.setTitle("Systems Sandbox");
        stage.setScene(scene);
        stage.show();

        root.requestFocus();

        System.out.println("App started");
    }

    private BorderPane createLayout() {
        BorderPane root = new BorderPane();

        canvas = new Canvas(650, 500);
        graphics = canvas.getGraphicsContext2D();

        VBox sidePanel = createSidePanel();
        HBox bottomPanel = createBottomPanel();

        root.setCenter(canvas);
        root.setLeft(sidePanel);
        root.setBottom(bottomPanel);

        return root;
    }

    private VBox createSidePanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));

        Button resetButton = new Button("Reset Player");
        resetButton.setOnAction(event -> {
            System.out.println("Reset clicked");
            resetPlayer();
            rootFocusHack(resetButton);
        });

        Button centerButton = new Button("Center Player");
        centerButton.setOnAction(event -> {
            System.out.println("Center clicked");
            centerPlayer();
            rootFocusHack(centerButton);
        });

        panel.getChildren().addAll(resetButton, centerButton);

        return panel;
    }

    private HBox createBottomPanel() {
        HBox panel = new HBox(10);
        panel.setPadding(new Insets(10));

        statusLabel = new Label("Position: 0, 0");

        panel.getChildren().add(statusLabel);

        return panel;
    }

    private void setupInput(Scene scene) {
        scene.setOnKeyPressed(event -> {
            keysDown.add(event.getCode());
            System.out.println("Key down: " + event.getCode());
        });

        scene.setOnKeyReleased(event -> {
            keysDown.remove(event.getCode());
            System.out.println("Key up: " + event.getCode());
        });
    }

    private void startGameLoop() {
        AnimationTimer timer = new AnimationTimer() {
            private long lastTime = 0;

            @Override
            public void handle(long now) {
                if (lastTime == 0) {
                    lastTime = now;
                    return;
                }

                // Converts JavaFX nano time to seconds, because speed is pixels per second
                double deltaTime = (now - lastTime) / 1_000_000_000.0;
                lastTime = now;

                update(deltaTime);
                render();
            }
        };

        timer.start();
    }

    private void update(double deltaTime) {
        updatePlayer(deltaTime);
        updateStatusText();
    }

    private void updatePlayer(double deltaTime) {
        double moveAmount = playerSpeed * deltaTime;

        if (keysDown.contains(KeyCode.W)) {
            playerY -= moveAmount;
        }

        if (keysDown.contains(KeyCode.S)) {
            playerY += moveAmount;
        }

        if (keysDown.contains(KeyCode.A)) {
            playerX -= moveAmount;
        }

        if (keysDown.contains(KeyCode.D)) {
            playerX += moveAmount;
        }
    }

    private void render() {
        clearCanvas();
        drawPlayer();
    }

    private void clearCanvas() {
        graphics.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }

    private void drawPlayer() {
        graphics.fillRect(playerX, playerY, playerSize, playerSize);
    }

    private void updateStatusText() {
        statusLabel.setText("Position: " + Math.round(playerX) + ", " + Math.round(playerY));
    }

    private void resetPlayer() {
        playerX = 100;
        playerY = 100;
    }

    private void centerPlayer() {
        playerX = (canvas.getWidth() / 2) - (playerSize / 2);
        playerY = (canvas.getHeight() / 2) - (playerSize / 2);
    }
    private void rootFocusHack(Button button) {
        button.getScene().getRoot().requestFocus();
    }

    public static void main(String[] args) {
        launch(args);
    }
}