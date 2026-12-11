package dev.syndrom.gfx;

/**
 * An animated number. Either it chases a target with exponential smoothing ({@link #to(float)} then {@link #update(float)}),
 * or it plays a timed tween ({@link #tween(float, float, Ease)}). Time is in seconds.
 */
public final class Anim {
    private float value;
    private float target;
    private float speed;
    private float from;
    private float duration;
    private float elapsed;
    private Ease ease = Ease.OUT_CUBIC;
    private boolean tweening;

    /** @param speed how fast the value chases its target (per second; ~12 is snappy, ~6 is gentle) */
    public Anim(float initial, float speed) {
        this.value = initial;
        this.target = initial;
        this.speed = speed;
    }

    public Anim(float initial) {
        this(initial, 12.0F);
    }

    public float get() {
        return value;
    }

    public float target() {
        return target;
    }

    /** Sets a new target: the value glides to it. */
    public void to(float t) {
        if (t != target || tweening) {
            target = t;
            tweening = false;
        }
    }

    /** Jumps to a value without animation. */
    public void set(float v) {
        value = v;
        target = v;
        tweening = false;
    }

    /** Plays a timed tween from the current value. */
    public void tween(float to, float seconds, Ease ease) {
        this.from = value;
        this.target = to;
        this.duration = Math.max(1.0E-4F, seconds);
        this.elapsed = 0.0F;
        this.ease = ease;
        this.tweening = true;
    }

    public boolean settled() {
        return !tweening && Math.abs(value - target) < 0.001F;
    }

    public float update(float dt) {
        if (tweening) {
            elapsed += dt;
            float p = Math.min(1.0F, elapsed / duration);
            value = from + (target - from) * (float) ease.ease(p);
            if (p >= 1.0F) {
                tweening = false;
                value = target;
            }
        } else if (value != target) {
            float k = 1.0F - (float) Math.exp(-speed * dt);
            value += (target - value) * k;
            if (Math.abs(value - target) < 0.001F) {
                value = target;
            }
        }
        return value;
    }
}
