package dev.syndrom.ui;

import dev.syndrom.gfx.Anim;
import dev.syndrom.gfx.Gfx;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;

/**
 * A scrolling list of rows drawn by a callback. It supports selection, double click, a smooth scrollbar and (optionally)
 * reordering by dragging rows.
 */
public class ListView<T> extends Widget {
    /** Draws one row: the graphics origin is the top-left corner of the row. */
    @FunctionalInterface
    public interface RowPainter<T> {
        void paint(Gfx g, T item, int index, int width, int height, boolean selected, boolean hover);
    }

    private final List<T> items = new ArrayList<>();
    private final RowPainter<T> painter;
    public int rowHeight = 20;
    public boolean framed = true;
    public String emptyText = "";
    private int selected = -1;
    private final Anim scroll = new Anim(0.0F, 22.0F);
    private float scrollTarget;
    @Nullable
    private IntConsumer onSelect;
    @Nullable
    private IntConsumer onActivate;
    @Nullable
    private BiConsumer<Integer, Integer> onMove;
    private long lastClickTime;
    private int lastClickRow = -1;
    // dragging
    private int pressRow = -1;
    private int pressY;
    private boolean reordering;
    private int dragY;
    private boolean draggingBar;
    private int barGrab;

    public ListView(int w, int h, RowPainter<T> painter) {
        super(w, h);
        this.painter = painter;
    }

    public ListView<T> rowHeight(int rh) {
        this.rowHeight = rh;
        return this;
    }

    public ListView<T> framed(boolean f) {
        this.framed = f;
        return this;
    }

    public ListView<T> empty(String s) {
        this.emptyText = s;
        return this;
    }

    public ListView<T> onSelect(IntConsumer c) {
        this.onSelect = c;
        return this;
    }

    public ListView<T> onActivate(IntConsumer c) {
        this.onActivate = c;
        return this;
    }

    /** Lets the user reorder rows by dragging: called with (from, to). */
    public ListView<T> onMove(BiConsumer<Integer, Integer> c) {
        this.onMove = c;
        return this;
    }

    public void setItems(List<? extends T> list) {
        items.clear();
        items.addAll(list);
        if (selected >= items.size()) {
            selected = items.size() - 1;
        }
        clampScroll();
    }

    public List<T> items() {
        return items;
    }

    public int selected() {
        return selected;
    }

    @Nullable
    public T selectedItem() {
        return selected >= 0 && selected < items.size() ? items.get(selected) : null;
    }

    public void select(int index) {
        selected = index < 0 || index >= items.size() ? -1 : index;
        if (selected >= 0) {
            ensureVisible(selected);
        }
    }

    private int contentHeight() {
        return items.size() * rowHeight;
    }

    private int maxScroll() {
        return Math.max(0, contentHeight() - (h - (framed ? 4 : 0)));
    }

    private void clampScroll() {
        scrollTarget = Math.max(0, Math.min(maxScroll(), scrollTarget));
    }

    public void ensureVisible(int index) {
        int top = index * rowHeight;
        int view = h - (framed ? 4 : 0);
        if (top < scrollTarget) {
            scrollTarget = top;
        } else if (top + rowHeight > scrollTarget + view) {
            scrollTarget = top + rowHeight - view;
        }
        clampScroll();
    }

    private int inset() {
        return framed ? 2 : 0;
    }

    private int rowAt(int my) {
        int idx = (int) Math.floor((my - inset() + scroll.get()) / rowHeight);
        return idx >= 0 && idx < items.size() ? idx : -1;
    }

