package dev.syndrom.ui;

import dev.syndrom.gfx.Anim;
import dev.syndrom.gfx.Color;
import dev.syndrom.gfx.Gfx;
import dev.syndrom.theme.Theme;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Short messages that slide in at the bottom of the screen and fade out. */
public final class Toasts {
    public enum Kind {
        INFO, SUCCESS, WARNING, ERROR
    }

    private static final class Toast {
        final String text;
        final Kind kind;
        float age;
        final Anim slide = new Anim(0.0F, 14.0F);

        Toast(String text, Kind kind) {
            this.text = text;
            this.kind = kind;
            slide.to(1.0F);
        }
    }

    private static final float LIFETIME = 3.2F;
    private final List<Toast> toasts = new ArrayList<>();

    public void push(String text, Kind kind) {
        if (!toasts.isEmpty() && toasts.get(toasts.size() - 1).text.equals(text)) {
            toasts.get(toasts.size() - 1).age = 0.0F;
            return;
        }
        toasts.add(new Toast(text, kind));
        if (toasts.size() > 4) {
            toasts.remove(0);
        }
    }

    void render(Gfx g, int width, int height, Theme theme, float dt) {
        int y = height - 14;
        for (Iterator<Toast> it = toasts.iterator(); it.hasNext(); ) {
            Toast t = it.next();
            t.age += dt;
            if (t.age > LIFETIME) {
                it.remove();
            }
        }
        for (int i = toasts.size() - 1; i >= 0; i--) {
            Toast t = toasts.get(i);
            float in = t.slide.update(dt);
            float out = Math.min(1.0F, (LIFETIME - t.age) * 3.0F);
            float a = Math.max(0.0F, Math.min(in, out));
            int tw = g.width(t.text);
            int bw = tw + 30;
            int bh = 20;
            int bx = (width - bw) / 2;
            int by = y - bh - Math.round((1.0F - in) * 10.0F);
            int accent = switch (t.kind) {
                case SUCCESS -> theme.success;
                case WARNING -> theme.warning;
                case ERROR -> theme.danger;
                default -> theme.accent;
            };
            g.g.pose().pushPose();
            g.g.pose().translate(0, 0, 450);
            g.translate(bx, by);
            g.shadow(0, 0, bw, bh, 4, 5, Color.fade(0xAA000000, a));
            g.roundRect(0, 0, bw, bh, 4, Color.fade(0xF0151A20, a));
            g.roundBorder(0, 0, bw, bh, 4, Color.fade(Color.darken(accent, 0.2F), a));
            g.circle(10, bh / 2.0F, 3.0F, Color.fade(accent, a));
            g.text(t.text, 20, (bh - g.lineHeight()) / 2 + 1, Color.fade(0xFFE8ECF1, a), false);
            g.translate(-bx, -by);
            g.g.pose().popPose();
            y = by - 4;
        }
    }
}
