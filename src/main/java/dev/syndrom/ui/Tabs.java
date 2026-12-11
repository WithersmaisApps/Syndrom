package dev.syndrom.ui;

import dev.syndrom.gfx.Anim;
import dev.syndrom.gfx.Gfx;
import dev.syndrom.gfx.Icon;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** A row of tabs above pages; only the selected page is shown. */
public class Tabs extends Widget {
    private static final class Tab {
        final String title;
        @Nullable
        final Icon icon;
        final Widget page;
        final Anim hover = new Anim(0.0F, 16.0F);
        final Anim sel = new Anim(0.0F, 16.0F);
        int x;
        int width;

        Tab(String title, @Nullable Icon icon, Widget page) {
            this.title = title;
            this.icon = icon;
            this.page = page;
        }
    }

    public static final int HEADER = 22;
    private final List<Tab> tabs = new ArrayList<>();
    private int selected;
    @Nullable
    private IntConsumer onChange;

    public Tabs(int w, int h) {
        super(w, h);
    }

    public Tabs onChange(IntConsumer c) {
        this.onChange = c;
        return this;
    }

    /** Adds a page; it is sized to fill the area below the tabs. */
    public Tabs addTab(String title, @Nullable Icon icon, Widget page) {
        Tab t = new Tab(title, icon, page);
        tabs.add(t);
        add(page);
        page.visible = tabs.size() == 1;
        t.sel.set(tabs.size() == 1 ? 1.0F : 0.0F);
        layoutTabs();
        return this;
    }

    public int selected() {
        return selected;
    }

    public void select(int i) {
        if (i < 0 || i >= tabs.size() || i == selected) {
            return;
        }
        selected = i;
        for (int k = 0; k < tabs.size(); k++) {
            tabs.get(k).page.visible = k == i;
        }
        if (onChange != null) {
            onChange.accept(i);
        }
    }

    private void layoutTabs() {
        var font = net.minecraft.client.Minecraft.getInstance().font;
        int x = 0;
        for (Tab t : tabs) {
            int iw = t.icon != null ? 14 : 0;
            t.width = font.width(t.title) + iw + 20;
            t.x = x;
            x += t.width + 2;
            t.page.x = 0;
            t.page.y = HEADER + 6;
            t.page.setSize(w, Math.max(0, h - HEADER - 6));
        }
    }

    @Override
    protected void onResize() {
        layoutTabs();
    }

    @Override
    protected void paint(Gfx g, int mx, int my, float dt) {
        theme().separator(g, 0, HEADER, w, true);
        for (int i = 0; i < tabs.size(); i++) {
            Tab t = tabs.get(i);
            boolean over = hover(mx, my) && my >= 0 && my < HEADER && mx >= t.x && mx < t.x + t.width;
            t.hover.to(over ? 1.0F : 0.0F);
            t.sel.to(i == selected ? 1.0F : 0.0F);
            float hv = t.hover.update(dt);
            float sv = t.sel.update(dt);
            g.translate(t.x, 0);
            theme().tab(g, t.width, HEADER - 1, hv, sv);
            int color = sv > 0.5F ? theme().text : theme().textDim;
            int tx = 10;
            if (t.icon != null) {
                t.icon.draw(g, 8, (HEADER - 1 - 10) / 2, 10, sv > 0.5F ? theme().accent : color);
                tx = 22;
            }
            g.text(t.title, tx, (HEADER - 1 - 8) / 2 + 1, color, theme().textShadow);
            g.translate(-t.x, 0);
        }
    }

    @Override
    public boolean mouseClicked(int mx, int my, int button) {
        if (button == 0 && my >= 0 && my < HEADER) {
            for (int i = 0; i < tabs.size(); i++) {
                Tab t = tabs.get(i);
                if (mx >= t.x && mx < t.x + t.width) {
                    SyScreen.playClick();
                    select(i);
                    return true;
                }
            }
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }
}
