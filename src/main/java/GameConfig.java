import javafx.scene.paint.Color;

public final class GameConfig {
    private GameConfig() {
        // No instances
    }

    public static final double SCENE_WIDTH = 900;
    public static final double SCENE_HEIGHT = 600;

    public static final double CANVAS_WIDTH = 650;
    public static final double CANVAS_HEIGHT = 500;

    public static final double WORLD_WIDTH = 2000;
    public static final double WORLD_HEIGHT = 2000;
    public static final double GRID_SIZE = 64;

    public static final Color OUTSIDE_AREA_COLOR = Color.BLACK;
    public static final Color PLAYABLE_AREA_COLOR = Color.rgb(8, 8, 8);
    public static final Color GRID_COLOR = Color.rgb(35, 35, 35);
    public static final Color PLAYER_COLOR = Color.GRAY;
}
