import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class TileMap {
    private char[][] tiles = new char[0][0];

    private final double tileSize;

    public TileMap(double tileSize) {
        this.tileSize = tileSize;
    }

    public void loadFromFile(String filePath) {
        Path path = Path.of(filePath);
        System.out.println("Map load started: " + path.toAbsolutePath());

        try {
            List<String> lines = Files.readAllLines(path);

            int height = lines.size();
            int width = lines.stream()
                .mapToInt(String::length)
                .max()
                .orElse(0);

            char[][] loadedTiles = new char[height][width];

            for (int y = 0; y < height; y++) {
                String line = lines.get(y);

                for (int x = 0; x < width; x++) {
                    loadedTiles[y][x] = x < line.length() ? line.charAt(x) : ' ';
                }
            }

            tiles = loadedTiles;

            System.out.println("Map load succeeded: " + width + "x" + height);
        } catch (IOException error) {
            tiles = new char[0][0];
            System.out.println("Map load failed: " + error.getMessage());
        }
    }

    public void render(GraphicsContext graphics, double cameraX, double cameraY) {
        for (int y = 0; y < tiles.length; y++) {
            for (int x = 0; x < tiles[y].length; x++) {
                graphics.setFill(getTileColor(tiles[y][x]));

                graphics.fillRect(
                    (x * tileSize) - cameraX,
                    (y * tileSize) - cameraY,
                    tileSize,
                    tileSize
                );
            }
        }
    }

    public boolean isWalkableAt(double worldX, double worldY) {
        int tileX = (int) (worldX / tileSize);
        int tileY = (int) (worldY / tileSize);
    
        if (tileY < 0 || tileY >= tiles.length) {
            return false;
        }
    
        if (tileX < 0 || tileX >= tiles[tileY].length) {
            return false;
        }
    
        char tile = tiles[tileY][tileX];
    
        // 1 = water, so not walkable
        return tile != '1';
    }
    
    public boolean canPlayerMoveTo(double x, double y, double size) {
        return isWalkableAt(x, y)
            && isWalkableAt(x + size - 1, y)
            && isWalkableAt(x, y + size - 1)
            && isWalkableAt(x + size - 1, y + size - 1);
    }

    public double getWorldWidth() {
        if (tiles.length == 0) {
            return 0;
        }

        return tiles[0].length * tileSize;
    }

    public double getWorldHeight() {
        return tiles.length * tileSize;
    }

    private Color getTileColor(char tile) {
        if (tile == '0') {
            return Color.GREEN;
        }

        if (tile == '1') {
            return Color.BLUE;
        }

        if (tile == '2') {
            return Color.SADDLEBROWN;
        }

        return Color.BLACK;
    }
}
