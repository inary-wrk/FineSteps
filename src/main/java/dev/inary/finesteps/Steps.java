package dev.inary.finesteps;

// Positive levels are represented by a system index and a fractional attenuation.
// Keep mute -> first audible index a native transition.
final class Steps {
    static int next(int index, int fraction, int count, int max, int direction) {
        int position = index * count - fraction;
        return Math.min(max * count, Math.max(count, position + direction));
    }
    static int ceiling(int position, int count) { return (position + count - 1) / count; }
    static float gain(float upper, float lower, int fraction, int count) {
        float gap = upper - lower;
        if (!Float.isFinite(gap) || gap <= 0 || gap > 16) return Float.NaN;
        return -gap * fraction / count;
    }
}
