package dev.syndrom.gfx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * The drawing toolbox of Syndrom, a thin layer over {@link GuiGraphics}. It keeps its own origin (so widgets draw in their own
 * coordinates, and scissor rectangles stay correct, which a pose translation would not do), and adds the primitives vanilla
 * lacks: rounded rectangles, rings, horizontal gradients, soft shadows, lines, circles, triangles and scaled text.
 * Everything is built from rectangle fills, so it is cheap and needs no shader.
 */
public final class Gfx {
    public final GuiGraphics g;
    public final Font font;
    private int ox;
    private int oy;

    public Gfx(GuiGraphics g) {
        this.g = g;
        this.font = Minecraft.getInstance().font;
    }

    // ------------------------------------------------------------------ origin and clipping

    public void translate(int dx, int dy) {
        ox += dx;
        oy += dy;
    }

    public int originX() {
        return ox;
    }

    public int originY() {
        return oy;
    }

    /** Restricts drawing to a rectangle (in current coordinates) until {@link #unclip()}. Clips nest. */
    public void clip(int x, int y, int w, int h) {
        g.enableScissor(ox + x, oy + y, ox + x + Math.max(0, w), oy + y + Math.max(0, h));
    }

    public void unclip() {
        g.disableScissor();
    }

    // ------------------------------------------------------------------ rectangles

    public void fill(int x, int y, int w, int h, int argb) {
        if (w > 0 && h > 0 && (argb >>> 24) != 0) {
            g.fill(ox + x, oy + y, ox + x + w, oy + y + h, argb);
        }
    }

    /** Vertical gradient. */
    public void vGradient(int x, int y, int w, int h, int top, int bottom) {
        if (w > 0 && h > 0) {
            g.fillGradient(ox + x, oy + y, ox + x + w, oy + y + h, top, bottom);
        }
    }

    /** Horizontal gradient (drawn in column strips). */
    public void hGradient(int x, int y, int w, int h, int left, int right) {
        if (w <= 0 || h <= 0) {
            return;
        }
        int step = w > 160 ? 3 : w > 60 ? 2 : 1;
        for (int i = 0; i < w; i += step) {
            float t = w <= 1 ? 0.0F : (i + step / 2.0F) / w;
            fill(x + i, y, Math.min(step, w - i), h, Color.lerp(left, right, t));
        }
    }

    /** One-pixel (or thicker) frame inside the rectangle. */
    public void border(int x, int y, int w, int h, int argb, int thickness) {
        if (w <= 0 || h <= 0) {
            return;
        }
        fill(x, y, w, thickness, argb);
        fill(x, y + h - thickness, w, thickness, argb);
        fill(x, y + thickness, thickness, h - 2 * thickness, argb);
        fill(x + w - thickness, y + thickness, thickness, h - 2 * thickness, argb);
    }

    public void border(int x, int y, int w, int h, int argb) {
        border(x, y, w, h, argb, 1);
    }

    /** Horizontal inset (in pixels) of row {@code i} of a rounded corner of radius {@code r}. */
    private static int corner(int i, int r) {
        double dy = r - i - 0.5D;
        return r - (int) Math.floor(Math.sqrt(Math.max(0.0D, (double) r * r - dy * dy)));
    }

