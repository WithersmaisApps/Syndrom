package dev.syndrom.ui;

import dev.syndrom.gfx.Gfx;
import dev.syndrom.theme.Theme;
import dev.syndrom.theme.Themes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * The base class of a Syndrom screen: a root widget, a theme, overlays (dialogs, drop-down lists), toasts, tooltips, focus and
 * mouse capture. Override {@link #build(int, int)} to create the widgets.
 */
public abstract class SyScreen extends Screen {
    private final Root root = new Root();
    private final List<Widget> overlays = new ArrayList<>();
    private final List<Boolean> modal = new ArrayList<>();
    private final Toasts toasts = new Toasts();
    private Theme theme = Themes.DARK;
    @Nullable
    private Widget focused;
    @Nullable
    private Widget captured;
    private boolean built;
    private long lastNanos = System.nanoTime();
    private int tipX = Integer.MIN_VALUE;
    private int tipY = Integer.MIN_VALUE;
    private float tipTime;

    protected SyScreen(String title) {
        super(Component.literal(title));
        root.owner = this;
    }

    /** The invisible full-screen widget that holds everything. */
    private static final class Root extends Widget {
        Root() {
            super(0, 0);
        }
    }

    // ------------------------------------------------------------------ to override

    /** Creates the widgets. Called when the screen opens and again when the window is resized (see {@link #relayout}). */
    protected abstract void build(int width, int height);

    /** Called on a window resize: the default builds everything again. Override for a cheaper re-layout. */
    protected void relayout(int width, int height) {
        root.clear();
        build(width, height);
    }

    /** Draws what is behind the widgets. The default dims the game. */
    protected void drawBackdrop(Gfx g, int width, int height) {
        g.vGradient(0, 0, width, height, 0xB0070A0E, 0xD0070A0E);
    }

    // ------------------------------------------------------------------ access

    public Widget root() {
        return root;
    }

    public Theme theme() {
        return theme;
    }

    public void theme(Theme theme) {
        this.theme = theme;
    }

    public Toasts toasts() {
        return toasts;
    }

    public void toast(String text) {
        toasts.push(text, Toasts.Kind.INFO);
    }

    public void toast(String text, Toasts.Kind kind) {
        toasts.push(text, kind);
    }

    @Nullable
    public Widget focused() {
        return focused;
    }

    public void focus(@Nullable Widget w) {
        focused = w;
    }

    void capture(@Nullable Widget w) {
        captured = w;
    }

    /** Opens a widget above everything else. A modal overlay blocks the widgets below it. */
    public void openOverlay(Widget overlay, boolean isModal) {
        overlay.owner = this;
        overlays.add(overlay);
        modal.add(isModal);
    }

    public void closeOverlay(Widget overlay) {
        int i = overlays.indexOf(overlay);
        if (i >= 0) {
            overlays.remove(i);
            modal.remove(i);
            overlay.owner = null;
            if (focused != null && isInside(focused, overlay)) {
                focused = null;
            }
        }
    }

    private static boolean isInside(Widget w, Widget ancestor) {
        Widget c = w;
        while (c != null) {
            if (c == ancestor) {
                return true;
            }
            c = c.parent;
        }
        return false;
    }

    private boolean blocked() {
        return modal.contains(Boolean.TRUE);
    }

    public static void playClick() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    public static void playSound(net.minecraft.sounds.SoundEvent ev, float pitch) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ev, pitch));
    }

    // ------------------------------------------------------------------ vanilla plumbing

    @Override
    protected void init() {
        root.setSize(width, height);
        if (!built) {
            built = true;
            build(width, height);
        } else {
            overlays.clear();
            modal.clear();
            focused = null;
            captured = null;
            relayout(width, height);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        root.tick();
        for (Widget o : new ArrayList<>(overlays)) {
            o.tick();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        long now = System.nanoTime();
        float dt = Math.min(0.1F, (now - lastNanos) / 1.0E9F);
        lastNanos = now;
        Gfx g = new Gfx(graphics);
        drawBackdrop(g, width, height);
        boolean block = blocked();
        root.render(g, block ? -10000 : mouseX, block ? -10000 : mouseY, dt);
        for (int i = 0; i < overlays.size(); i++) {
            Widget o = overlays.get(i);
            boolean top = i == overlays.size() - 1;
            o.render(g, top ? mouseX : -10000, top ? mouseY : -10000, dt);
        }
        toasts.render(g, width, height, theme, dt);
        drawTooltip(g, mouseX, mouseY, dt);
    }

    private void drawTooltip(Gfx g, int mx, int my, float dt) {
        if (mx != tipX || my != tipY) {
            tipX = mx;
            tipY = my;
            tipTime = 0.0F;
            return;
        }
        tipTime += dt;
        if (tipTime < 0.35F || captured != null) {
            return;
        }
        List<String> lines;
        if (!overlays.isEmpty()) {
            Widget top = overlays.get(overlays.size() - 1);
            lines = top.findTooltip(mx - top.absX(), my - top.absY());
        } else {
            lines = root.findTooltip(mx, my);
        }
        if (lines == null || lines.isEmpty()) {
            return;
        }
        int tw = 0;
        List<String> wrapped = new ArrayList<>();
        for (String s : lines) {
            for (String part : g.wrap(s, 200)) {
                wrapped.add(part);
                tw = Math.max(tw, g.width(part));
            }
        }
        int boxW = tw + 12;
        int boxH = wrapped.size() * (g.lineHeight() + 1) + 9;
        int px = Math.min(mx + 12, width - boxW - 2);
        int py = Math.min(my + 14, height - boxH - 2);
        if (px < 2) {
            px = 2;
        }
        if (py < 2) {
            py = 2;
        }
        float fade = Math.min(1.0F, (tipTime - 0.35F) * 8.0F);
        g.g.pose().pushPose();
        g.g.pose().translate(0, 0, 400);
        g.translate(px, py);
        theme.tooltip(g, boxW, boxH);
        for (int i = 0; i < wrapped.size(); i++) {
            g.text(wrapped.get(i), 6, 5 + i * (g.lineHeight() + 1), dev.syndrom.gfx.Color.fade(i == 0 ? theme.text : theme.textDim, fade), false);
        }
        g.translate(-px, -py);
        g.g.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = (int) Math.floor(mx);
        int y = (int) Math.floor(my);
        captured = null;
        if (!overlays.isEmpty()) {
            Widget top = overlays.get(overlays.size() - 1);
            boolean inside = top.contains(x - top.x, y - top.y);
            if (inside && top.mouseClicked(x - top.x, y - top.y, button)) {
                return true;
            }
            if (modal.get(modal.size() - 1)) {
                return true;
            }
            // a pop-up: a click elsewhere closes it and goes on to the widget below
            closeOverlay(top);
        }
        focused = null;
        return root.mouseClicked(x, y, button) || super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        Widget c = captured;
        captured = null;
        if (c != null) {
            c.mouseReleased((int) Math.floor(mx) - c.absX(), (int) Math.floor(my) - c.absY(), button);
            return true;
        }
        return root.mouseReleased((int) mx, (int) my, button) || super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        Widget c = captured;
        if (c != null) {
            return c.mouseDragged((int) Math.floor(mx) - c.absX(), (int) Math.floor(my) - c.absY(), button, (int) Math.round(dx), (int) Math.round(dy));
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        int x = (int) Math.floor(mx);
        int y = (int) Math.floor(my);
        if (!overlays.isEmpty()) {
            Widget top = overlays.get(overlays.size() - 1);
            if (top.mouseScrolled(x - top.x, y - top.y, delta)) {
                return true;
            }
            if (modal.get(modal.size() - 1)) {
                return true;
            }
        }
        return root.mouseScrolled(x, y, delta) || super.mouseScrolled(mx, my, delta);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (focused != null && focused.keyPressed(key, scan, mods)) {
            return true;
        }
        if (!overlays.isEmpty()) {
            Widget top = overlays.get(overlays.size() - 1);
            if (top.keyPressed(key, scan, mods)) {
                return true;
            }
            if (key == 256) { // escape closes the top overlay first
                closeOverlay(top);
                return true;
            }
        }
        if (root.keyPressed(key, scan, mods)) {
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (focused != null && focused.charTyped(c, mods)) {
            return true;
        }
        return super.charTyped(c, mods);
    }
}
