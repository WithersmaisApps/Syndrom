package dev.syndrom.ui;

/**
 * A container that lays its children out in a row or a column. Children keep their own size along the box unless they have a
 * {@link Widget#weight}, in which case they share the space that is left. Across the box they are stretched (default),
 * or aligned.
 */
public class Box extends Panel {
    public enum Align {
        STRETCH, START, CENTER, END
    }

    public enum Justify {
        START, CENTER, END, BETWEEN
    }

    private final boolean vertical;
    public int gap;
    public int padLeft;
    public int padTop;
    public int padRight;
    public int padBottom;
    public Align align = Align.STRETCH;
    public Justify justify = Justify.START;
    /** The box takes the height (column) or width (row) of its content. */
    public boolean fitContent;
    private boolean laying;

    public Box(boolean vertical, int w, int h) {
        super(w, h, Style.NONE);
        this.vertical = vertical;
    }

    public static Box column(int w, int h) {
        return new Box(true, w, h);
    }

    public static Box row(int w, int h) {
        return new Box(false, w, h);
    }

    public Box gap(int gap) {
        this.gap = gap;
        return this;
    }

    public Box pad(int all) {
        return pad(all, all, all, all);
    }

    public Box pad(int left, int top, int right, int bottom) {
        padLeft = left;
        padTop = top;
        padRight = right;
        padBottom = bottom;
        return this;
    }

    public Box align(Align a) {
        this.align = a;
        return this;
    }

    public Box justify(Justify j) {
        this.justify = j;
        return this;
    }

    public Box style(Style s) {
        this.style = s;
        return this;
    }

    public Box fit() {
        this.fitContent = true;
        return this;
    }

    @Override
    protected void onResize() {
        layout();
    }

    @Override
    protected void onChildrenChanged() {
        layout();
    }

    /** Places the children. Call it after changing a child's size or visibility. */
    public void layout() {
        if (laying) {
            return;
        }
        laying = true;
        try {
            int innerW = w - padLeft - padRight;
            int innerH = h - padTop - padBottom;
            int main = vertical ? innerH : innerW;
            int fixed = 0;
            float weights = 0.0F;
            int count = 0;
            for (Widget c : children) {
                if (!c.visible) {
                    continue;
                }
                count++;
                if (c.weight > 0.0F) {
                    weights += c.weight;
                } else {
                    fixed += vertical ? c.h : c.w;
                }
            }
            int gaps = Math.max(0, count - 1) * gap;
            if (fitContent && weights == 0.0F) {
                main = fixed + gaps;
                if (vertical) {
                    int nh = main + padTop + padBottom;
                    if (nh != h) {
                        h = nh;
                        innerH = main;
                    }
                } else {
                    int nw = main + padLeft + padRight;
                    if (nw != w) {
                        w = nw;
                        innerW = main;
                    }
                }
            }
            int extra = Math.max(0, main - fixed - gaps);
            int used = fixed + gaps;
            for (Widget c : children) {
                if (c.visible && c.weight > 0.0F) {
                    used += Math.round(extra * c.weight / weights);
                }
            }
            int free = Math.max(0, main - used);
            int pos = switch (justify) {
                case CENTER -> free / 2;
                case END -> free;
                default -> 0;
            };
            int between = justify == Justify.BETWEEN && count > 1 ? free / (count - 1) : 0;
            for (Widget c : children) {
                if (!c.visible) {
                    continue;
                }
                int size = c.weight > 0.0F ? Math.round(extra * c.weight / weights) : (vertical ? c.h : c.w);
                int cross = vertical ? innerW : innerH;
                int crossSize = align == Align.STRETCH ? cross : (vertical ? c.w : c.h);
                int crossPos = switch (align) {
                    case CENTER -> (cross - crossSize) / 2;
                    case END -> cross - crossSize;
                    default -> 0;
                };
                if (vertical) {
                    c.x = padLeft + crossPos;
                    c.y = padTop + pos;
                    c.setSize(crossSize, size);
                } else {
                    c.x = padLeft + pos;
                    c.y = padTop + crossPos;
                    c.setSize(size, crossSize);
                }
                pos += size + gap + between;
            }
        } finally {
            laying = false;
        }
    }
}
