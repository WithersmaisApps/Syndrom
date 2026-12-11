package dev.syndrom.book;

import dev.syndrom.gfx.Color;
import dev.syndrom.gfx.Gfx;
import dev.syndrom.gfx.Icon;
import dev.syndrom.theme.Theme;
import net.minecraft.client.gui.Font;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** The blocks that come with Syndrom's book module. */
public final class Blocks {
    /** Line height of body text. */
    public static final int LH = 11;

    private Blocks() {
    }

    // ------------------------------------------------------------------ shortcuts

    public static Block h1(String text) {
        return new Heading(text, 1);
    }

    public static Block h2(String text) {
        return new Heading(text, 2);
    }

    public static Block p(String text) {
        return new Paragraph(text);
    }

    public static Block bullets(String... items) {
        return new Bullets(List.of(items));
    }

    public static Block divider() {
        return new Divider();
    }

    public static Block space(int h) {
        return new Spacer(h);
    }

    public static Block tip(Icon icon, String title, String text) {
        return new Callout(icon, title, text);
    }

    // ------------------------------------------------------------------ page break

    /** Forces the next block onto a new page. A chapter starts with one. */
    public static final class PageBreak implements Block {
        public final int chapter;

        public PageBreak(int chapter) {
            this.chapter = chapter;
        }

        @Override
        public int height(Font font, int width) {
            return 0;
        }

        @Override
        public void draw(Gfx g, Theme theme, int width, int mx, int my) {
        }
    }

    // ------------------------------------------------------------------ heading

    public static final class Heading implements Block {
        private final String text;
        private final int level;
        private int cachedWidth = -1;
        private List<String> lines = List.of();

        public Heading(String text, int level) {
            this.text = text;
            this.level = level;
        }

        private float scale() {
            return level == 1 ? 1.5F : 1.0F;
        }

        private int lineHeight() {
            return Math.round(10 * scale());
        }

        private List<String> lines(Font font, int width) {
            if (cachedWidth != width) {
                cachedWidth = width;
                lines = Gfx.wrap(font, level == 1 ? text : "§l" + text, Math.round(width / scale()));
            }
            return lines;
        }

        @Override
        public int height(Font font, int width) {
            return lines(font, width).size() * lineHeight() + (level == 1 ? 10 : 3);
        }

        @Override
        public void draw(Gfx g, Theme t, int width, int mx, int my) {
            List<String> ls = lines(g.font, width);
            int y = 0;
            for (String s : ls) {
                if (level == 1) {
                    g.textCenteredScaled(s, width / 2.0F, y, scale(), t.accent, false);
                } else {
                    g.text(s, 0, y, t.accent, false);
                }
                y += lineHeight();
            }
            if (level == 1) {
                t.separator(g, width / 6, y + 4, width * 2 / 3, true);
            }
        }

        @Override
        public int gap() {
            return level == 1 ? 6 : 3;
        }
    }

    // ------------------------------------------------------------------ paragraph

    public static class Paragraph implements Block {
        private final String text;
        private int cachedWidth = -1;
        private List<String> lines = List.of();
        private final boolean centered;

        public Paragraph(String text) {
            this(text, false);
        }

        public Paragraph(String text, boolean centered) {
            this.text = text;
            this.centered = centered;
        }

        private Paragraph(List<String> lines, int width) {
            this.text = "";
            this.lines = lines;
            this.cachedWidth = width;
            this.centered = false;
        }

        private List<String> lines(Font font, int width) {
            if (cachedWidth != width) {
                cachedWidth = width;
                lines = Gfx.wrap(font, text, width);
            }
            return lines;
        }

        @Override
        public int height(Font font, int width) {
            return lines(font, width).size() * LH;
        }

        @Override
        public void draw(Gfx g, Theme t, int width, int mx, int my) {
            List<String> ls = lines(g.font, width);
            for (int i = 0; i < ls.size(); i++) {
                if (centered) {
                    g.textCentered(ls.get(i), width / 2, i * LH, t.text, false);
                } else {
                    g.text(ls.get(i), 0, i * LH, t.text, false);
                }
            }
        }

