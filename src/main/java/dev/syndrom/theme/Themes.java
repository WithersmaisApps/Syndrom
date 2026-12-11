package dev.syndrom.theme;

import dev.syndrom.gfx.Color;
import dev.syndrom.gfx.Gfx;

/** The themes that come with Syndrom. */
public final class Themes {
    /** A modern dark interface with an amber accent. */
    public static final Theme DARK = new Dark();
    /** Aged paper, leather and gold: the look of an old book. */
    public static final Theme PARCHMENT = new Parchment();

    private Themes() {
    }

    // ================================================================== dark

    public static final class Dark extends Theme {
        public Dark() {
            background = 0xFF0E1115;
            panel = 0xFF1A1F26;
            panelAlt = 0xFF222932;
            border = 0xFF2E3640;
            borderLight = 0xFF3D4753;
            text = 0xFFE8ECF1;
            textDim = 0xFFA3AEBB;
            textFaint = 0xFF66707C;
            textOnAccent = 0xFF14100A;
            accent = 0xFFF2A93B;
            accentLight = 0xFFFFC96B;
            danger = 0xFFE5534B;
            success = 0xFF4FBF73;
            warning = 0xFFF2C94C;
            selection = 0x55F2A93B;
            radius = 5;
            textShadow = false;
        }

        @Override
        public void window(Gfx g, int w, int h) {
            g.shadow(0, 0, w, h, radius + 2, 8, 0xAA000000);
            g.roundGradient(0, 0, w, h, radius + 2, 0xFF1D232B, 0xFF14181D);
            g.roundBorder(0, 0, w, h, radius + 2, border);
            g.fill(radius + 3, 1, w - 2 * (radius + 3), 1, 0x22FFFFFF);
        }

        @Override
        public void card(Gfx g, int w, int h) {
            g.roundGradient(0, 0, w, h, radius, 0xFF222932, 0xFF1D232A);
            g.roundBorder(0, 0, w, h, radius, border);
        }

        @Override
        public void inset(Gfx g, int w, int h) {
            g.roundRect(0, 0, w, h, radius, 0xFF0F1318);
            g.roundBorder(0, 0, w, h, radius, 0xFF252C35);
        }

        @Override
        public void button(Gfx g, int w, int h, ButtonStyle style, float hover, float press, boolean enabled, boolean selected) {
            int top;
            int bottom;
            int edge;
            switch (style) {
                case PRIMARY -> {
                    top = accentLight;
                    bottom = accent;
                    edge = Color.darken(accent, 0.35F);
                }
                case DANGER -> {
                    top = Color.lighten(danger, 0.15F);
                    bottom = danger;
                    edge = Color.darken(danger, 0.4F);
                }
                case SUCCESS -> {
                    top = Color.lighten(success, 0.15F);
                    bottom = success;
                    edge = Color.darken(success, 0.4F);
                }
                case GHOST -> {
                    top = Color.withAlpha(0xFFFFFF, Math.round(18 * hover + (selected ? 20 : 0)));
                    bottom = top;
                    edge = selected ? accent : Color.withAlpha(0xFFFFFF, Math.round(14 * hover));
                }
                default -> {
                    top = 0xFF2F3743;
                    bottom = 0xFF252B35;
                    edge = selected ? accent : border;
                }
            }
            if (style != ButtonStyle.GHOST) {
                top = Color.lighten(top, 0.12F * hover);
                bottom = Color.lighten(bottom, 0.12F * hover);
                if (press > 0) {
                    top = Color.darken(top, 0.2F * press);
                    bottom = Color.darken(bottom, 0.2F * press);
                }
            }
            if (!enabled) {
                top = Color.fade(top, 0.45F);
                bottom = Color.fade(bottom, 0.45F);
                edge = Color.fade(edge, 0.45F);
            }
            g.roundGradient(0, 0, w, h, radius, top, bottom);
            g.roundBorder(0, 0, w, h, radius, edge);
            if (style != ButtonStyle.GHOST && enabled) {
                g.fill(radius, 1, w - 2 * radius, 1, 0x30FFFFFF);
            }
            if (selected && style == ButtonStyle.NORMAL) {
                g.roundBorder(1, 1, w - 2, h - 2, Math.max(0, radius - 1), Color.fade(accent, 0.45F));
            }
        }

        @Override
        public void tab(Gfx g, int w, int h, float hover, float selected) {
            g.roundRect(0, 0, w, h, radius, Color.withAlpha(0xFFFFFF, Math.round(16 * hover * (1.0F - selected))));
            if (selected > 0) {
                g.roundRect(0, 0, w, h, radius, Color.fade(0xFF2A323D, selected));
                g.fill(4, h - 2, w - 8, 2, Color.fade(accent, selected));
            }
        }

