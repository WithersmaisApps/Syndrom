package dev.syndrom.book;

import dev.syndrom.gfx.Gfx;
import dev.syndrom.theme.Themes;
import dev.syndrom.ui.SyScreen;

/** A full screen that shows a {@link Book} with the parchment theme. */
public class BookScreen extends SyScreen {
    private final Book book;
    private BookView view;
    private int keepPage;

    public BookScreen(Book book) {
        super(book.title);
        this.book = book;
        theme(Themes.PARCHMENT);
    }

    @Override
    protected void build(int width, int height) {
        int bw = Math.min(width - 24, 470);
        int bh = Math.min(height - 16, 280);
        view = new BookView(book, bw + 20, bh);
        view.x = (width - bw - 20) / 2;
        view.y = (height - bh) / 2;
        root().add(view);
        if (keepPage > 0) {
            view.goToPage(keepPage);
        }
    }

    @Override
    protected void relayout(int width, int height) {
        keepPage = view != null ? view.page() : 0;
        super.relayout(width, height);
    }

    @Override
    protected void drawBackdrop(Gfx g, int width, int height) {
        g.vGradient(0, 0, width, height, 0xC0150A04, 0xE0150A04);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (view != null && view.keyPressed(key, scan, mods)) {
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
