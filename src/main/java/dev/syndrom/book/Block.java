package dev.syndrom.book;

import dev.syndrom.gfx.Gfx;
import dev.syndrom.theme.Theme;
import net.minecraft.client.gui.Font;

import javax.annotation.Nullable;

/**
 * One piece of content on a book page: a heading, a paragraph, a table, a picture... Blocks know their height for a given
 * width, so the paginator can lay them out, and they may offer to split themselves across two pages.
 */
public interface Block {
    /** Height in pixels when drawn at the given width. */
    int height(Font font, int width);

    /**
     * Draws the block; the graphics origin is its top-left corner.
     *
     * @param mx mouse x relative to the block (far outside when the mouse is not over the page)
     * @param my mouse y relative to the block
     */
    void draw(Gfx g, Theme theme, int width, int mx, int my);

    /** Empty space left under the block. */
    default int gap() {
        return 5;
    }

    /**
     * Cuts the block so that the first part is at most {@code room} pixels high.
     *
     * @return {the part that fits, the rest}, or {@code null} if the block cannot be cut there
     */
    @Nullable
    default Block[] split(Font font, int width, int room) {
        return null;
    }
}
