import javafx.scene.canvas.GraphicsContext;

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
                .map(line -> line.replaceAll("\\s+", ""))
                .mapToInt(String::length)
                .max()
                .orElse(0);

            char[][] loadedTiles = new char[height][width];

            for (int y = 0; y < height; y++) {
                String compactLine = lines.get(y).replaceAll("\\s+", "");

                for (int x = 0; x < width; x++) {
                    loadedTiles[y][x] = x < compactLine.length() ? compactLine.charAt(x) : ' ';
                }
            }

            tiles = loadedTiles;

            System.out.println("Map load succeeded: " + width + "x" + height);
        } catch (IOException error) {
            tiles = new char[0][0];
            System.out.println("Map load failed: " + error.getMessage());
        }
    }

    public void render(GraphicsContext graphics, TileSet tileSet, double cameraX, double cameraY) {
        for (int y = 0; y < tiles.length; y++) {
            for (int x = 0; x < tiles[y].length; x++) {
                tileSet.renderTile(
                    graphics,
                    tiles[y][x],
                    (x * tileSize) - cameraX,
                    (y * tileSize) - cameraY,
                    tileSize
                );
            }
        }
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

    public boolean canPlayerMoveTo(double x, double y, double size) {
        if (size <= 0) {
            return false;
        }

        double rightEdge = x + size - 0.0001;
        double bottomEdge = y + size - 0.0001;

        int leftTile = (int) Math.floor(x / tileSize);
        int rightTile = (int) Math.floor(rightEdge / tileSize);
        int topTile = (int) Math.floor(y / tileSize);
        int bottomTile = (int) Math.floor(bottomEdge / tileSize);

        for (int tileY = topTile; tileY <= bottomTile; tileY++) {
            for (int tileX = leftTile; tileX <= rightTile; tileX++) {
                if (!isWalkableAt(tileX, tileY)) {
                    return false;
                }
            }
        }

        return true;
    }

    public boolean isWalkableAt(int tileX, int tileY) {
        if (tileY < 0 || tileY >= tiles.length) {
            return false;
        }

        if (tileX < 0 || tileX >= tiles[tileY].length) {
            return false;
        }

        char tile = tiles[tileY][tileX];

        return tile == '0' || tile == '2';
    }
}
