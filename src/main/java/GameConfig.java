import javafx.scene.paint.Color;

public final class GameConfig {
    private GameConfig() {
        // No instances
    }

    public static final double SCENE_WIDTH = 900;
    public static final double SCENE_HEIGHT = 600;

    public static final double CANVAS_WIDTH = 650;
    public static final double CANVAS_HEIGHT = 500;

    public static final double TILE_SIZE = 64;

    public static final String MAP_PATH = "maps/test.txt";
    public static final String PALETTE_PATH = "assets/palette.txt";
    public static final String PLAYER_TEXTURE_PATH = "assets/player.txt";

    public static final String GRASS_TEXTURE_PATH = "assets/tiles/grass.txt";
    public static final String WATER_TEXTURE_PATH = "assets/tiles/water.txt";
    public static final String PATH_TEXTURE_PATH = "assets/tiles/path.txt";

    public static final double PLAYER_START_X = 84;
    public static final double PLAYER_START_Y = 84;
    public static final double PLAYER_SIZE = 32;
    public static final double PLAYER_SPEED = 220;

    public static final boolean DEBUG_MOVEMENT = false;

    public static final Color OUTSIDE_AREA_COLOR = Color.BLACK;
    public static final Color HUD_BG_COLOR = Color.rgb(0, 0, 0, 0.55);
    public static final Color HUD_TEXT_COLOR = Color.WHITE;
    public static final Color PLAYER_COLOR = Color.GRAY;
}
