package dev.syndrom.theme;

import dev.syndrom.gfx.Gfx;

/**
 * A theme decides how every widget looks. Widgets never paint their own backgrounds: they ask the theme. Subclass it (or
 * tweak the colour fields of an existing theme) to restyle a whole interface.
 */
public abstract class Theme {
    /** The kinds of button a theme can paint. */
    public enum ButtonStyle {
        NORMAL, PRIMARY, DANGER, SUCCESS, GHOST
    }

    // ---- palette (ARGB)
    public int background;
    public int panel;
    public int panelAlt;
    public int border;
    public int borderLight;
    public int text;
    public int textDim;
    public int textFaint;
    public int textOnAccent;
    public int accent;
    public int accentLight;
    public int danger;
    public int success;
    public int warning;
    public int selection;
    public int shadow = 0x66000000;
    /** Corner radius of panels and buttons. */
    public int radius = 4;
    /** Whether plain text gets a drop shadow. */
    public boolean textShadow;

    /** Main window frame and background. */
    public abstract void window(Gfx g, int w, int h);

    /** A raised sub-panel inside a window. */
    public abstract void card(Gfx g, int w, int h);

    /** A sunken area (lists, previews). */
    public abstract void inset(Gfx g, int w, int h);

    /** @param hover 0..1 animated, @param press 0..1 animated, @param selected for toggled buttons */
    public abstract void button(Gfx g, int w, int h, ButtonStyle style, float hover, float press, boolean enabled, boolean selected);

    public abstract void tab(Gfx g, int w, int h, float hover, float selected);

    public abstract void field(Gfx g, int w, int h, float focus, boolean enabled);

    /** Track of a slider or a progress bar; {@code fill} is 0..1. */
    public abstract void track(Gfx g, int x, int y, int w, int h, float fill);

    public abstract void knob(Gfx g, int cx, int cy, float hover);

    public abstract void scrollbar(Gfx g, int x, int y, int w, int h, boolean thumb, float hover);

    /** A switch; {@code on} is 0..1 animated. */
    public abstract void toggle(Gfx g, int w, int h, float on, float hover);

    public abstract void tooltip(Gfx g, int w, int h);

    public abstract void separator(Gfx g, int x, int y, int length, boolean horizontal);

    /** Row background in lists. */
    public abstract void row(Gfx g, int w, int h, boolean selected, float hover, int index);

    /** Colour of a button label. */
    public int buttonText(ButtonStyle style, boolean enabled, boolean selected) {
        if (!enabled) {
            return textFaint;
        }
        return switch (style) {
            case PRIMARY, DANGER, SUCCESS -> textOnAccent;
            case GHOST -> selected ? accent : text;
            default -> text;
        };
    }
}
