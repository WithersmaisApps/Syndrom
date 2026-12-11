package dev.syndrom.ui;

import dev.syndrom.gfx.Anim;
import dev.syndrom.gfx.Gfx;

import javax.annotation.Nullable;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** An on/off switch with a label. The state is either held by the widget or read from a supplier. */
public class Toggle extends Widget {
    private final String label;
    private boolean value;
    @Nullable
    private BooleanSupplier source;
    @Nullable
    private Consumer<Boolean> onChange;
    private final Anim on = new Anim(0.0F, 18.0F);
    private final Anim hoverAnim = new Anim(0.0F, 16.0F);

    public Toggle(String label, int w) {
        super(w, 14);
        this.label = label;
    }

    public Toggle value(boolean v) {
        this.value = v;
        this.on.set(v ? 1.0F : 0.0F);
        return this;
    }

    public Toggle source(BooleanSupplier s) {
        this.source = s;
        return this;
    }

    public Toggle onChange(Consumer<Boolean> c) {
        this.onChange = c;
        return this;
    }

    public boolean value() {
        return source != null ? source.getAsBoolean() : value;
    }

    @Override
    protected void paint(Gfx g, int mx, int my, float dt) {
        on.to(value() ? 1.0F : 0.0F);
        hoverAnim.to(hover(mx, my) ? 1.0F : 0.0F);
        float o = on.update(dt);
        float hv = hoverAnim.update(dt);
        int sw = 24;
        g.translate(0, (h - 12) / 2);
        theme().toggle(g, sw, 12, o, hv);
        g.translate(0, -(h - 12) / 2);
        g.text(g.fit(label, w - sw - 8), sw + 6, (h - 8) / 2, enabled ? theme().text : theme().textFaint, theme().textShadow);
    }

    @Override
    public boolean mouseClicked(int mx, int my, int button) {
        if (!enabled || button != 0) {
            return false;
        }
        boolean next = !value();
        value = next;
        SyScreen.playClick();
        if (onChange != null) {
            onChange.accept(next);
        }
        return true;
    }
}
