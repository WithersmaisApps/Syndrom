package dev.syndrom.gfx;

/** Helpers for ARGB colours ({@code 0xAARRGGBB}). */
public final class Color {
    private Color() {
    }

    public static int argb(int a, int r, int g, int b) {
        return (clamp(a) << 24) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    public static int rgb(int rgb) {
        return 0xFF000000 | rgb;
    }

    public static int alpha(int c) {
        return c >>> 24;
    }

    public static int red(int c) {
        return (c >> 16) & 0xFF;
    }

    public static int green(int c) {
        return (c >> 8) & 0xFF;
    }

    public static int blue(int c) {
        return c & 0xFF;
    }

    /** Same colour with another alpha (0..255). */
    public static int withAlpha(int c, int a) {
        return (clamp(a) << 24) | (c & 0xFFFFFF);
    }

    /** Same colour with its alpha multiplied by {@code f}. */
    public static int fade(int c, float f) {
        return withAlpha(c, Math.round(alpha(c) * Math.max(0.0F, Math.min(1.0F, f))));
    }

    /** Linear blend of two colours (alpha included). */
    public static int lerp(int a, int b, float t) {
        t = Math.max(0.0F, Math.min(1.0F, t));
        return argb(Math.round(alpha(a) + (alpha(b) - alpha(a)) * t),
                Math.round(red(a) + (red(b) - red(a)) * t),
                Math.round(green(a) + (green(b) - green(a)) * t),
                Math.round(blue(a) + (blue(b) - blue(a)) * t));
    }

    /** Multiplies the brightness (f &lt; 1 darkens, f &gt; 1 lightens). */
    public static int shade(int c, float f) {
        return argb(alpha(c), Math.round(red(c) * f), Math.round(green(c) * f), Math.round(blue(c) * f));
    }

    /** Moves the colour towards white ({@code t} in 0..1). */
    public static int lighten(int c, float t) {
        return lerp(c, (c & 0xFF000000) | 0xFFFFFF, t);
    }

    /** Moves the colour towards black. */
    public static int darken(int c, float t) {
        return lerp(c, (c & 0xFF000000), t);
    }

    /** From hue (0..360), saturation and value (0..1). */
    public static int hsv(float h, float s, float v) {
        h = ((h % 360.0F) + 360.0F) % 360.0F;
        float c = v * s;
        float x = c * (1.0F - Math.abs((h / 60.0F) % 2.0F - 1.0F));
        float m = v - c;
        float r;
        float g;
        float b;
        if (h < 60) {
            r = c;
            g = x;
            b = 0;
        } else if (h < 120) {
            r = x;
            g = c;
            b = 0;
        } else if (h < 180) {
            r = 0;
            g = c;
            b = x;
        } else if (h < 240) {
            r = 0;
            g = x;
            b = c;
        } else if (h < 300) {
            r = x;
            g = 0;
            b = c;
        } else {
            r = c;
            g = 0;
            b = x;
        }
        return argb(255, Math.round((r + m) * 255), Math.round((g + m) * 255), Math.round((b + m) * 255));
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
