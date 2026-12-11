package dev.syndrom.ui;

import dev.syndrom.gfx.Gfx;
import dev.syndrom.theme.Theme;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * The base of everything on a Syndrom screen. A widget has a position relative to its parent, a size, children, and receives
 * mouse and keyboard events with coordinates relative to itself. Widgets are cheap: they only paint what they have to.
 */
public abstract class Widget {
    public int x;
    public int y;
    public int w;
    public int h;
    /** Used by {@link Box}: share of the leftover space this widget takes (0 = keeps its own size). */
    public float weight;
    public boolean visible = true;
    public boolean enabled = true;
    @Nullable
    public Widget parent;
    protected final List<Widget> children = new ArrayList<>();
    @Nullable
    private Supplier<List<String>> tooltip;
    @Nullable
    private Theme theme;
    @Nullable
    SyScreen owner;

    protected Widget(int w, int h) {
        this.w = w;
        this.h = h;
    }

    // ------------------------------------------------------------------ tree

    public <T extends Widget> T add(T child) {
        child.parent = this;
        children.add(child);
        onChildrenChanged();
        return child;
    }

    public void remove(Widget child) {
        if (children.remove(child)) {
            child.parent = null;
            onChildrenChanged();
        }
    }

    public void clear() {
        for (Widget c : children) {
            c.parent = null;
        }
        children.clear();
        onChildrenChanged();
    }

    public List<Widget> children() {
        return children;
    }

    protected void onChildrenChanged() {
    }

    /** Sets position and size at once. */
    public <T extends Widget> T bounds(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        onResize();
        @SuppressWarnings("unchecked") T self = (T) this;
        return self;
    }

    public void setSize(int w, int h) {
        if (this.w != w || this.h != h) {
            this.w = w;
            this.h = h;
            onResize();
        }
    }

    public void setPos(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /** Called when the size changed: containers lay their children out here. */
    protected void onResize() {
    }

    @SuppressWarnings("unchecked")
    public <T extends Widget> T weight(float weight) {
        this.weight = weight;
        return (T) this;
    }

    @SuppressWarnings("unchecked")
    public <T extends Widget> T tip(String text) {
        this.tooltip = () -> List.of(text);
        return (T) this;
    }

    @SuppressWarnings("unchecked")
    public <T extends Widget> T tip(Supplier<List<String>> lines) {
        this.tooltip = lines;
        return (T) this;
    }

    @SuppressWarnings("unchecked")
    public <T extends Widget> T theme(Theme theme) {
        this.theme = theme;
        return (T) this;
    }

    @SuppressWarnings("unchecked")
    public <T extends Widget> T visible(boolean v) {
        this.visible = v;
        return (T) this;
    }

    @SuppressWarnings("unchecked")
    public <T extends Widget> T enabled(boolean v) {
        this.enabled = v;
        return (T) this;
    }

    // ------------------------------------------------------------------ context

    @Nullable
    public SyScreen screen() {
        Widget r = this;
        while (r.parent != null) {
            r = r.parent;
        }
        return r.owner;
    }

    /** The theme in force: the widget's own, else its parent's, else the screen's. */
    public Theme theme() {
        Widget c = this;
        while (c != null) {
            if (c.theme != null) {
                return c.theme;
            }
            c = c.parent;
        }
        SyScreen s = screen();
        return s != null ? s.theme() : dev.syndrom.theme.Themes.DARK;
    }

    public int absX() {
        int v = 0;
        Widget c = this;
        while (c != null) {
            v += c.x;
            c = c.parent;
        }
        return v;
    }

    public int absY() {
        int v = 0;
        Widget c = this;
        while (c != null) {
            v += c.y;
            c = c.parent;
        }
        return v;
    }

    /** Gives this widget the mouse until the button is released (for drags). */
    public void capture() {
        SyScreen s = screen();
        if (s != null) {
            s.capture(this);
        }
    }

    public void focus() {
        SyScreen s = screen();
        if (s != null) {
            s.focus(this);
        }
    }

    public boolean focused() {
        SyScreen s = screen();
        return s != null && s.focused() == this;
    }

    public boolean contains(int mx, int my) {
        return mx >= 0 && my >= 0 && mx < w && my < h;
    }

    // ------------------------------------------------------------------ painting

    /** Draws the widget and its children. Coordinates of the mouse are relative to the parent. */
    public final void render(Gfx g, int mx, int my, float dt) {
        if (!visible) {
            return;
        }
        g.translate(x, y);
        int lx = mx - x;
        int ly = my - y;
        paint(g, lx, ly, dt);
        paintChildren(g, lx, ly, dt);
        paintOver(g, lx, ly, dt);
        g.translate(-x, -y);
    }

    /** Draws the widget itself (below its children). */
    protected void paint(Gfx g, int mx, int my, float dt) {
    }

    protected void paintChildren(Gfx g, int mx, int my, float dt) {
        for (int i = 0; i < children.size(); i++) {
            children.get(i).render(g, mx, my, dt);
        }
    }

    /** Draws on top of the children. */
    protected void paintOver(Gfx g, int mx, int my, float dt) {
    }

    /** The mouse is over this widget (and nothing blocks it). */
    protected boolean hover(int mx, int my) {
        return enabled && contains(mx, my);
    }

    // ------------------------------------------------------------------ events (coordinates relative to this widget)

    public boolean mouseClicked(int mx, int my, int button) {
        for (int i = children.size() - 1; i >= 0; i--) {
            Widget c = children.get(i);
            if (c.visible && c.contains(mx - c.x, my - c.y) && c.mouseClicked(mx - c.x, my - c.y, button)) {
                return true;
            }
        }
        return false;
    }

    public boolean mouseReleased(int mx, int my, int button) {
        return false;
    }

    public boolean mouseDragged(int mx, int my, int button, int dx, int dy) {
        return false;
    }

    public boolean mouseScrolled(int mx, int my, double delta) {
        for (int i = children.size() - 1; i >= 0; i--) {
            Widget c = children.get(i);
            if (c.visible && c.contains(mx - c.x, my - c.y) && c.mouseScrolled(mx - c.x, my - c.y, delta)) {
                return true;
            }
        }
        return false;
    }

    public boolean keyPressed(int key, int scan, int mods) {
        return false;
    }

    public boolean charTyped(char c, int mods) {
        return false;
    }

    /** Called once per client tick. */
    public void tick() {
        for (int i = 0; i < children.size(); i++) {
            children.get(i).tick();
        }
    }

    // ------------------------------------------------------------------ tooltips

    @Nullable
    public List<String> findTooltip(int mx, int my) {
        if (!visible) {
            return null;
        }
        for (int i = children.size() - 1; i >= 0; i--) {
            Widget c = children.get(i);
            if (c.visible && c.contains(mx - c.x, my - c.y)) {
                List<String> t = c.findTooltip(mx - c.x, my - c.y);
                if (t != null) {
                    return t;
                }
            }
        }
        return tooltip != null && contains(mx, my) ? tooltip.get() : null;
    }
}
