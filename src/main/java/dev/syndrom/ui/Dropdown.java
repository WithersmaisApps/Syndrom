package dev.syndrom.ui;

import dev.syndrom.gfx.Anim;
import dev.syndrom.gfx.Gfx;
import dev.syndrom.gfx.Icon;
import dev.syndrom.theme.Theme;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** A drop-down list: shows the current choice and opens a pop-up with the others. */
public class Dropdown extends Widget {
    private final List<String> options = new ArrayList<>();
    private int selected;
    @Nullable
    private IntConsumer onChange;
    private final Anim hoverAnim = new Anim(0.0F, 16.0F);
    @Nullable
    private Popup popup;

    public Dropdown(List<String> options, int w) {
        super(w, 18);
        this.options.addAll(options);
    }

    /** Replaces the choices (the selection is kept when it still exists). */
    public Dropdown options(List<String> list) {
        options.clear();
        options.addAll(list);
        selected = Math.max(0, Math.min(options.size() - 1, selected));
        return this;
    }

    public Dropdown selected(int i) {
        this.selected = Math.max(0, Math.min(options.size() - 1, i));
        return this;
    }

    public int selected() {
        return selected;
    }

    public Dropdown onChange(IntConsumer c) {
        this.onChange = c;
        return this;
    }

    @Override
    protected void paint(Gfx g, int mx, int my, float dt) {
        hoverAnim.to(hover(mx, my) || popup != null ? 1.0F : 0.0F);
        float hv = hoverAnim.update(dt);
        theme().button(g, w, h, Theme.ButtonStyle.NORMAL, hv, 0.0F, enabled, popup != null);
        String s = options.isEmpty() ? "" : options.get(selected);
        g.text(g.fit(s, w - 24), 6, (h - 8) / 2, enabled ? theme().text : theme().textFaint, theme().textShadow);
        Icon.DOWN.draw(g, w - 14, (h - 8) / 2, 8, theme().textDim);
    }

    @Override
    public boolean mouseClicked(int mx, int my, int button) {
        if (!enabled || button != 0) {
            return false;
        }
        SyScreen s = screen();
        if (s == null) {
            return false;
        }
        SyScreen.playClick();
        if (popup != null) {
            s.closeOverlay(popup);
            popup = null;
            return true;
        }
        popup = new Popup(this);
        popup.x = absX();
        popup.y = absY() + h + 1;
        if (popup.y + popup.h > s.height - 4) {
            popup.y = absY() - popup.h - 1;
        }
        s.openOverlay(popup, false);
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        SyScreen s = screen();
        if (popup != null && (s == null || popup.screen() == null)) {
            popup = null; // closed by a click elsewhere
        }
    }

    private void choose(int i) {
        selected = i;
        SyScreen s = screen();
        if (popup != null && s != null) {
            s.closeOverlay(popup);
        }
        popup = null;
        if (onChange != null) {
            onChange.accept(i);
        }
    }

    private static final class Popup extends Widget {
        private final Dropdown owner;

        Popup(Dropdown owner) {
            super(owner.w, owner.options.size() * 16 + 6);
            this.owner = owner;
        }

        @Override
        protected void paint(Gfx g, int mx, int my, float dt) {
            g.g.pose().pushPose();
            g.g.pose().translate(0, 0, 300);
            theme().tooltip(g, w, h);
            for (int i = 0; i < owner.options.size(); i++) {
                int ry = 3 + i * 16;
                boolean over = mx >= 0 && mx < w && my >= ry && my < ry + 16;
                if (over || i == owner.selected) {
                    g.roundRect(3, ry, w - 6, 16, 2, over ? theme().selection : 0x22FFFFFF);
                }
                g.text(g.fit(owner.options.get(i), w - 16), 8, ry + 4, i == owner.selected ? theme().accent : theme().text, false);
            }
            g.g.pose().popPose();
        }

        @Override
        public boolean mouseClicked(int mx, int my, int button) {
            int i = (my - 3) / 16;
            if (mx >= 0 && mx < w && my >= 3 && i >= 0 && i < owner.options.size()) {
                SyScreen.playClick();
                owner.choose(i);
            }
            return true;
        }
    }
}
