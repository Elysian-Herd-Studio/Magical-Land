package top.elysianherd.magicaland.client.render;

import java.util.Objects;

/** 嘴边工具掏收时的轻微点头。 */
final class PonyCarryCue {
    private static final double DURATION = 6;
    private Object mouth;
    private double previous = Double.NaN;
    private double start = Double.NEGATIVE_INFINITY;

    float sample(double tick, Object nextMouth) {
        if (!Double.isFinite(tick)) {
            reset();
            return 0;
        }
        if (!Double.isFinite(previous) || tick < previous || tick - previous > 20)
            start = Double.NEGATIVE_INFINITY;
        else if (!Objects.equals(mouth, nextMouth))
            start = tick;
        mouth = nextMouth;
        previous = tick;
        double age = tick - start;
        if (age <= 0 || age >= DURATION) return 0;
        double wave = Math.sin(age / DURATION * Math.PI);
        return (float) (Math.toRadians(2.5) * wave * wave);
    }

    void reset() {
        previous = Double.NaN;
        mouth = null;
        start = Double.NEGATIVE_INFINITY;
    }
}
