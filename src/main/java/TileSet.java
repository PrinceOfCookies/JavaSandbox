import javafx.scene.canvas.GraphicsContext;

import java.util.HashMap;
import java.util.Map;

public class TileSet {
    private final Map<TileType, TileTexture> textures = new HashMap<>();
    private final Palette palette;

    public TileSet(Palette palette) {
        this.palette = palette;
    }

    public void loadTile(TileType tileType, String filePath) {
        TileTexture texture = new TileTexture();
        texture.loadFromFile(filePath);

        textures.put(tileType, texture);
    }

    public void renderTile(GraphicsContext graphics, TileType tileType, double x, double y, double size) {
        TileTexture texture = textures.get(tileType);

        if (texture == null) {
            graphics.setFill(GameConfig.OUTSIDE_AREA_COLOR);
            graphics.fillRect(x, y, size, size);
            return;
        }

        texture.render(graphics, palette, x, y, size);
    }
}
