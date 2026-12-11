package dev.syndrom.ui;

import dev.syndrom.gfx.Gfx;
import dev.syndrom.gfx.Icon;

import javax.annotation.Nullable;
import java.util.function.IntConsumer;

/** A number with - and + buttons. */
public class Stepper extends Widget {
    private int value;
    private int min;
    private int max;
    private final String label;
    @Nullable
    private IntConsumer onChange;
    private final Button minus;
    private final Button plus;

    public Stepper(String label, int min, int max, int w) {
        super(w, 18);
        this.label = label;
        this.min = min;
        this.max = max;
        this.value = min;
        minus = new Button("", 18, 18).icon(Icon.MINUS).onClick(() -> step(-1));
        plus = new Button("", 18, 18).icon(Icon.PLUS).onClick(() -> step(1));
        add(minus);
        add(plus);
        layoutButtons();
    }

    public Stepper value(int v) {
        this.value = Math.max(min, Math.min(max, v));
        return this;
    }

    public Stepper range(int min, int max) {
        this.min = min;
        this.max = max;
        this.value = Math.max(min, Math.min(max, value));
        return this;
    }

    public Stepper onChange(IntConsumer c) {
        this.onChange = c;
        return this;
    }

    public int value() {
        return value;
    }

    private void step(int d) {
        int v = Math.max(min, Math.min(max, value + (net.minecraft.client.gui.screens.Screen.hasShiftDown() ? d * 5 : d)));
        if (v != value) {
            value = v;
            if (onChange != null) {
                onChange.accept(v);
            }
        }
    }

    private void layoutButtons() {
        plus.x = w - 18;
        minus.x = w - 18 - 18 - 30;
    }

    @Override
    protected void onResize() {
        layoutButtons();
    }

    @Override
    protected void paint(Gfx g, int mx, int my, float dt) {
        minus.enabled = enabled && value > min;
        plus.enabled = enabled && value < max;
        g.text(g.fit(label, minus.x - 4), 0, (h - 8) / 2, theme().text, theme().textShadow);
        g.textCentered(String.valueOf(value), minus.x + 18 + 15, (h - 8) / 2, theme().text, theme().textShadow);
    }

    @Override
    public boolean mouseScrolled(int mx, int my, double delta) {
        if (enabled) {
            step(delta > 0 ? 1 : -1);
            return true;
        }
        return false;
    }
}
