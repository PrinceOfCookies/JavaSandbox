public enum TileType {
    GRASS('0', "assets/tiles/grass.txt", true),
    PATH('1', "assets/tiles/path.txt", true),
    WATER('2', "assets/tiles/water.txt", false);

    private final char id;
    private final String texturePath;
    private final boolean walkable;

    TileType(char id, String texturePath, boolean walkable) {
        this.id = id;
        this.texturePath = texturePath;
        this.walkable = walkable;
    }

    public char getId() {
        return id;
    }

    public String getTexturePath() {
        return texturePath;
    }

    public boolean isWalkable() {
        return walkable;
    }

    public static TileType fromToken(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }

        String normalized = token.trim().toLowerCase();

        return switch (normalized) {
            case "0", "grass" -> GRASS;
            case "1", "path" -> PATH;
            case "2", "water" -> WATER;
            default -> null;
        };
    }

    public static TileType fromId(char id) {
        return switch (id) {
            case '0' -> GRASS;
            case '1' -> PATH;
            case '2' -> WATER;
            default -> null;
        };
    }
}
