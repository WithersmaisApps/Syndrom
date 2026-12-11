package dev.syndrom.book;

import dev.syndrom.gfx.Color;
import dev.syndrom.gfx.Ease;
import dev.syndrom.gfx.Gfx;
import dev.syndrom.gfx.Icon;
import dev.syndrom.theme.Theme;
import dev.syndrom.ui.SyScreen;
import dev.syndrom.ui.Widget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.sounds.SoundEvents;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * An open book: two facing pages, chapter ribbons on the edge, a table of contents, and an animated page turn. The widget is
 * as wide as the book plus the ribbons. Use it with the parchment theme.
 */
public class BookView extends Widget {
    private static final int TAB = 20;
    private static final int BORDER = 7;
    private static final int PAD_SPINE = 14;
    private static final int PAD_OUTER = 11;
    private static final int PAD_V = 10;
    private static final float TURN_TIME = 0.5F;

    private static final class Page {
        final List<Block> blocks = new ArrayList<>();
        final List<Integer> ys = new ArrayList<>();

        void add(Block b, int y) {
            blocks.add(b);
            ys.add(y);
        }

        boolean isEmpty() {
            return blocks.isEmpty();
        }
    }

    private final Book book;
    private final List<Page> pages = new ArrayList<>();
    private int[] chapterPage = new int[0];
    private int spread;
    private int turnFrom;
    private int turnTo;
    private float turnT = 1.0F;
    private int textW;
    private int textH;

    public BookView(Book book, int w, int h) {
        super(w, h);
        this.book = book;
        paginate();
    }

    // ------------------------------------------------------------------ geometry

    private int bookW() {
        return w - TAB;
    }

    private int pageW() {
        return (bookW() - BORDER * 2) / 2;
    }

    private int pageH() {
        return h - BORDER * 2;
    }

    private int spineX() {
        return BORDER + pageW();
    }

    @Override
    protected void onResize() {
        int keep = currentPage();
        paginate();
        spread = Math.min(maxSpread(), spreadOf(keep));
        turnT = 1.0F;
    }

    /** The first page of the spread now shown (use it to restore the position after a rebuild). */
    public int page() {
        return currentPage();
    }

    private int currentPage() {
        return Math.max(0, 2 * spread);
    }

    private static int spreadOf(int page) {
        return (page + 1) / 2;
    }

    private int maxSpread() {
        return pages.size() / 2;
    }

    // ------------------------------------------------------------------ pagination

    private void paginate() {
        Font font = Minecraft.getInstance().font;
        textW = Math.max(40, pageW() - PAD_SPINE - PAD_OUTER);
        textH = Math.max(40, pageH() - PAD_V * 2 - 10);
        pages.clear();

        // the cover
        Blocks.Cover cover = new Blocks.Cover(book.title, book.subtitle, book.footer);
        cover.height = textH;
        Page cp = new Page();
        cp.add(cover, 0);
        pages.add(cp);

        // the table of contents: paginated twice, the first time only to know how many pages it takes
        int tocPages = paginateInto(font, tocBlocks(0), null).size();
        int base = 1 + tocPages;

        // chapters
        List<Block> flat = new ArrayList<>();
        for (int i = 0; i < book.chapters().size(); i++) {
            Book.Chapter c = book.chapters().get(i);
            flat.add(new Blocks.PageBreak(i));
            flat.add(Blocks.h1(c.title));
            flat.addAll(c.blocks());
        }
        chapterPage = new int[book.chapters().size()];
        List<Page> chapterPages = paginateInto(font, flat, chapterPage);
        for (int i = 0; i < chapterPage.length; i++) {
            chapterPage[i] += base;
        }
        pages.addAll(paginateInto(font, tocBlocks(base), null));
        pages.addAll(chapterPages);
    }

    private List<Block> tocBlocks(int base) {
        List<Block> out = new ArrayList<>();
        out.add(Blocks.h1(book.title.length() > 18 ? "❧" : book.title));
        out.add(Blocks.space(2));
        for (int i = 0; i < book.chapters().size(); i++) {
            Book.Chapter c = book.chapters().get(i);
            Blocks.Link link = new Blocks.Link((i + 1) + ". " + c.title, c.icon, chapterPage.length > i ? chapterPage[i] : 0);
            link.pageLabel = chapterPage.length > i ? String.valueOf(chapterPage[i]) : "";
            out.add(link);
        }
        return out;
    }