        @Override
        public void field(Gfx g, int w, int h, float focus, boolean enabled) {
            g.roundRect(0, 0, w, h, radius - 1, enabled ? 0xFF0F1318 : 0xFF14181D);
            g.roundBorder(0, 0, w, h, radius - 1, Color.lerp(0xFF2E3640, accent, focus));
        }

        @Override
        public void track(Gfx g, int x, int y, int w, int h, float fill) {
            g.roundRect(x, y, w, h, h / 2, 0xFF0B0E12);
            g.roundBorder(x, y, w, h, h / 2, 0xFF2A313A);
            int fw = Math.round((w - 2) * Math.max(0.0F, Math.min(1.0F, fill)));
            if (fw > 0) {
                g.roundGradient(x + 1, y + 1, Math.max(fw, 2), h - 2, Math.max(0, h / 2 - 1), accentLight, accent);
            }
        }

        @Override
        public void knob(Gfx g, int cx, int cy, float hover) {
            g.circle(cx, cy + 1, 6.5F, 0x66000000);
            g.circle(cx, cy, 6.0F, Color.lerp(0xFFDDE3EA, 0xFFFFFFFF, hover));
            g.circle(cx, cy, 3.0F, accent);
        }

        @Override
        public void scrollbar(Gfx g, int x, int y, int w, int h, boolean thumb, float hover) {
            if (thumb) {
                g.roundRect(x, y, w, h, w / 2, Color.lerp(0xFF59636F, 0xFF8793A1, hover));
            } else {
                g.roundRect(x, y, w, h, w / 2, 0x40000000);
            }
        }

        @Override
        public void toggle(Gfx g, int w, int h, float on, float hover) {
            g.roundRect(0, 0, w, h, h / 2, Color.lerp(0xFF39414C, accent, on));
            g.roundBorder(0, 0, w, h, h / 2, Color.lerp(border, Color.darken(accent, 0.4F), on));
            int k = h - 4;
            int kx = 2 + Math.round((w - k - 4) * on);
            g.circle(kx + k / 2.0F, h / 2.0F, k / 2.0F, Color.lerp(0xFFC9D1DA, 0xFFFFFFFF, Math.max(on, hover * 0.5F)));
        }

        @Override
        public void tooltip(Gfx g, int w, int h) {
            g.shadow(0, 0, w, h, 3, 4, 0x99000000);
            g.roundRect(0, 0, w, h, 3, 0xF2101419);
            g.roundBorder(0, 0, w, h, 3, Color.darken(accent, 0.45F));
        }

        @Override
        public void separator(Gfx g, int x, int y, int length, boolean horizontal) {
            if (horizontal) {
                g.fill(x, y, length, 1, border);
            } else {
                g.fill(x, y, 1, length, border);
            }
        }

        @Override
        public void row(Gfx g, int w, int h, boolean selected, float hover, int index) {
            if (selected) {
                g.roundRect(0, 0, w, h, 3, selection);
                g.fill(0, 2, 2, h - 4, accent);
            } else {
                if ((index & 1) == 1) {
                    g.fill(0, 0, w, h, 0x0CFFFFFF);
                }
                if (hover > 0) {
                    g.roundRect(0, 0, w, h, 3, Color.withAlpha(0xFFFFFF, Math.round(20 * hover)));
                }
            }
        }
    }

    // ================================================================== parchment

    public static final class Parchment extends Theme {
        private static final int PAPER = 0xFFE7D6AC;
        private static final int PAPER_DARK = 0xFFD6BF8A;
        private static final int LEATHER = 0xFF6B3A1E;
        private static final int LEATHER_DARK = 0xFF4A2812;
        private static final int GOLD = 0xFFC9A04A;

        public Parchment() {
            background = 0xFF2A170C;
            panel = PAPER;
            panelAlt = PAPER_DARK;
            border = 0xFF8A6A3A;
            borderLight = 0xFFB89457;
            text = 0xFF3B2A1A;
            textDim = 0xFF6B5236;
            textFaint = 0xFF9A8460;
            textOnAccent = 0xFFF6E7C0;
            accent = 0xFF8C2A1E;
            accentLight = 0xFFB23A2A;
            danger = 0xFF9B2020;
            success = 0xFF4C7A34;
            warning = 0xFFB07A1A;
            selection = 0x55B23A2A;
            radius = 3;
            textShadow = false;
        }

