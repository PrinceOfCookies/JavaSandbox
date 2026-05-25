import javafx.scene.canvas.GraphicsContext;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TileTexture {
    private int[][] pixels = new int[0][0];

    public void loadFromFile(String filePath) {
        Path path = Path.of(filePath);

        try {
            List<String> lines = Files.readAllLines(path);
            List<String> contentLines = new ArrayList<>();

            for (String line : lines) {
                String cleanLine = line.trim();

                if (cleanLine.isEmpty()) {
                    continue;
                }

                if (cleanLine.startsWith("#") || cleanLine.startsWith("//")) {
                    continue;
                }

                if (!cleanLine.isEmpty()) {
                    contentLines.add(cleanLine);
                }
            }

            int height = contentLines.size();
            int width = height > 0 ? contentLines.get(0).trim().split("\\s+").length : 0;

            int[][] loadedPixels = new int[height][width];

            for (int y = 0; y < height; y++) {
                String[] parts = contentLines.get(y).trim().split("\\s+");

                for (int x = 0; x < width; x++) {
                    loadedPixels[y][x] = Integer.parseInt(parts[x]);
                }
            }

            pixels = loadedPixels;

            System.out.println("Loaded texture: " + filePath);
        } catch (IOException error) {
            pixels = new int[0][0];
            System.out.println("Failed to load texture: " + filePath + " | " + error.getMessage());
        }
    }

    public void render(GraphicsContext graphics, Palette palette, double x, double y, double size) {
        if (pixels.length == 0 || pixels[0].length == 0) {
            return;
        }

        double pixelWidth = size / pixels[0].length;
        double pixelHeight = size / pixels.length;

        for (int pixelY = 0; pixelY < pixels.length; pixelY++) {
            for (int pixelX = 0; pixelX < pixels[pixelY].length; pixelX++) {
                graphics.setFill(palette.getColor(pixels[pixelY][pixelX]));
                graphics.fillRect(
                    x + (pixelX * pixelWidth),
                    y + (pixelY * pixelHeight),
                    pixelWidth,
                    pixelHeight
                );
            }
        }
    }
}