    private List<Page> paginateInto(Font font, List<Block> blocks, @Nullable int[] chapterStart) {
        List<Page> out = new ArrayList<>();
        Page cur = new Page();
        int y = 0;
        for (Block b : blocks) {
            if (b instanceof Blocks.PageBreak pb) {
                if (!cur.isEmpty()) {
                    out.add(cur);
                    cur = new Page();
                    y = 0;
                }
                if (chapterStart != null && pb.chapter >= 0 && pb.chapter < chapterStart.length) {
                    chapterStart[pb.chapter] = out.size();
                }
                continue;
            }
            Block rest = b;
            int guard = 0;
            while (rest != null && guard++ < 64) {
                int bh = rest.height(font, textW);
                if (y + bh <= textH) {
                    cur.add(rest, y);
                    y += bh + rest.gap();
                    rest = null;
                    continue;
                }
                Block[] parts = rest.split(font, textW, textH - y);
                if (parts != null) {
                    cur.add(parts[0], y);
                    out.add(cur);
                    cur = new Page();
                    y = 0;
                    rest = parts[1];
                } else if (!cur.isEmpty()) {
                    out.add(cur);
                    cur = new Page();
                    y = 0;
                } else {
                    cur.add(rest, y); // too tall for a page: it is cut off, but never lost
                    out.add(cur);
                    cur = new Page();
                    y = 0;
                    rest = null;
                }
            }
        }
        if (!cur.isEmpty()) {
            out.add(cur);
        }
        return out;
    }

    // ------------------------------------------------------------------ navigation

    public int pageCount() {
        return pages.size();
    }

    public boolean turning() {
        return turnT < 1.0F;
    }

    public void goToPage(int page) {
        goToSpread(spreadOf(Math.max(0, Math.min(pages.size() - 1, page))));
    }

    public void goToSpread(int target) {
        target = Math.max(0, Math.min(maxSpread(), target));
        if (target == spread || turning()) {
            return;
        }
        turnFrom = spread;
        turnTo = target;
        turnT = 0.0F;
        SyScreen.playSound(SoundEvents.BOOK_PAGE_TURN, 0.9F + 0.2F * (float) Math.random());
    }

    public void next() {
        goToSpread(spread + 1);
    }

    public void previous() {
        goToSpread(spread - 1);
    }

    /** Called with a chapter index, jumps to its first page. */
    public void goToChapter(int i) {
        if (i >= 0 && i < chapterPage.length) {
            goToPage(chapterPage[i]);
        }
    }

    private int chapterOfPage(int page) {
        int found = -1;
        for (int i = 0; i < chapterPage.length; i++) {
            if (chapterPage[i] <= page) {
                found = i;
            }
        }
        return found;
    }

    // ------------------------------------------------------------------ painting

    @Override
    protected void paint(Gfx g, int mx, int my, float dt) {
        if (turning()) {
            turnT = Math.min(1.0F, turnT + dt / TURN_TIME);
            if (turnT >= 1.0F) {
                spread = turnTo;
            }
        }
        Theme t = theme();
        boolean idle = !turning();
        drawTabs(g, mx, my, idle);
        t.window(g, bookW(), h);

        int shown = turning() ? turnFrom : spread;
        if (!turning()) {
            drawPage(g, 2 * spread - 1, true, mx, my, idle);
            drawPage(g, 2 * spread, false, mx, my, idle);
        } else {
            boolean forward = turnTo > turnFrom;
            float e = (float) Ease.IN_OUT_QUAD.ease(turnT);
            int a = shown;
            int b = turnTo;
            if (forward) {
                drawPage(g, 2 * a - 1, true, mx, my, false);
                drawPage(g, 2 * b, false, mx, my, false);
                if (e < 0.5F) {
                    scaledPage(g, 2 * a, false, 1.0F - 2.0F * e);
                } else {
                    scaledPage(g, 2 * b - 1, true, 2.0F * e - 1.0F);
                }
            } else {
                drawPage(g, 2 * b - 1, true, mx, my, false);
                drawPage(g, 2 * a, false, mx, my, false);
                if (e < 0.5F) {
                    scaledPage(g, 2 * a - 1, true, 1.0F - 2.0F * e);
                } else {
                    scaledPage(g, 2 * b, false, 2.0F * e - 1.0F);
                }
            }
        }
        drawSpine(g);
        drawNav(g, mx, my, idle, dt);
    }

