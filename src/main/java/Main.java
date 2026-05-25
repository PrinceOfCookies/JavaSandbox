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
    private BorderPane root;
    private Canvas canvas;
    private GraphicsContext graphics;
    private Label statusLabel;

    private Palette palette;
    private TileSet tileSet;
    private TileMap tileMap;

    private final Player player = new Player(
        GameConfig.PLAYER_START_X,
        GameConfig.PLAYER_START_Y,
        GameConfig.PLAYER_SIZE,
        GameConfig.PLAYER_SPEED
    );

    // Camera position in world space
    private double cameraX = 0;
    private double cameraY = 0;

    @Override
    public void start(Stage stage) {
        root = createLayout();
        root.setFocusTraversable(true);

        Scene scene = new Scene(root, GameConfig.SCENE_WIDTH, GameConfig.SCENE_HEIGHT);

        palette = new Palette();
        palette.loadFromFile(GameConfig.PALETTE_PATH);

        tileSet = new TileSet(palette);
        tileSet.loadTile(TileType.GRASS, GameConfig.GRASS_TEXTURE_PATH);
        tileSet.loadTile(TileType.PATH, GameConfig.PATH_TEXTURE_PATH);
        tileSet.loadTile(TileType.WATER, GameConfig.WATER_TEXTURE_PATH);

        tileMap = new TileMap(GameConfig.TILE_SIZE);
        tileMap.loadFromFile(GameConfig.MAP_PATH);

        setupInput(scene);

        stage.setTitle("Systems Sandbox");
        stage.setScene(scene);
        stage.show();

        root.requestFocus();

        startGameLoop();

        System.out.println("App started");
    }

    private BorderPane createLayout() {
        BorderPane layout = new BorderPane();

        // Main render area
        canvas = new Canvas(GameConfig.CANVAS_WIDTH, GameConfig.CANVAS_HEIGHT);
        graphics = canvas.getGraphicsContext2D();

        VBox sidePanel = createSidePanel();
        HBox bottomPanel = createBottomPanel();

        layout.setCenter(canvas);
        layout.setLeft(sidePanel);
        layout.setBottom(bottomPanel);

        return layout;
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
            returnFocusToRoot();
        });

        Button centerButton = new Button("Center Player");

        centerButton.setOnAction(event -> {
            System.out.println("Center clicked");

            player.center(tileMap.getWorldWidth(), tileMap.getWorldHeight());

            returnFocusToRoot();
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

        statusLabel = new Label(
            "Player: "
            + Math.round(player.getX())
            + ", "
            + Math.round(player.getY())
        );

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
        player.update(keysDown, deltaTime, tileMap);
        updateCamera();
        updateStatusText();
    }

    private void updateCamera() {
        // Keeps the player centered on screen
        cameraX = player.getX() + (player.getSize() / 2) - (canvas.getWidth() / 2);
        cameraY = player.getY() + (player.getSize() / 2) - (canvas.getHeight() / 2);
    }

    private void render() {
        clearCanvas();

        drawOutsideArea();

        if (tileMap != null && tileSet != null) {
            tileMap.render(graphics, tileSet, cameraX, cameraY);
        }

        if (palette != null) {
            player.render(graphics, palette, cameraX, cameraY);
        }

        drawDebugOverlay();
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

    private void drawDebugOverlay() {
        graphics.setFill(GameConfig.HUD_BG_COLOR);
        graphics.fillRect(10, 10, 330, 74);

        graphics.setFill(GameConfig.HUD_TEXT_COLOR);
        graphics.fillText(
            "Player: "
            + Math.round(player.getX())
            + ", "
            + Math.round(player.getY()),
            20,
            30
        );

        graphics.fillText(
            "Camera: "
            + Math.round(cameraX)
            + ", "
            + Math.round(cameraY),
            20,
            48
        );

        graphics.fillText(
            "Map: "
            + Math.round(tileMap == null ? 0 : tileMap.getWorldWidth())
            + " x "
            + Math.round(tileMap == null ? 0 : tileMap.getWorldHeight()),
            20,
            66
        );
    }

    private void updateStatusText() {
        statusLabel.setText(
            "Player: "
            + Math.round(player.getX())
            + ", "
            + Math.round(player.getY())
            + " | Camera: "
            + Math.round(cameraX)
            + ", "
            + Math.round(cameraY)
            + " | Map: "
            + Math.round(tileMap == null ? 0 : tileMap.getWorldWidth())
            + " x "
            + Math.round(tileMap == null ? 0 : tileMap.getWorldHeight())
        );
    }

    private void returnFocusToRoot() {
        if (root != null) {
            root.requestFocus();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
