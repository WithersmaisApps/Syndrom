package dev.syndrom.ui;

import dev.syndrom.gfx.Anim;
import dev.syndrom.gfx.Gfx;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** The small widgets: progress bar, separator, item icon, image and custom canvas. */
public final class Simple {
    private Simple() {
    }

    /** A bar that fills smoothly. */
    public static class ProgressBar extends Widget {
        private final Supplier<Float> value;
        @Nullable
        private Supplier<String> text;
        private final Anim shown = new Anim(0.0F, 10.0F);

        public ProgressBar(int w, int h, Supplier<Float> value) {
            super(w, h);
            this.value = value;
            this.shown.set(Math.max(0.0F, Math.min(1.0F, value.get())));
        }

        public ProgressBar text(Supplier<String> t) {
            this.text = t;
            return this;
        }

        @Override
        protected void paint(Gfx g, int mx, int my, float dt) {
            shown.to(Math.max(0.0F, Math.min(1.0F, value.get())));
            theme().track(g, 0, 0, w, h, shown.update(dt));
            if (text != null && h >= 9) {
                g.textCentered(text.get(), w / 2, (h - 8) / 2 + 1, theme().text, true);
            }
        }
    }

    /** A horizontal or vertical rule. */
    public static class Separator extends Widget {
        private final boolean horizontal;

        public Separator(int length, boolean horizontal) {
            super(horizontal ? length : 3, horizontal ? 3 : length);
            this.horizontal = horizontal;
        }

        @Override
        protected void paint(Gfx g, int mx, int my, float dt) {
            theme().separator(g, horizontal ? 0 : 1, horizontal ? 1 : 0, horizontal ? w : h, horizontal);
        }
    }

    /** An item, with its vanilla tooltip. */
    public static class ItemIcon extends Widget {
        private ItemStack stack;
        public boolean showCount = true;

        public ItemIcon(ItemStack stack) {
            super(16, 16);
            this.stack = stack;
            tip(() -> {
                List<String> lines = new ArrayList<>();
                var mc = Minecraft.getInstance();
                for (var c : this.stack.getTooltipLines(mc.player, TooltipFlag.Default.NORMAL)) {
                    lines.add(c.getString());
                }
                return lines;
            });
        }

        public ItemIcon stack(ItemStack s) {
            this.stack = s;
            return this;
        }

        @Override
        protected void paint(Gfx g, int mx, int my, float dt) {
            g.item(stack, 0, 0);
            if (showCount) {
                g.itemDecorations(stack, 0, 0);
            }
        }
    }

    /** A texture (or a region of it). */
    public static class Image extends Widget {
        private final ResourceLocation tex;
        private final float u;
        private final float v;
        private final int uw;
        private final int vh;
        private final int texW;
        private final int texH;

        public Image(ResourceLocation tex, int w, int h, int texW, int texH) {
            this(tex, w, h, 0, 0, texW, texH, texW, texH);
        }

        public Image(ResourceLocation tex, int w, int h, float u, float v, int uw, int vh, int texW, int texH) {
            super(w, h);
            this.tex = tex;
            this.u = u;
            this.v = v;
            this.uw = uw;
            this.vh = vh;
            this.texW = texW;
            this.texH = texH;
        }

        @Override
        protected void paint(Gfx g, int mx, int my, float dt) {
            g.image(tex, 0, 0, w, h, u, v, uw, vh, texW, texH);
        }
    }

    /** A rectangle drawn by a callback, with optional mouse handlers: for maps, previews and anything custom. */
    public static class Canvas extends Widget {
        @FunctionalInterface
        public interface Painter {
            void paint(Gfx g, int w, int h, int mouseX, int mouseY, float dt);
        }

        @FunctionalInterface
        public interface MouseHandler {
            /** @return whether the event was used */
            boolean handle(int x, int y, int button);
        }

        @FunctionalInterface
        public interface DragHandler {
            boolean handle(int x, int y, int button, int dx, int dy);
        }

        @FunctionalInterface
        public interface ScrollHandler {
            boolean handle(int x, int y, double delta);
        }

        private final Painter painter;
        @Nullable
        public MouseHandler onClick;
        @Nullable
        public MouseHandler onRelease;
        @Nullable
        public DragHandler onDrag;
        @Nullable
        public ScrollHandler onScroll;
        public boolean clip = true;

        public Canvas(int w, int h, Painter painter) {
            super(w, h);
            this.painter = painter;
        }

        @Override
        protected void paint(Gfx g, int mx, int my, float dt) {
            if (clip) {
                g.clip(0, 0, w, h);
            }
            painter.paint(g, w, h, mx, my, dt);
            if (clip) {
                g.unclip();
            }
        }

        @Override
        public boolean mouseClicked(int mx, int my, int button) {
            if (onClick != null && onClick.handle(mx, my, button)) {
                if (onDrag != null) {
                    capture();
                }
                return true;
            }
            return false;
        }

        @Override
        public boolean mouseReleased(int mx, int my, int button) {
            return onRelease != null && onRelease.handle(mx, my, button);
        }

        @Override
        public boolean mouseDragged(int mx, int my, int button, int dx, int dy) {
            return onDrag != null && onDrag.handle(mx, my, button, dx, dy);
        }

        @Override
        public boolean mouseScrolled(int mx, int my, double delta) {
            return onScroll != null && onScroll.handle(mx, my, delta);
        }
    }
}