    private void drawSpine(Gfx g) {
        int sx = spineX();
        g.hGradient(sx - 12, BORDER, 12, h - BORDER * 2, 0x00402A10, 0x38402A10);
        g.hGradient(sx, BORDER, 12, h - BORDER * 2, 0x38402A10, 0x00402A10);
        g.fill(sx, BORDER, 1, h - BORDER * 2, 0x60402A10);
    }

    private void drawPage(Gfx g, int idx, boolean left, int mx, int my, boolean hoverEnabled) {
        if (idx < 0 || idx >= pages.size()) {
            return;
        }
        Theme t = theme();
        Page pg = pages.get(idx);
        int px = left ? BORDER : spineX();
        int tx = px + (left ? PAD_OUTER : PAD_SPINE);
        int ty = BORDER + PAD_V;
        g.translate(tx, ty);
        for (int i = 0; i < pg.blocks.size(); i++) {
            Block b = pg.blocks.get(i);
            int y = pg.ys.get(i);
            int bmx = hoverEnabled ? mx - tx : -10000;
            int bmy = hoverEnabled ? my - ty - y : -10000;
            g.translate(0, y);
            b.draw(g, t, textW, bmx, bmy);
            g.translate(0, -y);
        }
        g.translate(-tx, -ty);
        if (idx >= 1) {
            String n = String.valueOf(idx);
            g.textCentered(n, px + pageW() / 2 + (left ? -3 : 3), h - BORDER - 11, t.textFaint, false);
        }
    }

    /** Draws a page squeezed horizontally against the spine, with a shadow that deepens as it gets thinner. */
    private void scaledPage(Gfx g, int idx, boolean left, float sx) {
        if (sx <= 0.015F) {
            return;
        }
        Theme t = theme();
        int px = left ? BORDER : spineX();
        float spineAbs = g.originX() + spineX();
        var pose = g.g.pose();
        pose.pushPose();
        pose.translate(spineAbs, 0.0F, 0.0F);
        pose.scale(sx, 1.0F, 1.0F);
        pose.translate(-spineAbs, 0.0F, 0.0F);
        g.fill(px, BORDER, pageW(), pageH(), t.panel);
        g.vGradient(px, BORDER, pageW(), pageH(), 0x10FFFFFF, 0x18402A10);
        drawPage(g, idx, left, 0, 0, false);
        int shade = Math.round((1.0F - sx) * 110.0F);
        g.fill(px, BORDER, pageW(), pageH(), Color.withAlpha(0x2A1408, shade));
        // the free edge of the page is a little darker, like a curled sheet
        if (left) {
            g.hGradient(px, BORDER, 14, pageH(), 0x30301808, 0x00301808);
        } else {
            g.hGradient(px + pageW() - 14, BORDER, 14, pageH(), 0x00301808, 0x30301808);
        }
        pose.popPose();
    }

    private void drawNav(Gfx g, int mx, int my, boolean idle, float dt) {
        Theme t = theme();
        int by = h - BORDER - 16;
        if (spread > 0 && !turning()) {
            boolean over = idle && inRect(mx, my, BORDER + 5, by, 18, 12);
            arrow(g, BORDER + 5, by, Icon.LEFT, over, t);
        }
        if (spread < maxSpread() && !turning()) {
            boolean over = idle && inRect(mx, my, bookW() - BORDER - 23, by, 18, 12);
            arrow(g, bookW() - BORDER - 23, by, Icon.RIGHT, over, t);
        }
        if (spread > 0 && !turning()) {
            boolean over = idle && inRect(mx, my, spineX() - 7, by, 14, 12);
            g.roundRect(spineX() - 7, by, 14, 12, 3, over ? Color.withAlpha(t.accent & 0xFFFFFF, 60) : 0x00000000);
            Icon.LIST.draw(g, spineX() - 5, by + 1, 10, over ? t.accent : t.textFaint);
        }
    }