        /** A few ink spots and fibres, placed by a cheap hash so the page looks aged but never flickers. */
        private static void aging(Gfx g, int w, int h, int seed, int count) {
            int s = seed * 7919 + 13;
            for (int i = 0; i < count; i++) {
                s = s * 1103515245 + 12345;
                int px = ((s >>> 8) & 0xFFFF) % Math.max(1, w - 4) + 2;
                s = s * 1103515245 + 12345;
                int py = ((s >>> 8) & 0xFFFF) % Math.max(1, h - 4) + 2;
                s = s * 1103515245 + 12345;
                int kind = (s >>> 12) & 7;
                if (kind < 4) {
                    g.fill(px, py, 1, 1, 0x1A5A3A12);
                } else if (kind < 6) {
                    g.fill(px, py, 3 + (kind & 1), 1, 0x12684A1C);
                } else {
                    g.fill(px, py, 2, 2, 0x0E5A3A12);
                }
            }
        }

        @Override
        public void window(Gfx g, int w, int h) {
            g.shadow(0, 0, w, h, 3, 8, 0xCC000000);
            // leather cover
            g.roundGradient(0, 0, w, h, 6, 0xFF7B4524, LEATHER_DARK);
            g.roundBorder(0, 0, w, h, 6, 0xFF2A1408);
            g.roundBorder(2, 2, w - 4, h - 4, 5, Color.fade(GOLD, 0.7F));
            // the page block
            int m = 7;
            g.roundGradient(m, m, w - 2 * m, h - 2 * m, 2, 0xFFEBDCB4, 0xFFDCC794);
            g.border(m, m, w - 2 * m, h - 2 * m, 0xFF9A7A46);
            // darkened edges
            g.hGradient(m + 1, m + 1, 10, h - 2 * m - 2, 0x30503010, 0x00503010);
            g.hGradient(w - m - 11, m + 1, 10, h - 2 * m - 2, 0x00503010, 0x30503010);
            g.vGradient(m + 1, m + 1, w - 2 * m - 2, 8, 0x28503010, 0x00503010);
            g.vGradient(m + 1, h - m - 9, w - 2 * m - 2, 8, 0x00503010, 0x28503010);
            g.clip(m, m, w - 2 * m, h - 2 * m);
            aging(g, w, h, w * 31 + h, 90);
            g.unclip();
        }

        @Override
        public void card(Gfx g, int w, int h) {
            g.roundRect(0, 0, w, h, radius, 0x33A67C3A);
            g.roundBorder(0, 0, w, h, radius, 0xAA8A6A3A);
            g.roundBorder(2, 2, w - 4, h - 4, Math.max(0, radius - 1), 0x449A7A46);
        }

        @Override
        public void inset(Gfx g, int w, int h) {
            g.roundRect(0, 0, w, h, radius, 0x40805A22);
            g.roundBorder(0, 0, w, h, radius, 0xAA7A5A2A);
            g.fill(1, 1, w - 2, 2, 0x30301808);
        }

        @Override
        public void button(Gfx g, int w, int h, ButtonStyle style, float hover, float press, boolean enabled, boolean selected) {
            if (style == ButtonStyle.GHOST) {
                if (hover > 0 || selected) {
                    g.roundRect(0, 0, w, h, radius, Color.withAlpha(0x6B3A1E, Math.round(30 * hover + (selected ? 36 : 0))));
                }
                if (selected) {
                    g.fill(3, h - 2, w - 6, 1, accent);
                }
                return;
            }
            int top;
            int bottom;
            switch (style) {
                case PRIMARY -> {
                    top = 0xFFA23424;
                    bottom = 0xFF741F14;
                }
                case DANGER -> {
                    top = 0xFF8A2222;
                    bottom = 0xFF5E1414;
                }
                case SUCCESS -> {
                    top = 0xFF5C8A40;
                    bottom = 0xFF3C5E28;
                }
                default -> {
                    top = 0xFF855028;
                    bottom = LEATHER_DARK;
                }
            }
            top = Color.lighten(top, 0.14F * hover);
            bottom = Color.lighten(bottom, 0.14F * hover);
            if (press > 0) {
                top = Color.darken(top, 0.22F * press);
                bottom = Color.darken(bottom, 0.22F * press);
            }
            if (!enabled) {
                top = Color.lerp(top, PAPER_DARK, 0.6F);
                bottom = Color.lerp(bottom, PAPER_DARK, 0.6F);
            }
            g.roundGradient(0, 0, w, h, radius, top, bottom);
            g.roundBorder(0, 0, w, h, radius, enabled ? 0xFF2A1408 : 0xFF9A8460);
            g.roundBorder(1, 1, w - 2, h - 2, Math.max(0, radius - 1), Color.fade(selected ? accentLight : GOLD, enabled ? 0.85F : 0.3F));
        }

