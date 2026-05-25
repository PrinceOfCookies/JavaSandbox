import javafx.scene.input.KeyCode;

import java.util.Set;

public class Player {
    private final double startX;
    private final double startY;
    private final double size;
    private final double speed;

    private double x;
    private double y;

    public Player(double startX, double startY, double size, double speed) {
        this.startX = startX;
        this.startY = startY;
        this.size = size;
        this.speed = speed;

        reset();
    }

    public void update(Set<KeyCode> keysDown, double deltaTime, double worldWidth, double worldHeight) {
        double moveAmount = speed * deltaTime;

        if (keysDown.contains(KeyCode.W)) {
            y -= moveAmount;
        }

        if (keysDown.contains(KeyCode.S)) {
            y += moveAmount;
        }

        if (keysDown.contains(KeyCode.A)) {
            x -= moveAmount;
        }

        if (keysDown.contains(KeyCode.D)) {
            x += moveAmount;
        }

        // Stop the player from leaving the playable area
        x = MathUtil.clamp(x, 0, worldWidth - size);
        y = MathUtil.clamp(y, 0, worldHeight - size);
    }

    public void reset() {
        x = startX;
        y = startY;
    }

    public void center(double worldWidth, double worldHeight) {
        x = (worldWidth / 2) - (size / 2);
        y = (worldHeight / 2) - (size / 2);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getSize() {
        return size;
    }

    public double getSpeed() {
        return speed;
    }
}
