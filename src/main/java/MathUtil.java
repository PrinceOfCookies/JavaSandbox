public final class MathUtil {
    private MathUtil() {
        // No instances
    }

    public static double clamp(double value, double min, double max) {
        if (max < min) {
            return min;
        }

        return Math.max(min, Math.min(value, max));
    }
}
