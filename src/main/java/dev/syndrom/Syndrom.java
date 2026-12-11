package dev.syndrom;

/**
 * Syndrom: a small, fast and good-looking GUI toolkit for Minecraft Forge 1.20.1 mods.
 *
 * <p>Everything is drawn with plain {@code GuiGraphics} calls (no shaders, no extra textures), so a Syndrom screen costs next to
 * nothing and works with every resource pack. The pieces:
 * <ul>
 *   <li>{@code dev.syndrom.gfx}: {@link dev.syndrom.gfx.Gfx} (rounded rectangles, gradients, shadows, text, clipping),
 *       colours, easing and animated values;</li>
 *   <li>{@code dev.syndrom.theme}: themes that decide how everything looks ({@link dev.syndrom.theme.Themes#DARK},
 *       {@link dev.syndrom.theme.Themes#PARCHMENT}); write your own by extending {@link dev.syndrom.theme.Theme};</li>
 *   <li>{@code dev.syndrom.ui}: widgets, layout boxes, tabs, lists, dialogs, toasts and {@link dev.syndrom.ui.SyScreen};</li>
 *   <li>{@code dev.syndrom.book}: an old-book reader with automatic pagination and page-turn animation.</li>
 * </ul>
 *
 * <p>Licence: MIT. Source: https://github.com/syndrom-gui/syndrom
 */
public final class Syndrom {
    public static final String NAME = "Syndrom";
    public static final String VERSION = "1.0.0";

    private Syndrom() {
    }
}
