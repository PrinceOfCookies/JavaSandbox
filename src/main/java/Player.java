import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

import java.util.Set;

public class Player {
    private final double startX;
    private final double startY;
    private final double size;
    private final double speed;
    private final TileTexture texture = new TileTexture();

    private double x;
    private double y;
    private boolean wasMovingLastFrame;

    public Player(double startX, double startY, double size, double speed) {
        this.startX = startX;
        this.startY = startY;
        this.size = size;
        this.speed = speed;

        texture.loadFromFile(GameConfig.PLAYER_TEXTURE_PATH);

        reset();
    }

    public void update(Set<KeyCode> keysDown, double deltaTime, TileMap tileMap) {
        double moveAmount = speed * deltaTime;
        boolean movedThisFrame = false;

        double nextX = x;
        double nextY = y;

        if (keysDown.contains(KeyCode.W)) {
            nextY -= moveAmount;
            movedThisFrame = true;
        }

        if (keysDown.contains(KeyCode.S)) {
            nextY += moveAmount;
            movedThisFrame = true;
        }

        if (keysDown.contains(KeyCode.A)) {
            nextX -= moveAmount;
            movedThisFrame = true;
        }

        if (keysDown.contains(KeyCode.D)) {
            nextX += moveAmount;
            movedThisFrame = true;
        }

        // Try X and Y separately so you can slide along water instead of getting stuck
        if (tileMap.canPlayerMoveTo(nextX, y, size)) {
            x = nextX;
        }

        if (tileMap.canPlayerMoveTo(x, nextY, size)) {
            y = nextY;
        }

        if (movedThisFrame) {
            if (GameConfig.DEBUG_MOVEMENT) {
                System.out.println(
                    "Player moving: dt="
                    + deltaTime
                    + " pos="
                    + Math.round(x)
                    + ","
                    + Math.round(y)
                    + " keys="
                    + keysDown
                );
            } else if (!wasMovingLastFrame) {
                System.out.println(
                    "Player moving: "
                    + Math.round(x)
                    + ","
                    + Math.round(y)
                );
            }
        }

        wasMovingLastFrame = movedThisFrame;
    }

    public void reset() {
        x = startX;
        y = startY;
        wasMovingLastFrame = false;
    }

    public void center(double worldWidth, double worldHeight) {
        double maxX = Math.max(0, worldWidth - size);
        double maxY = Math.max(0, worldHeight - size);

        x = MathUtil.clamp((worldWidth / 2) - (size / 2), 0, maxX);
        y = MathUtil.clamp((worldHeight / 2) - (size / 2), 0, maxY);
        wasMovingLastFrame = false;
    }

    public void render(GraphicsContext graphics, Palette palette, double cameraX, double cameraY) {
        texture.render(
            graphics,
            palette,
            x - cameraX,
            y - cameraY,
            size
        );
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