        @Nullable
        @Override
        public Block[] split(Font font, int width, int room) {
            List<String> ls = lines(font, width);
            int fit = room / LH;
            if (fit < 2 || ls.size() - fit < 2) {
                return null;
            }
            return new Block[]{new Paragraph(new ArrayList<>(ls.subList(0, fit)), width),
                    new Paragraph(new ArrayList<>(ls.subList(fit, ls.size())), width)};
        }
    }

    // ------------------------------------------------------------------ bullets

    public static final class Bullets implements Block {
        private final List<String> items;
        private int cachedWidth = -1;
        private List<List<String>> wrapped = List.of();

        public Bullets(List<String> items) {
            this.items = items;
        }

        private List<List<String>> wrapped(Font font, int width) {
            if (cachedWidth != width) {
                cachedWidth = width;
                wrapped = new ArrayList<>();
                for (String s : items) {
                    wrapped.add(Gfx.wrap(font, s, width - 10));
                }
            }
            return wrapped;
        }

        @Override
        public int height(Font font, int width) {
            int h = 0;
            for (List<String> w : wrapped(font, width)) {
                h += w.size() * LH + 2;
            }
            return Math.max(0, h - 2);
        }

        @Override
        public void draw(Gfx g, Theme t, int width, int mx, int my) {
            int y = 0;
            for (List<String> w : wrapped(g.font, width)) {
                g.fill(2, y + 4, 3, 3, t.accent);
                for (int i = 0; i < w.size(); i++) {
                    g.text(w.get(i), 10, y + i * LH, t.text, false);
                }
                y += w.size() * LH + 2;
            }
        }

        @Nullable
        @Override
        public Block[] split(Font font, int width, int room) {
            int h = 0;
            int count = 0;
            for (List<String> w : wrapped(font, width)) {
                int ih = w.size() * LH + 2;
                if (h + ih - 2 > room) {
                    break;
                }
                h += ih;
                count++;
            }
            if (count == 0 || count == items.size()) {
                return null;
            }
            return new Block[]{new Bullets(items.subList(0, count)), new Bullets(items.subList(count, items.size()))};
        }
    }

    // ------------------------------------------------------------------ small things

    public static final class Divider implements Block {
        @Override
        public int height(Font font, int width) {
            return 7;
        }

        @Override
        public void draw(Gfx g, Theme t, int width, int mx, int my) {
            t.separator(g, 0, 3, width, true);
        }
    }

    public static final class Spacer implements Block {
        private final int h;

        public Spacer(int h) {
            this.h = h;
        }

        @Override
        public int height(Font font, int width) {
            return h;
        }

        @Override
        public void draw(Gfx g, Theme t, int width, int mx, int my) {
        }

        @Override
        public int gap() {
            return 0;
        }
    }

    /** A boxed note with an icon and a title. */
    public static final class Callout implements Block {
        private final Icon icon;
        private final String title;
        private final String text;
        private int cachedWidth = -1;
        private List<String> lines = List.of();

        public Callout(Icon icon, String title, String text) {
            this.icon = icon;
            this.title = title;
            this.text = text;
        }

        private List<String> lines(Font font, int width) {
            if (cachedWidth != width) {
                cachedWidth = width;
                lines = Gfx.wrap(font, text, width - 14);
            }
            return lines;
        }

        @Override
        public int height(Font font, int width) {
            return 8 + 12 + lines(font, width).size() * LH;
        }

        @Override
        public void draw(Gfx g, Theme t, int width, int mx, int my) {
            List<String> ls = lines(g.font, width);
            int h = 8 + 12 + ls.size() * LH;
            t.card(g, width, h);
            icon.draw(g, 6, 5, 10, t.accent);
            g.text(title, 20, 6, t.accent, false);
            for (int i = 0; i < ls.size(); i++) {
                g.text(ls.get(i), 7, 18 + i * LH, t.text, false);
            }
        }
    }

    // ------------------------------------------------------------------ table