    private void arrow(Gfx g, int x, int y, Icon icon, boolean over, Theme t) {
        if (over) {
            g.roundRect(x, y, 18, 12, 3, Color.withAlpha(t.accent & 0xFFFFFF, 60));
        }
        icon.draw(g, x + 4, y + 1, 10, over ? t.accent : t.textDim);
    }

    private void drawTabs(Gfx g, int mx, int my, boolean idle) {
        Theme t = theme();
        int cur = chapterOfPage(turning() ? Math.max(0, 2 * turnTo) : Math.max(0, 2 * spread));
        if (!turning() && spread == 0) {
            cur = -1;
        }
        for (int i = 0; i < chapterPage.length; i++) {
            int ty = 16 + i * 24;
            if (ty + 20 > h - 8) {
                break;
            }
            boolean sel = i == cur;
            boolean over = idle && mx >= bookW() - 2 && mx < w && my >= ty && my < ty + 20;
            int out = sel ? 18 : (over ? 14 : 8);
            int tx = bookW() - 6;
            int base = sel ? t.accent : Color.lerp(0xFF9A7440, t.accent, over ? 0.5F : 0.0F);
            g.roundGradient(tx, ty, out + 10, 20, 3, Color.lighten(base, 0.12F), Color.darken(base, 0.2F));
            g.roundBorder(tx, ty, out + 10, 20, 3, 0xFF2A1408);
            g.fill(tx + 6, ty + 2, out + 2, 1, 0x55FFFFFF);
            book.chapters().get(i).icon.draw(g, tx + 12, ty + 5, 10, 0xFFF6E7C0);
        }
    }

    private static boolean inRect(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // ------------------------------------------------------------------ events

    @Override
    public boolean contains(int mx, int my) {
        return mx >= 0 && my >= 0 && mx < w && my < h;
    }

    @Override
    public boolean mouseClicked(int mx, int my, int button) {
        if (button != 0 || turning()) {
            return true;
        }
        // ribbons
        if (mx >= bookW() - 2) {
            for (int i = 0; i < chapterPage.length; i++) {
                int ty = 16 + i * 24;
                if (ty + 20 > h - 8) {
                    break;
                }
                if (my >= ty && my < ty + 20) {
                    goToChapter(i);
                    return true;
                }
            }
            return true;
        }
        int by = h - BORDER - 16;
        if (spread > 0 && inRect(mx, my, BORDER + 5, by, 18, 12)) {
            previous();
            return true;
        }
        if (spread < maxSpread() && inRect(mx, my, bookW() - BORDER - 23, by, 18, 12)) {
            next();
            return true;
        }
        if (spread > 0 && inRect(mx, my, spineX() - 7, by, 14, 12)) {
            goToPage(1);
            return true;
        }
        // links
        for (int side = 0; side < 2; side++) {
            int idx = 2 * spread - 1 + side;
            if (idx < 0 || idx >= pages.size()) {
                continue;
            }
            Page pg = pages.get(idx);
            int tx = (side == 0 ? BORDER : spineX()) + (side == 0 ? PAD_OUTER : PAD_SPINE);
            int ty = BORDER + PAD_V;
            for (int i = 0; i < pg.blocks.size(); i++) {
                if (pg.blocks.get(i) instanceof Blocks.Link l) {
                    int y = ty + pg.ys.get(i);
                    if (mx >= tx && mx < tx + textW && my >= y && my < y + 15) {
                        SyScreen.playClick();
                        goToPage(l.targetPage);
                        return true;
                    }
                }
            }
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(int mx, int my, double delta) {
        if (delta < 0) {
            next();
        } else if (delta > 0) {
            previous();
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        switch (key) {
            case 262, 267, 68 -> { // right, page down, D
                next();
                return true;
            }
            case 263, 266, 65 -> { // left, page up, A
                previous();
                return true;
            }
            case 268 -> {
                goToPage(0);
                return true;
            }
            case 269 -> {
                goToSpread(maxSpread());
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    @Nullable
    @Override
    public List<String> findTooltip(int mx, int my) {
        if (mx >= bookW() - 2 && !turning()) {
            for (int i = 0; i < chapterPage.length; i++) {
                int ty = 16 + i * 24;
                if (ty + 20 > h - 8) {
                    break;
                }
                if (my >= ty && my < ty + 20) {
                    return List.of(book.chapters().get(i).title);
                }
            }
        }
        return null;
    }
}
