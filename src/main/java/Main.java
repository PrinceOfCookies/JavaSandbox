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

    private final Player player = new Player(84, 84, 32, 220);

    // Camera position in world space
    private double cameraX = 0;
    private double cameraY = 0;

    @Override
    public void start(Stage stage) {
        BorderPane root = createLayout();

        Scene scene = new Scene(root, GameConfig.SCENE_WIDTH, GameConfig.SCENE_HEIGHT);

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
        canvas = new Canvas(GameConfig.CANVAS_WIDTH, GameConfig.CANVAS_HEIGHT);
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

            player.reset();

            // Buttons steal focus from movement input
            rootFocusHack(resetButton);
        });

        Button centerButton = new Button("Center Player");

        centerButton.setOnAction(event -> {
            System.out.println("Center clicked");

            player.center(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);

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
        player.update(keysDown, deltaTime, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        updateCamera();
        updateStatusText();
    }

    private void updateCamera() {
        // Keeps the player centered on screen
        cameraX = player.getX() - (canvas.getWidth() / 2) + (player.getSize() / 2);
        cameraY = player.getY() - (canvas.getHeight() / 2) + (player.getSize() / 2);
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
        graphics.setFill(GameConfig.OUTSIDE_AREA_COLOR);

        graphics.fillRect(
            0,
            0,
            canvas.getWidth(),
            canvas.getHeight()
        );
    }

    private void drawPlayableArea() {
        // Playable area, still black but slightly lighter so edges can exist
        graphics.setFill(GameConfig.PLAYABLE_AREA_COLOR);

        graphics.fillRect(
            -cameraX,
            -cameraY,
            GameConfig.WORLD_WIDTH,
            GameConfig.WORLD_HEIGHT
        );
    }

    private void drawGrid() {
        // Grid lines in world space, offset by camera
        graphics.setStroke(GameConfig.GRID_COLOR);
        graphics.setLineWidth(1);

        double startX = Math.floor(cameraX / GameConfig.GRID_SIZE) * GameConfig.GRID_SIZE;
        double endX = cameraX + canvas.getWidth();

        for (double x = startX; x <= endX; x += GameConfig.GRID_SIZE) {
            double screenX = x - cameraX;

            graphics.strokeLine(
                screenX,
                -cameraY,
                screenX,
                GameConfig.WORLD_HEIGHT - cameraY
            );
        }

        double startY = Math.floor(cameraY / GameConfig.GRID_SIZE) * GameConfig.GRID_SIZE;
        double endY = cameraY + canvas.getHeight();

        for (double y = startY; y <= endY; y += GameConfig.GRID_SIZE) {
            double screenY = y - cameraY;

            graphics.strokeLine(
                -cameraX,
                screenY,
                GameConfig.WORLD_WIDTH - cameraX,
                screenY
            );
        }
    }

    private void drawPlayer() {
        // Player color
        graphics.setFill(GameConfig.PLAYER_COLOR);

        // Draw relative to camera position
        graphics.fillRect(
            player.getX() - cameraX,
            player.getY() - cameraY,
            player.getSize(),
            player.getSize()
        );
    }

    private void updateStatusText() {
        statusLabel.setText(
            "Position: "
            + Math.round(player.getX())
            + ", "
            + Math.round(player.getY())
            + " | Camera: "
            + Math.round(cameraX)
            + ", "
            + Math.round(cameraY)
        );
    }

    private void rootFocusHack(Button button) {
        button.getScene().getRoot().requestFocus();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
