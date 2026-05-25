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
import javafx.scene.paint.Color;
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

    // Position relative to the world, not the screen
    private double playerX = 84;
    private double playerY = 84;

    private final double playerSize = 32; // Player size in px
    private final double playerSpeed = 220; // Pixels moved per second

    // Playable area size, anything outside this is just void/background
    private final double worldWidth = 2000;
    private final double worldHeight = 2000;

    // Size of each grid square, just so movement is actually visible
    private final double gridSize = 64;

    // Camera position in world space
    private double cameraX = 0;
    private double cameraY = 0;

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

        // Main render area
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

        // Padding inside the panel
        panel.setPadding(new Insets(10));

        Button resetButton = new Button("Reset Player");

        resetButton.setOnAction(event -> {
            System.out.println("Reset clicked");

            resetPlayer();

            // Buttons steal focus from movement input
            rootFocusHack(resetButton);
        });

        Button centerButton = new Button("Center Player");

        centerButton.setOnAction(event -> {
            System.out.println("Center clicked");

            centerPlayer();

            rootFocusHack(centerButton);
        });

        panel.getChildren().addAll(
            resetButton,
            centerButton
        );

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
                // First frame setup
                if (lastTime == 0) {
                    lastTime = now;
                    return;
                }

                // Converts nanoseconds into seconds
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
        updateCamera();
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

        // Stop the player from leaving the playable area
        playerX = clamp(playerX, 0, worldWidth - playerSize);
        playerY = clamp(playerY, 0, worldHeight - playerSize);
    }

    private void updateCamera() {
        // Keeps the player centered on screen
        cameraX = playerX - (canvas.getWidth() / 2) + (playerSize / 2);
        cameraY = playerY - (canvas.getHeight() / 2) + (playerSize / 2);
    }

    private void render() {
        clearCanvas();

        drawOutsideArea();
        drawPlayableArea();
        drawGrid();
        drawPlayer();
    }

    private void clearCanvas() {
        graphics.clearRect(
            0,
            0,
            canvas.getWidth(),
            canvas.getHeight()
        );
    }

    private void drawOutsideArea() {
        // Outside area, just pure black
        graphics.setFill(Color.BLACK);

        graphics.fillRect(
            0,
            0,
            canvas.getWidth(),
            canvas.getHeight()
        );
    }

    private void drawPlayableArea() {
        // Playable area, still black but slightly lighter so edges can exist
        graphics.setFill(Color.rgb(8, 8, 8));

        graphics.fillRect(
            -cameraX,
            -cameraY,
            worldWidth,
            worldHeight
        );
    }

    private void drawGrid() {
        // Grid lines in world space, offset by camera
        graphics.setStroke(Color.rgb(35, 35, 35));
        graphics.setLineWidth(1);

        double startX = Math.floor(cameraX / gridSize) * gridSize;
        double endX = cameraX + canvas.getWidth();

        for (double x = startX; x <= endX; x += gridSize) {
            double screenX = x - cameraX;

            graphics.strokeLine(
                screenX,
                -cameraY,
                screenX,
                worldHeight - cameraY
            );
        }

        double startY = Math.floor(cameraY / gridSize) * gridSize;
        double endY = cameraY + canvas.getHeight();

        for (double y = startY; y <= endY; y += gridSize) {
            double screenY = y - cameraY;

            graphics.strokeLine(
                -cameraX,
                screenY,
                worldWidth - cameraX,
                screenY
            );
        }
    }

    private void drawPlayer() {
        // Player color
        graphics.setFill(Color.GRAY);

        // Draw relative to camera position
        graphics.fillRect(
            playerX - cameraX,
            playerY - cameraY,
            playerSize,
            playerSize
        );
    }

    private void updateStatusText() {
        statusLabel.setText(
            "Position: "
            + Math.round(playerX)
            + ", "
            + Math.round(playerY)
            + " | Camera: "
            + Math.round(cameraX)
            + ", "
            + Math.round(cameraY)
        );
    }

    private void resetPlayer() {
        playerX = 84;
        playerY = 84;
    }

    private void centerPlayer() {
        playerX = (worldWidth / 2) - (playerSize / 2);
        playerY = (worldHeight / 2) - (playerSize / 2);
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(value, max));
    }

    private void rootFocusHack(Button button) {
        button.getScene().getRoot().requestFocus();
    }

    public static void main(String[] args) {
        launch(args);
    }
}