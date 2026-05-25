import javafx.scene.paint.Color;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Palette {
    private final Map<Integer, Color> colors = new HashMap<>();

    public void loadFromFile(String filePath) {
        try {
            List<String> lines = Files.readAllLines(Path.of(filePath));

            for (String line : lines) {
                String cleanLine = line.split("//")[0].trim();

                if (cleanLine.isEmpty()) {
                    continue;
                }

                String[] parts = cleanLine.split("=");

                if (parts.length != 2) {
                    continue;
                }

                int id = Integer.parseInt(parts[0].trim());
                Color color = Color.web(parts[1].trim());

                colors.put(id, color);
            }

            System.out.println("Loaded palette with " + colors.size() + " colors");
        } catch (IOException error) {
            System.out.println("Failed to load palette: " + error.getMessage());
        }
    }

    public Color getColor(int id) {
        return colors.getOrDefault(id, Color.BLACK);
    }
}