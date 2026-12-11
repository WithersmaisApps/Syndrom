package dev.syndrom.ui;

import dev.syndrom.gfx.Anim;
import dev.syndrom.gfx.Gfx;

/** A viewport on taller content: fill {@link #content()} and the view scrolls with the wheel or its scrollbar. */
public class ScrollView extends Widget {
    private final Box content;
    private final Anim scroll = new Anim(0.0F, 22.0F);
    private float target;
    private boolean draggingBar;
    private int barGrab;

    public ScrollView(int w, int h) {
        super(w, h);
        content = new Box(true, w - 8, h).fit();
        super.add(content);
    }

    public Box content() {
        return content;
    }

    @Override
    protected void onResize() {
        content.setSize(w - 8, content.h);
        content.layout();
    }

    private int maxScroll() {
        return Math.max(0, content.h - h);
    }

    @Override
    protected void paint(Gfx g, int mx, int my, float dt) {
        target = Math.max(0, Math.min(maxScroll(), target));
        scroll.to(target);
        float sc = scroll.update(dt);
        content.layout();
        content.y = -Math.round(sc);
        content.x = 0;
    }

    @Override
    protected void paintChildren(Gfx g, int mx, int my, float dt) {
        g.clip(0, 0, w, h);
        super.paintChildren(g, mx, my, dt);
        g.unclip();
    }

    @Override
    protected void paintOver(Gfx g, int mx, int my, float dt) {
        if (maxScroll() > 0) {
            int thumbH = Math.max(14, Math.round(h * (float) h / content.h));
            int thumbY = Math.round((h - thumbH) * (scroll.get() / maxScroll()));
            theme().scrollbar(g, w - 5, 0, 4, h, false, 0.0F);
            theme().scrollbar(g, w - 5, thumbY, 4, thumbH, true, draggingBar ? 1.0F : 0.0F);
        }
    }

    @Override
    public boolean mouseClicked(int mx, int my, int button) {
        if (button == 0 && maxScroll() > 0 && mx >= w - 9) {
            draggingBar = true;
            int thumbH = Math.max(14, Math.round(h * (float) h / content.h));
            int thumbY = Math.round((h - thumbH) * (target / Math.max(1, maxScroll())));
            barGrab = my >= thumbY && my < thumbY + thumbH ? my - thumbY : thumbH / 2;
            capture();
            dragBar(my);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    private void dragBar(int my) {
        int thumbH = Math.max(14, Math.round(h * (float) h / content.h));
        float f = (my - barGrab) / (float) Math.max(1, h - thumbH);
        target = Math.max(0.0F, Math.min(1.0F, f)) * maxScroll();
        scroll.set(target);
    }

    @Override
    public boolean mouseDragged(int mx, int my, int button, int dx, int dy) {
        if (draggingBar) {
            dragBar(my);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(int mx, int my, int button) {
        draggingBar = false;
        return true;
    }

    @Override
    public boolean mouseScrolled(int mx, int my, double delta) {
        if (super.mouseScrolled(mx, my, delta)) {
            return true;
        }
        if (maxScroll() > 0) {
            target -= (float) delta * 24.0F;
            target = Math.max(0, Math.min(maxScroll(), target));
            return true;
        }
        return false;
    }

    public void scrollToTop() {
        target = 0;
        scroll.set(0);
    }
}
