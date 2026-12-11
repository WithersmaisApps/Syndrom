package dev.syndrom.ui;

import dev.syndrom.gfx.Anim;
import dev.syndrom.gfx.Gfx;
import dev.syndrom.gfx.Icon;
import dev.syndrom.theme.Theme;

import javax.annotation.Nullable;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** A push button with an animated hover and press, an optional icon, and several looks. */
public class Button extends Widget {
    private Supplier<String> label;
    @Nullable
    public Icon icon;
    public Theme.ButtonStyle style = Theme.ButtonStyle.NORMAL;
    @Nullable
    private Runnable onClick;
    @Nullable
    private BooleanSupplier selected;
    private final Anim hoverAnim = new Anim(0.0F, 16.0F);
    private final Anim pressAnim = new Anim(0.0F, 30.0F);
    private boolean pressed;
    public boolean silent;

    public Button(String label, int w, int h) {
        this(() -> label, w, h);
    }

    public Button(Supplier<String> label, int w, int h) {
        super(w, h);
        this.label = label;
    }

    /** A button as wide as its text needs. */
    public static Button auto(String label, int h) {
        int tw = net.minecraft.client.Minecraft.getInstance().font.width(label);
        return new Button(label, tw + 18, h);
    }

    public Button onClick(Runnable r) {
        this.onClick = r;
        return this;
    }

    public Button icon(Icon icon) {
        this.icon = icon;
        return this;
    }

    public Button style(Theme.ButtonStyle s) {
        this.style = s;
        return this;
    }

    public Button primary() {
        return style(Theme.ButtonStyle.PRIMARY);
    }

    public Button danger() {
        return style(Theme.ButtonStyle.DANGER);
    }

    public Button ghost() {
        return style(Theme.ButtonStyle.GHOST);
    }

    public Button success() {
        return style(Theme.ButtonStyle.SUCCESS);
    }

    public Button selected(BooleanSupplier s) {
        this.selected = s;
        return this;
    }

    public Button label(String s) {
        this.label = () -> s;
        return this;
    }

    public Button label(Supplier<String> s) {
        this.label = s;
        return this;
    }

    public String label() {
        return label.get();
    }

    @Override
    protected void paint(Gfx g, int mx, int my, float dt) {
        boolean over = hover(mx, my) && (!pressed || contains(mx, my));
        hoverAnim.to(over ? 1.0F : 0.0F);
        pressAnim.to(pressed && over ? 1.0F : 0.0F);
        float hv = hoverAnim.update(dt);
        float pv = pressAnim.update(dt);
        boolean sel = selected != null && selected.getAsBoolean();
        Theme t = theme();
        t.button(g, w, h, style, hv, pv, enabled, sel);
        int color = t.buttonText(style, enabled, sel);
        String s = label.get();
        int yOff = Math.round(pv);
        int iconSize = Math.min(12, h - 6);
        int tw = s.isEmpty() ? 0 : g.width(s);
        int total = tw + (icon != null ? iconSize + (tw > 0 ? 4 : 0) : 0);
        int x = (w - total) / 2;
        if (icon != null) {
            icon.draw(g, x, (h - iconSize) / 2 + yOff, iconSize, color);
            x += iconSize + (tw > 0 ? 4 : 0);
        }
        if (tw > 0) {
            String shown = tw > w - 6 ? g.fit(s, w - 6) : s;
            g.text(shown, x, (h - 8) / 2 + yOff, color, t.textShadow && style != Theme.ButtonStyle.GHOST);
        }
    }

    @Override
    public boolean mouseClicked(int mx, int my, int button) {
        if (!enabled || button != 0) {
            return false;
        }
        pressed = true;
        capture();
        return true;
    }

    @Override
    public boolean mouseReleased(int mx, int my, int button) {
        boolean fire = pressed && enabled && contains(mx, my);
        pressed = false;
        if (fire) {
            if (!silent) {
                SyScreen.playClick();
            }
            if (onClick != null) {
                onClick.run();
            }
        }
        return true;
    }
}
