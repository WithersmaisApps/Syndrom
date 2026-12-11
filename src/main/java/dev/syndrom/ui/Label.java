package dev.syndrom.ui;

import dev.syndrom.gfx.Gfx;

import java.util.List;
import java.util.function.Supplier;

/** Text. It can be centred, right-aligned, scaled, wrapped, and take its text from a supplier that is read every frame. */
public class Label extends Widget {
    public enum Align {
        LEFT, CENTER, RIGHT
    }

    /** Colour roles; {@code CUSTOM} uses {@link #color}. */
    public enum Role {
        TEXT, DIM, FAINT, ACCENT, SUCCESS, DANGER, WARNING, CUSTOM
    }

    private Supplier<String> text;
    public Role role = Role.TEXT;
    public int color = 0xFFFFFFFF;
    public Align align = Align.LEFT;
    public float scale = 1.0F;
    public boolean wrap;
    public boolean shadow;
    public boolean ellipsis = true;
    private String lastWrapped = "";
    private int lastWrapWidth = -1;
    private List<String> lines = List.of();

    public Label(String text) {
        this(() -> text);
    }

    public Label(Supplier<String> text) {
        super(10, 10);
        this.text = text;
        this.h = Math.round(9 * scale);
    }

    public Label text(String s) {
        this.text = () -> s;
        return this;
    }

    public Label text(Supplier<String> s) {
        this.text = s;
        return this;
    }

    public Label role(Role r) {
        this.role = r;
        return this;
    }

    public Label color(int argb) {
        this.role = Role.CUSTOM;
        this.color = argb;
        return this;
    }

    public Label dim() {
        this.role = Role.DIM;
        return this;
    }

    public Label center() {
        this.align = Align.CENTER;
        return this;
    }

    public Label right() {
        this.align = Align.RIGHT;
        return this;
    }

    public Label scale(float s) {
        this.scale = s;
        this.h = Math.round(9 * s);
        return this;
    }

    public Label wrap() {
        this.wrap = true;
        return this;
    }

    public Label shadow() {
        this.shadow = true;
        return this;
    }

    /** Wraps the text at the given width and takes the height it needs. */
    public Label fitWidth(int width) {
        this.wrap = true;
        this.w = width;
        var font = net.minecraft.client.Minecraft.getInstance().font;
        List<String> ls = Gfx.wrap(font, text.get(), Math.max(1, Math.round(width / scale)));
        this.lines = ls;
        this.lastWrapped = text.get();
        this.lastWrapWidth = Math.max(1, Math.round(width / scale));
        this.h = Math.max(1, ls.size()) * Math.round((font.lineHeight + 1) * scale);
        return this;
    }

    public String text() {
        return text.get();
    }

    private int resolveColor() {
        var t = theme();
        return switch (role) {
            case DIM -> t.textDim;
            case FAINT -> t.textFaint;
            case ACCENT -> t.accent;
            case SUCCESS -> t.success;
            case DANGER -> t.danger;
            case WARNING -> t.warning;
            case CUSTOM -> color;
            default -> t.text;
        };
    }

    /** Height needed to show the text wrapped at the current width (needs a font, so call it while a screen is open). */
    public int wrappedHeight(Gfx g) {
        return Math.max(1, lines(g).size()) * Math.round((g.lineHeight() + 1) * scale);
    }

    private List<String> lines(Gfx g) {
        String s = text.get();
        int width = Math.max(1, Math.round(w / scale));
        if (!s.equals(lastWrapped) || width != lastWrapWidth) {
            lastWrapped = s;
            lastWrapWidth = width;
            lines = g.wrap(s, width);
        }
        return lines;
    }

    @Override
    protected void paint(Gfx g, int mx, int my, float dt) {
        int c = resolveColor();
        boolean sh = shadow || theme().textShadow;
        if (wrap) {
            List<String> ls = lines(g);
            int lh = Math.round((g.lineHeight() + 1) * scale);
            for (int i = 0; i < ls.size(); i++) {
                drawLine(g, ls.get(i), i * lh, c, sh);
            }
            return;
        }
        String s = text.get();
        if (ellipsis && g.width(s) * scale > w && w > 8) {
            s = g.fit(s, Math.round(w / scale));
        }
        drawLine(g, s, Math.max(0, (h - Math.round(8 * scale)) / 2), c, sh);
    }

    private void drawLine(Gfx g, String s, int y, int c, boolean sh) {
        float sw = g.width(s) * scale;
        float px = switch (align) {
            case CENTER -> (w - sw) / 2.0F;
            case RIGHT -> w - sw;
            default -> 0.0F;
        };
        if (scale == 1.0F) {
            g.text(s, Math.round(px), y, c, sh);
        } else {
            g.textScaled(s, px, y, scale, c, sh);
        }
    }
}
