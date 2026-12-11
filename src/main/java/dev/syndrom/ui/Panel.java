package dev.syndrom.ui;

import dev.syndrom.gfx.Gfx;

/** A container with a themed background. */
public class Panel extends Widget {
    /** How the background is painted. */
    public enum Style {
        /** The main window of a screen. */
        WINDOW,
        /** A raised sub-panel. */
        CARD,
        /** A sunken area. */
        INSET,
        /** Nothing: a plain container. */
        NONE
    }

    public Style style;

    public Panel(int w, int h, Style style) {
        super(w, h);
        this.style = style;
    }

    public Panel(int w, int h) {
        this(w, h, Style.NONE);
    }

    @Override
    protected void paint(Gfx g, int mx, int my, float dt) {
        switch (style) {
            case WINDOW -> theme().window(g, w, h);
            case CARD -> theme().card(g, w, h);
            case INSET -> theme().inset(g, w, h);
            default -> {
            }
        }
    }
}