        @Override
        public void tab(Gfx g, int w, int h, float hover, float selected) {
            int base = Color.lerp(0xFF9A7440, accent, selected);
            base = Color.lighten(base, 0.12F * hover);
            g.roundGradient(0, 0, w, h + 3, radius, Color.lighten(base, 0.12F), Color.darken(base, 0.2F));
            g.roundBorder(0, 0, w, h + 3, radius, 0xFF2A1408);
            g.fill(2, 1, w - 4, 1, Color.fade(GOLD, 0.5F + 0.4F * selected));
        }

        @Override
        public void field(Gfx g, int w, int h, float focus, boolean enabled) {
            g.roundRect(0, 0, w, h, 2, 0x55FFF6DC);
            g.roundBorder(0, 0, w, h, 2, Color.lerp(0xFF8A6A3A, accent, focus));
        }

        @Override
        public void track(Gfx g, int x, int y, int w, int h, float fill) {
            g.roundRect(x, y, w, h, h / 2, 0x55805A22);
            g.roundBorder(x, y, w, h, h / 2, 0xFF7A5A2A);
            int fw = Math.round((w - 2) * Math.max(0.0F, Math.min(1.0F, fill)));
            if (fw > 0) {
                g.roundGradient(x + 1, y + 1, Math.max(fw, 2), h - 2, Math.max(0, h / 2 - 1), 0xFFB23A2A, 0xFF7A2216);
            }
        }

        @Override
        public void knob(Gfx g, int cx, int cy, float hover) {
            g.circle(cx, cy + 1, 6.5F, 0x66000000);
            g.circle(cx, cy, 6.0F, 0xFF2A1408);
            g.circle(cx, cy, 5.0F, Color.lerp(0xFFD9B45A, 0xFFF0D080, hover));
            g.circle(cx, cy, 2.0F, 0xFF7A2216);
        }

        @Override
        public void scrollbar(Gfx g, int x, int y, int w, int h, boolean thumb, float hover) {
            if (thumb) {
                g.roundRect(x, y, w, h, w / 2, Color.lerp(0xFF7A4A28, 0xFFA2683A, hover));
                g.roundBorder(x, y, w, h, w / 2, 0xFF2A1408);
            } else {
                g.roundRect(x, y, w, h, w / 2, 0x30503010);
            }
        }

        @Override
        public void toggle(Gfx g, int w, int h, float on, float hover) {
            g.roundRect(0, 0, w, h, h / 2, Color.lerp(0xFF9A8460, 0xFF5C8A40, on));
            g.roundBorder(0, 0, w, h, h / 2, 0xFF2A1408);
            int k = h - 4;
            int kx = 2 + Math.round((w - k - 4) * on);
            g.circle(kx + k / 2.0F, h / 2.0F, k / 2.0F, 0xFF2A1408);
            g.circle(kx + k / 2.0F, h / 2.0F, k / 2.0F - 1, Color.lerp(0xFFD9B45A, 0xFFF0D080, hover));
        }

        @Override
        public void tooltip(Gfx g, int w, int h) {
            g.shadow(0, 0, w, h, 2, 4, 0x99000000);
            g.roundRect(0, 0, w, h, 2, 0xFFF2E4BE);
            g.roundBorder(0, 0, w, h, 2, 0xFF2A1408);
            g.roundBorder(1, 1, w - 2, h - 2, 1, Color.fade(GOLD, 0.8F));
        }

        @Override
        public void separator(Gfx g, int x, int y, int length, boolean horizontal) {
            if (horizontal) {
                g.fill(x, y, length, 1, 0xAA8A6A3A);
                g.fill(x + length / 2 - 3, y - 1, 6, 3, 0xFF8A6A3A);
                g.fill(x + length / 2 - 1, y - 2, 2, 5, accent);
            } else {
                g.fill(x, y, 1, length, 0xAA8A6A3A);
            }
        }

        @Override
        public void row(Gfx g, int w, int h, boolean selected, float hover, int index) {
            if (selected) {
                g.roundRect(0, 0, w, h, 2, 0x44B23A2A);
                g.fill(0, 2, 2, h - 4, accent);
            } else {
                if ((index & 1) == 1) {
                    g.fill(0, 0, w, h, 0x10805A22);
                }
                if (hover > 0) {
                    g.roundRect(0, 0, w, h, 2, Color.withAlpha(0x6B3A1E, Math.round(28 * hover)));
                }
            }
        }
    }
}
