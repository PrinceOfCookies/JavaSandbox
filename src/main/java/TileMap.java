import javafx.scene.canvas.GraphicsContext;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TileMap {
    private TileType[][] tiles = new TileType[0][0];
    private final double tileSize;

    public TileMap(double tileSize) {
        this.tileSize = tileSize;
    }

    public void loadFromFile(String filePath) {
        Path path = Path.of(filePath);
        System.out.println("Map load started: " + path.toAbsolutePath());

        try {
            List<String> lines = Files.readAllLines(path);
            List<TileType[]> loadedRows = new ArrayList<>();
            int width = 0;

            for (String line : lines) {
                String cleanLine = line.trim();

                if (cleanLine.isEmpty()) {
                    continue;
                }

                TileType[] row = parseRow(cleanLine);
                width = Math.max(width, row.length);
                loadedRows.add(row);
            }

            TileType[][] loadedTiles = new TileType[loadedRows.size()][width];

            for (int y = 0; y < loadedRows.size(); y++) {
                TileType[] row = loadedRows.get(y);

                for (int x = 0; x < width; x++) {
                    loadedTiles[y][x] = x < row.length ? row[x] : null;
                }
            }

            tiles = loadedTiles;

            System.out.println("Map load succeeded: " + width + "x" + loadedRows.size());
        } catch (IOException error) {
            tiles = new TileType[0][0];
            System.out.println("Map load failed: " + error.getMessage());
        }
    }

    private TileType[] parseRow(String line) {
        if (line.chars().anyMatch(Character::isWhitespace)) {
            String[] tokens = line.split("\\s+");
            TileType[] row = new TileType[tokens.length];

            for (int x = 0; x < tokens.length; x++) {
                row[x] = TileType.fromToken(tokens[x]);
            }

            return row;
        }

        TileType[] row = new TileType[line.length()];

        for (int x = 0; x < line.length(); x++) {
            row[x] = TileType.fromId(line.charAt(x));
        }

        return row;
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

        TileType tile = tiles[tileY][tileX];

        return tile != null && tile.isWalkable();
    }
}