    @Override
    protected void paint(Gfx g, int mx, int my, float dt) {
        if (framed) {
            theme().inset(g, w, h);
        }
        scroll.to(scrollTarget);
        float sc = scroll.update(dt);
        boolean bar = maxScroll() > 0;
        int rowW = w - inset() * 2 - (bar ? 5 : 0);
        g.clip(inset(), inset(), w - inset() * 2, h - inset() * 2);
        if (items.isEmpty() && !emptyText.isEmpty()) {
            g.textCentered(emptyText, w / 2, h / 2 - 4, theme().textFaint, false);
        }
        int first = Math.max(0, (int) Math.floor(sc / rowHeight));
        int last = Math.min(items.size() - 1, (int) Math.floor((sc + h) / rowHeight));
        int hoverRow = hover(mx, my) && !draggingBar ? rowAt(my) : -1;
        for (int i = first; i <= last; i++) {
            if (reordering && i == pressRow) {
                continue;
            }
            int ry = inset() + Math.round(i * rowHeight - sc);
            g.translate(inset(), ry);
            theme().row(g, rowW, rowHeight, i == selected, i == hoverRow ? 1.0F : 0.0F, i);
            painter.paint(g, items.get(i), i, rowW, rowHeight, i == selected, i == hoverRow);
            g.translate(-inset(), -ry);
        }
        if (reordering) {
            int target = Math.max(0, Math.min(items.size(), (int) Math.round((dragY - inset() + sc) / (double) rowHeight)));
            int ly = inset() + Math.round(target * rowHeight - sc);
            g.fill(inset(), ly - 1, rowW, 2, theme().accent);
            int gy = dragY - rowHeight / 2;
            g.translate(inset(), gy);
            g.fill(0, 0, rowW, rowHeight, 0xCC000000 | (theme().panelAlt & 0xFFFFFF));
            painter.paint(g, items.get(pressRow), pressRow, rowW, rowHeight, true, false);
            g.translate(-inset(), -gy);
        }
        g.unclip();
        if (bar) {
            int trackH = h - 4;
            int thumbH = Math.max(14, Math.round(trackH * (float) (h - 4) / contentHeight()));
            int thumbY = 2 + Math.round((trackH - thumbH) * (maxScroll() == 0 ? 0 : sc / maxScroll()));
            theme().scrollbar(g, w - 6, 2, 4, trackH, false, 0.0F);
            theme().scrollbar(g, w - 6, thumbY, 4, thumbH, true, draggingBar ? 1.0F : 0.0F);
        }
    }

    private boolean onBar(int mx) {
        return maxScroll() > 0 && mx >= w - 9;
    }

    @Override
    public boolean mouseClicked(int mx, int my, int button) {
        if (!enabled || button != 0) {
            return false;
        }
        if (onBar(mx)) {
            draggingBar = true;
            int trackH = h - 4;
            int thumbH = Math.max(14, Math.round(trackH * (float) (h - 4) / contentHeight()));
            int thumbY = 2 + Math.round((trackH - thumbH) * (scrollTarget / Math.max(1, maxScroll())));
            barGrab = my >= thumbY && my < thumbY + thumbH ? my - thumbY : thumbH / 2;
            capture();
            dragBar(my);
            return true;
        }
        int row = rowAt(my);
        if (row < 0) {
            return true;
        }
        pressRow = row;
        pressY = my;
        reordering = false;
        capture();
        return true;
    }

    private void dragBar(int my) {
        int trackH = h - 4;
        int thumbH = Math.max(14, Math.round(trackH * (float) (h - 4) / contentHeight()));
        float f = (my - 2 - barGrab) / (float) Math.max(1, trackH - thumbH);
        scrollTarget = Math.max(0.0F, Math.min(1.0F, f)) * maxScroll();
        scroll.set(scrollTarget);
    }

    @Override
    public boolean mouseDragged(int mx, int my, int button, int dx, int dy) {
        if (draggingBar) {
            dragBar(my);
            return true;
        }
        if (pressRow >= 0 && onMove != null && (reordering || Math.abs(my - pressY) > 5)) {
            reordering = true;
            dragY = my;
            // scroll when the row is dragged to an edge
            if (my < 14) {
                scrollTarget -= 4;
            } else if (my > h - 14) {
                scrollTarget += 4;
            }
            clampScroll();
        }
        return true;
    }

    @Override
    public boolean mouseReleased(int mx, int my, int button) {
        if (draggingBar) {
            draggingBar = false;
            return true;
        }
        int row = pressRow;
        pressRow = -1;
        if (row < 0) {
            return true;
        }
        if (reordering) {
            reordering = false;
            int target = Math.max(0, Math.min(items.size(), (int) Math.round((my - inset() + scroll.get()) / (double) rowHeight)));
            int to = target > row ? target - 1 : target;
            if (to != row && onMove != null) {
                onMove.accept(row, to);
                selected = to;
            }
            return true;
        }
        if (rowAt(my) == row) {
            long now = System.currentTimeMillis();
            boolean twice = row == lastClickRow && now - lastClickTime < 350;
            lastClickRow = row;
            lastClickTime = now;
            boolean changed = selected != row;
            selected = row;
            SyScreen.playClick();
            if (changed && onSelect != null) {
                onSelect.accept(row);
            }
            if (twice && onActivate != null) {
                onActivate.accept(row);
            }
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(int mx, int my, double delta) {
        if (maxScroll() <= 0) {
            return false;
        }
        scrollTarget -= (float) delta * rowHeight * 1.5F;
        clampScroll();
        return true;
    }
}