    /** Filled rectangle with rounded corners. */
    public void roundRect(int x, int y, int w, int h, int r, int argb) {
        if (w <= 0 || h <= 0 || (argb >>> 24) == 0) {
            return;
        }
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) {
            fill(x, y, w, h, argb);
            return;
        }
        for (int i = 0; i < r; i++) {
            int in = corner(i, r);
            fill(x + in, y + i, w - 2 * in, 1, argb);
            fill(x + in, y + h - 1 - i, w - 2 * in, 1, argb);
        }
        fill(x, y + r, w, h - 2 * r, argb);
    }

    /** Rounded rectangle with a vertical gradient. */
    public void roundGradient(int x, int y, int w, int h, int r, int top, int bottom) {
        if (w <= 0 || h <= 0) {
            return;
        }
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int i = 0; i < r; i++) {
            int in = corner(i, r);
            fill(x + in, y + i, w - 2 * in, 1, Color.lerp(top, bottom, (i + 0.5F) / h));
            fill(x + in, y + h - 1 - i, w - 2 * in, 1, Color.lerp(top, bottom, (h - 1 - i + 0.5F) / h));
        }
        if (h - 2 * r > 0) {
            g.fillGradient(ox + x, oy + y + r, ox + x + w, oy + y + h - r,
                    Color.lerp(top, bottom, (float) r / h), Color.lerp(top, bottom, (float) (h - r) / h));
        }
    }

    /** Frame (one pixel) following a rounded corner. */
    public void roundBorder(int x, int y, int w, int h, int r, int argb) {
        if (w <= 0 || h <= 0 || (argb >>> 24) == 0) {
            return;
        }
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) {
            border(x, y, w, h, argb);
            return;
        }
        int prev = corner(0, r);
        fill(x + prev, y, w - 2 * prev, 1, argb);
        fill(x + prev, y + h - 1, w - 2 * prev, 1, argb);
        for (int i = 1; i < r; i++) {
            int in = corner(i, r);
            int len = Math.max(1, prev - in);
            fill(x + in, y + i, len, 1, argb);
            fill(x + w - in - len, y + i, len, 1, argb);
            fill(x + in, y + h - 1 - i, len, 1, argb);
            fill(x + w - in - len, y + h - 1 - i, len, 1, argb);
            prev = in;
        }
        fill(x, y + r, 1, h - 2 * r, argb);
        fill(x + w - 1, y + r, 1, h - 2 * r, argb);
    }

    /** A soft drop shadow around a rectangle (draw it before the rectangle). */
    public void shadow(int x, int y, int w, int h, int r, int spread, int argb) {
        int a = Color.alpha(argb);
        for (int i = spread; i >= 1; i--) {
            float t = 1.0F - (float) i / (spread + 1);
            int c = Color.withAlpha(argb, Math.round(a * t * t * 0.55F));
            roundRect(x - i, y - i + 2, w + 2 * i, h + 2 * i, r + i, c);
        }
    }

    // ------------------------------------------------------------------ shapes

    public void circle(float cx, float cy, float radius, int argb) {
        int r = (int) Math.ceil(radius);
        for (int j = -r; j <= r; j++) {
            double half = Math.sqrt(Math.max(0.0D, radius * radius - (j + 0.5D) * (j + 0.5D)));
            int x0 = (int) Math.round(cx - half);
            int x1 = (int) Math.round(cx + half);
            fill(x0, Math.round(cy) + j, x1 - x0, 1, argb);
        }
    }

    public void ring(float cx, float cy, float radius, float thickness, int argb) {
        int r = (int) Math.ceil(radius);
        float inner = radius - thickness;
        for (int j = -r; j <= r; j++) {
            double yy = (j + 0.5D);
            double outerHalf = Math.sqrt(Math.max(0.0D, radius * radius - yy * yy));
            double innerHalf = Math.abs(yy) < inner ? Math.sqrt(Math.max(0.0D, inner * inner - yy * yy)) : 0.0D;
            int y = Math.round(cy) + j;
            if (innerHalf <= 0.0D) {
                int x0 = (int) Math.round(cx - outerHalf);
                int x1 = (int) Math.round(cx + outerHalf);
                fill(x0, y, x1 - x0, 1, argb);
            } else {
                int a0 = (int) Math.round(cx - outerHalf);
                int a1 = (int) Math.round(cx - innerHalf);
                int b0 = (int) Math.round(cx + innerHalf);
                int b1 = (int) Math.round(cx + outerHalf);
                fill(a0, y, Math.max(1, a1 - a0), 1, argb);
                fill(b0, y, Math.max(1, b1 - b0), 1, argb);
            }
        }
    }

    /** A line, drawn as runs of rectangles. */
    public void line(float x0, float y0, float x1, float y1, int argb, int thickness) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        int t = Math.max(1, thickness);
        int off = t / 2;
        if (Math.abs(dx) >= Math.abs(dy)) {
            if (x1 < x0) {
                float tx = x0;
                x0 = x1;
                x1 = tx;
                float ty = y0;
                y0 = y1;
                y1 = ty;
                dx = -dx;
                dy = -dy;
            }
            int xa = Math.round(x0);
            int xb = Math.round(x1);
            int runStart = xa;
            int runY = Math.round(y0);
            for (int x = xa; x <= xb; x++) {
                float f = dx == 0 ? 0 : (x - x0) / dx;
                int y = Math.round(y0 + dy * f);
                if (y != runY) {
                    fill(runStart, runY - off, x - runStart, t, argb);
                    runStart = x;
                    runY = y;
                }
            }
            fill(runStart, runY - off, xb - runStart + 1, t, argb);
        } else {
            if (y1 < y0) {
                float tx = x0;
                x0 = x1;
                x1 = tx;
                float ty = y0;
                y0 = y1;
                y1 = ty;
                dx = -dx;
                dy = -dy;
            }
            int ya = Math.round(y0);
            int yb = Math.round(y1);
            int runStart = ya;
            int runX = Math.round(x0);
            for (int y = ya; y <= yb; y++) {
                float f = dy == 0 ? 0 : (y - y0) / dy;
                int x = Math.round(x0 + dx * f);
                if (x != runX) {
                    fill(runX - off, runStart, t, y - runStart, argb);
                    runStart = y;
                    runX = x;
                }
            }
            fill(runX - off, runStart, t, yb - runStart + 1, argb);
        }
    }

    public void line(float x0, float y0, float x1, float y1, int argb) {
        line(x0, y0, x1, y1, argb, 1);
    }

    /** A filled triangle (scanlines). */
    public void triangle(float ax, float ay, float bx, float by, float cx, float cy, int argb) {
        int top = (int) Math.floor(Math.min(ay, Math.min(by, cy)));
        int bottom = (int) Math.ceil(Math.max(ay, Math.max(by, cy)));
        float[] xs = {ax, bx, cx};
        float[] ys = {ay, by, cy};
        for (int y = top; y < bottom; y++) {
            float yy = y + 0.5F;
            float lo = Float.MAX_VALUE;
            float hi = -Float.MAX_VALUE;
            for (int i = 0; i < 3; i++) {
                int j = (i + 1) % 3;
                float y0 = ys[i];
                float y1 = ys[j];
                if ((yy >= y0 && yy < y1) || (yy >= y1 && yy < y0)) {
                    float x = xs[i] + (xs[j] - xs[i]) * (yy - y0) / (y1 - y0);
                    lo = Math.min(lo, x);
                    hi = Math.max(hi, x);
                }
            }
            if (hi > lo) {
                int x0 = Math.round(lo);
                int x1 = Math.round(hi);
                fill(x0, y, Math.max(1, x1 - x0), 1, argb);
            }
        }
    }

    // ------------------------------------------------------------------ text

    public int width(String s) {
        return font.width(s);
    }

    public int lineHeight() {
        return font.lineHeight;
    }

    public void text(String s, int x, int y, int argb, boolean shadow) {
        g.drawString(font, s, ox + x, oy + y, argb, shadow);
    }

    public void text(String s, int x, int y, int argb) {
        text(s, x, y, argb, false);
    }

    public void textCentered(String s, int cx, int y, int argb, boolean shadow) {
        text(s, cx - font.width(s) / 2, y, argb, shadow);
    }

    public void textRight(String s, int right, int y, int argb, boolean shadow) {
        text(s, right - font.width(s), y, argb, shadow);
    }

    /** Text at a size other than the standard one. */
    public void textScaled(String s, float x, float y, float scale, int argb, boolean shadow) {
        g.pose().pushPose();
        g.pose().translate(ox + x, oy + y, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        g.drawString(font, s, 0, 0, argb, shadow);
        g.pose().popPose();
    }

    public void textCenteredScaled(String s, float cx, float y, float scale, int argb, boolean shadow) {
        textScaled(s, cx - font.width(s) * scale / 2.0F, y, scale, argb, shadow);
    }

    /** Cuts a string with an ellipsis so that it fits the width. */
    public String fit(String s, int maxWidth) {
        if (font.width(s) <= maxWidth) {
            return s;
        }
        String dots = "...";
        int avail = maxWidth - font.width(dots);
        if (avail <= 0) {
            return "";
        }
        return font.plainSubstrByWidth(s, avail) + dots;
    }

    /** Splits a text into lines that fit the width (breaks at spaces, honours {@code \n}). */
    public List<String> wrap(String s, int maxWidth) {
        return wrap(font, s, maxWidth);
    }

    /** Same as {@link #wrap(String, int)} without a drawing context (for measuring while building a screen). */
    public static List<String> wrap(Font font, String s, int maxWidth) {
        List<String> out = new ArrayList<>();
        for (String para : s.split("\n", -1)) {
            if (para.isEmpty()) {
                out.add("");
                continue;
            }
            StringBuilder line = new StringBuilder();
            for (String word : para.split(" ")) {
                String trial = line.length() == 0 ? word : line + " " + word;
                if (font.width(trial) <= maxWidth || line.length() == 0) {
                    if (line.length() == 0 && font.width(word) > maxWidth) {
                        // a word longer than the line: break it
                        String rest = word;
                        while (font.width(rest) > maxWidth) {
                            String part = font.plainSubstrByWidth(rest, maxWidth);
                            if (part.isEmpty()) {
                                break;
                            }
                            out.add(part);
                            rest = rest.substring(part.length());
                        }
                        line = new StringBuilder(rest);
                    } else {
                        line = new StringBuilder(trial);
                    }
                } else {
                    out.add(line.toString());
                    line = new StringBuilder(word);
                }
            }
            out.add(line.toString());
        }
        return out;
    }

    // ------------------------------------------------------------------ images and items

    public void item(ItemStack stack, int x, int y) {
        g.renderItem(stack, ox + x, oy + y);
    }

    public void itemDecorations(ItemStack stack, int x, int y) {
        g.renderItemDecorations(font, stack, ox + x, oy + y);
    }

    /** A region of a texture file, stretched to a size. */
    public void image(ResourceLocation tex, int x, int y, int w, int h, float u, float v, int uw, int vh, int texW, int texH) {
        g.blit(tex, ox + x, oy + y, w, h, u, v, uw, vh, texW, texH);
    }

    /** A whole texture, stretched to a size. */
    public void image(ResourceLocation tex, int x, int y, int w, int h, int texW, int texH) {
        g.blit(tex, ox + x, oy + y, w, h, 0.0F, 0.0F, texW, texH, texW, texH);
    }

    /** Tints the following images ({@code 1,1,1,1} to reset). */
    public void tint(float r, float gr, float b, float a) {
        g.setColor(r, gr, b, a);
    }
}