    /** A table: the first row is the header; columns share the width by weight. */
    public static final class Table implements Block {
        private final String[][] rows;
        private final float[] weights;
        private int cachedWidth = -1;
        private List<List<List<String>>> cells = List.of();
        private int[] rowHeights = new int[0];

        public Table(String[][] rows, float... weights) {
            this.rows = rows;
            this.weights = weights.length == rows[0].length ? weights : equal(rows[0].length);
        }

        private static float[] equal(int n) {
            float[] w = new float[n];
            java.util.Arrays.fill(w, 1.0F);
            return w;
        }

        private int[] colX(int width) {
            float total = 0;
            for (float w : weights) {
                total += w;
            }
            int[] x = new int[weights.length + 1];
            float acc = 0;
            for (int i = 0; i < weights.length; i++) {
                x[i] = Math.round(width * acc / total);
                acc += weights[i];
            }
            x[weights.length] = width;
            return x;
        }

        private void layout(Font font, int width) {
            if (cachedWidth == width) {
                return;
            }
            cachedWidth = width;
            int[] cx = colX(width);
            cells = new ArrayList<>();
            rowHeights = new int[rows.length];
            for (int r = 0; r < rows.length; r++) {
                List<List<String>> row = new ArrayList<>();
                int lines = 1;
                for (int c = 0; c < rows[r].length; c++) {
                    List<String> w = Gfx.wrap(font, rows[r][c], cx[c + 1] - cx[c] - 6);
                    row.add(w);
                    lines = Math.max(lines, w.size());
                }
                cells.add(row);
                rowHeights[r] = lines * LH + 3;
            }
        }

        @Override
        public int height(Font font, int width) {
            layout(font, width);
            int h = 0;
            for (int r : rowHeights) {
                h += r;
            }
            return h;
        }

        @Override
        public void draw(Gfx g, Theme t, int width, int mx, int my) {
            layout(g.font, width);
            int[] cx = colX(width);
            int y = 0;
            for (int r = 0; r < rows.length; r++) {
                if (r == 0) {
                    g.fill(0, 0, width, rowHeights[0], Color.withAlpha(t.accent & 0xFFFFFF, 40));
                    g.fill(0, rowHeights[0] - 1, width, 1, t.accent);
                } else {
                    g.translate(0, y);
                    t.row(g, width, rowHeights[r], false, 0.0F, r);
                    g.translate(0, -y);
                }
                for (int c = 0; c < rows[r].length; c++) {
                    List<String> w = cells.get(r).get(c);
                    for (int i = 0; i < w.size(); i++) {
                        g.text(r == 0 ? "§l" + w.get(i) : w.get(i), cx[c] + 3, y + 2 + i * LH, r == 0 ? t.accent : t.text, false);
                    }
                }
                y += rowHeights[r];
            }
        }
    }

    // ------------------------------------------------------------------ items

    /** A row of items with captions under them. */
    public static final class Items implements Block {
        private final List<ItemStack> stacks = new ArrayList<>();
        private final List<String> captions = new ArrayList<>();

        public Items add(ItemStack stack, String caption) {
            stacks.add(stack);
            captions.add(caption);
            return this;
        }

        @Override
        public int height(Font font, int width) {
            return 16 + 12;
        }

        @Override
        public void draw(Gfx g, Theme t, int width, int mx, int my) {
            int n = Math.max(1, stacks.size());
            int cell = width / n;
            for (int i = 0; i < stacks.size(); i++) {
                int cx = i * cell + cell / 2;
                g.item(stacks.get(i), cx - 8, 0);
                g.textCentered(g.fit(captions.get(i), cell - 2), cx, 19, t.textDim, false);
            }
        }
    }

    // ------------------------------------------------------------------ picture

    /** A texture, scaled to fit, in a frame. */
    public static final class Picture implements Block {
        private final ResourceLocation tex;
        private final int texW;
        private final int texH;
        private final int maxH;

        public Picture(ResourceLocation tex, int texW, int texH, int maxH) {
            this.tex = tex;
            this.texW = texW;
            this.texH = texH;
            this.maxH = maxH;
        }

