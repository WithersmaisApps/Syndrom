package dev.syndrom.book;

import dev.syndrom.gfx.Icon;

import java.util.ArrayList;
import java.util.List;

/** The content of a book: a title and chapters made of {@link Block}s. */
public final class Book {
    public final String title;
    public final String subtitle;
    public final String footer;
    private final List<Chapter> chapters = new ArrayList<>();

    public Book(String title, String subtitle, String footer) {
        this.title = title;
        this.subtitle = subtitle;
        this.footer = footer;
    }

    /** Starts a chapter; add blocks to the returned object. */
    public Chapter chapter(String title, Icon icon) {
        Chapter c = new Chapter(title, icon);
        chapters.add(c);
        return c;
    }

    public List<Chapter> chapters() {
        return chapters;
    }

    public static final class Chapter {
        public final String title;
        public final Icon icon;
        private final List<Block> blocks = new ArrayList<>();

        Chapter(String title, Icon icon) {
            this.title = title;
            this.icon = icon;
        }

        public Chapter add(Block... bs) {
            for (Block b : bs) {
                blocks.add(b);
            }
            return this;
        }

        public List<Block> blocks() {
            return blocks;
        }
    }
}
