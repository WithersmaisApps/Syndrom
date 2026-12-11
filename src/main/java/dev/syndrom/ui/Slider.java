package dev.syndrom.ui;

import dev.syndrom.gfx.Anim;
import dev.syndrom.gfx.Gfx;

import javax.annotation.Nullable;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

/** A slider with a label and a live value. */
public class Slider extends Widget {
    private final String label;
    private final double min;
    private final double max;
    private final double step;
    private double value;
    private DoubleFunction<String> format = v -> String.valueOf(Math.round(v));
    @Nullable
    private DoubleConsumer onChange;
    @Nullable
    private DoubleConsumer onRelease;
    private boolean dragging;
    private final Anim shown = new Anim(0.0F, 20.0F);
    private final Anim hoverAnim = new Anim(0.0F, 16.0F);

    public Slider(String label, double min, double max, double step, int w) {
        super(w, label.isEmpty() ? 14 : 24);
        this.label = label;
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = min;
        shown.set(0.0F);
    }

    public Slider value(double v) {
        this.value = snap(v);
        shown.set(fraction());
        return this;
    }

    public Slider format(DoubleFunction<String> f) {
        this.format = f;
        return this;
    }

    public Slider onChange(DoubleConsumer c) {
        this.onChange = c;
        return this;
    }

    /** Called once when the mouse is released after a drag (use it to send a value to the server). */
    public Slider onRelease(DoubleConsumer c) {
        this.onRelease = c;
        return this;
    }

    public double value() {
        return value;
    }

    private float fraction() {
        return max <= min ? 0.0F : (float) ((value - min) / (max - min));
    }

    private double snap(double v) {
        v = Math.max(min, Math.min(max, v));
        if (step > 0) {
            v = min + Math.round((v - min) / step) * step;
        }
        return Math.max(min, Math.min(max, v));
    }

    private int trackY() {
        return h - 9;
    }

    private void setFromMouse(int mx) {
        double f = Math.max(0.0D, Math.min(1.0D, (mx - 6) / (double) Math.max(1, w - 12)));
        double v = snap(min + f * (max - min));
        if (v != value) {
            value = v;
            if (onChange != null) {
                onChange.accept(v);
            }
        }
    }

    @Override
    protected void paint(Gfx g, int mx, int my, float dt) {
        hoverAnim.to(dragging || hover(mx, my) ? 1.0F : 0.0F);
        shown.to(fraction());
        float f = shown.update(dt);
        float hv = hoverAnim.update(dt);
        if (!label.isEmpty()) {
            g.text(label, 0, 0, theme().textDim, theme().textShadow);
            g.textRight(format.apply(value), w, 0, theme().text, theme().textShadow);
        }
        int ty = trackY();
        theme().track(g, 6, ty - 2, w - 12, 5, f);
        theme().knob(g, 6 + Math.round((w - 12) * f), ty, hv);
    }

    @Override
    public boolean mouseClicked(int mx, int my, int button) {
        if (!enabled || button != 0) {
            return false;
        }
        dragging = true;
        capture();
        setFromMouse(mx);
        return true;
    }

    @Override
    public boolean mouseDragged(int mx, int my, int button, int dx, int dy) {
        if (dragging) {
            setFromMouse(mx);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(int mx, int my, int button) {
        if (dragging) {
            dragging = false;
            if (onRelease != null) {
                onRelease.accept(value);
            }
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(int mx, int my, double delta) {
        if (!enabled) {
            return false;
        }
        double s = step > 0 ? step : (max - min) / 20.0D;
        double v = snap(value + Math.signum(delta) * s);
        if (v != value) {
            value = v;
            if (onChange != null) {
                onChange.accept(v);
            }
            if (onRelease != null) {
                onRelease.accept(v);
            }
        }
        return true;
    }
}