        private int[] size(int width) {
            float s = Math.min((width - 8) / (float) texW, (maxH - 8) / (float) texH);
            return new int[]{Math.round(texW * s), Math.round(texH * s)};
        }

        @Override
        public int height(Font font, int width) {
            return size(width)[1] + 8;
        }

        @Override
        public void draw(Gfx g, Theme t, int width, int mx, int my) {
            int[] s = size(width);
            int x = (width - s[0] - 8) / 2;
            g.translate(x, 0);
            t.inset(g, s[0] + 8, s[1] + 8);
            g.image(tex, 4, 4, s[0], s[1], texW, texH);
            g.translate(-x, 0);
        }
    }

    // ------------------------------------------------------------------ custom

    @FunctionalInterface
    public interface Painter {
        void paint(Gfx g, Theme theme, int width, int height, int mx, int my);
    }

    /** Anything: you give the height and draw it yourself. */
    public static final class Custom implements Block {
        private final int h;
        private final Painter painter;

        public Custom(int h, Painter painter) {
            this.h = h;
            this.painter = painter;
        }

        @Override
        public int height(Font font, int width) {
            return h;
        }

        @Override
        public void draw(Gfx g, Theme t, int width, int mx, int my) {
            painter.paint(g, t, width, h, mx, my);
        }
    }

    // ------------------------------------------------------------------ link

    /** A line that jumps to a page when clicked (used by the table of contents). */
    public static final class Link implements Block {
        public final String text;
        @Nullable
        public final Icon icon;
        public int targetPage;
        public String pageLabel = "";

        public Link(String text, @Nullable Icon icon, int targetPage) {
            this.text = text;
            this.icon = icon;
            this.targetPage = targetPage;
        }

        @Override
        public int height(Font font, int width) {
            return 15;
        }

        @Override
        public void draw(Gfx g, Theme t, int width, int mx, int my) {
            boolean over = mx >= 0 && mx < width && my >= 0 && my < 15;
            if (over) {
                g.roundRect(-2, 0, width + 4, 14, 2, Color.withAlpha(t.accent & 0xFFFFFF, 34));
            }
            int x = 2;
            if (icon != null) {
                icon.draw(g, x, 2, 10, over ? t.accentLight : t.accent);
                x += 15;
            }
            String label = g.fit(text, width - x - 22);
            g.text(label, x, 3, over ? t.accent : t.text, false);
            // dotted leader
            int lw = g.width(label);
            for (int dx = x + lw + 4; dx < width - 18; dx += 4) {
                g.fill(dx, 10, 1, 1, t.textFaint);
            }
            g.textRight(pageLabel, width, 3, over ? t.accent : t.textDim, false);
        }

        @Override
        public int gap() {
            return 1;
        }
    }

    // ------------------------------------------------------------------ cover

    /** The title page: big title, ornaments and a subtitle, centred in the page. */
    public static final class Cover implements Block {
        private final String title;
        private final String subtitle;
        private final String footer;
        public int height = 180;

        public Cover(String title, String subtitle, String footer) {
            this.title = title;
            this.subtitle = subtitle;
            this.footer = footer;
        }

        @Override
        public int height(Font font, int width) {
            return height;
        }

        @Override
        public void draw(Gfx g, Theme t, int width, int mx, int my) {
            int cx = width / 2;
            int top = Math.max(8, height / 2 - 62);
            Icon.TRAIN.draw(g, cx - 14, top, 28, t.accent);
            t.separator(g, 8, top + 38, width - 16, true);
            List<String> lines = Gfx.wrap(g.font, title, Math.round((width - 8) / 1.8F));
            int y = top + 50;
            for (String l : lines) {
                g.textCenteredScaled("§l" + l, cx, y, 1.8F, t.accent, false);
                y += 19;
            }
            y += 4;
            for (String l : Gfx.wrap(g.font, subtitle, width - 12)) {
                g.textCentered(l, cx, y, t.textDim, false);
                y += LH;
            }
            t.separator(g, 8, y + 6, width - 16, true);
            if (!footer.isEmpty()) {
                g.textCentered(footer, cx, height - 12, t.textFaint, false);
            }
        }
    }
}
