package dev.visualcraft;

/** Small time-based animation primitive. Values are independent of frame rate. */
public final class Animation {
    public enum Easing {
        LINEAR, EASE_OUT_CUBIC, EASE_IN_OUT_CUBIC, SMOOTH_STEP;

        public double apply(double t) {
            t = clamp(t, 0.0, 1.0);
            return switch (this) {
                case LINEAR -> t;
                case EASE_OUT_CUBIC -> 1.0 - Math.pow(1.0 - t, 3.0);
                case EASE_IN_OUT_CUBIC -> t < 0.5
                        ? 4.0 * t * t * t
                        : 1.0 - Math.pow(-2.0 * t + 2.0, 3.0) / 2.0;
                case SMOOTH_STEP -> t * t * (3.0 - 2.0 * t);
            };
        }
    }

    private double from;
    private double to;
    private double value;
    private long startedAt;
    private long durationMs;
    private Easing easing;

    public Animation(double initialValue) {
        this.from = initialValue;
        this.to = initialValue;
        this.value = initialValue;
        this.easing = Easing.EASE_OUT_CUBIC;
    }

    public void animateTo(double target, long durationMs, Easing easing) {
        this.from = value;
        this.to = target;
        this.startedAt = System.nanoTime();
        this.durationMs = Math.max(1L, durationMs);
        this.easing = easing == null ? Easing.EASE_OUT_CUBIC : easing;
    }

    public double update() {
        double elapsedMs = (System.nanoTime() - startedAt) / 1_000_000.0;
        double progress = clamp(elapsedMs / durationMs, 0.0, 1.0);
        value = from + (to - from) * easing.apply(progress);
        return value;
    }

    public double value() { return update(); }
    public boolean isFinished() { return Math.abs(value() - to) < 0.0001; }
    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
