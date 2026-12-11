package dev.syndrom.ui;

import dev.syndrom.gfx.Anim;
import dev.syndrom.gfx.Gfx;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import javax.annotation.Nullable;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** A single-line text input: caret, selection (keyboard and mouse), clipboard, placeholder, length limit and character filter. */
public class TextField extends Widget {
    private String text = "";
    private String placeholder = "";
    private int cursor;
    private int anchor;
    private int scroll;
    private int maxLength = 64;
    @Nullable
    private Predicate<Character> filter;
    @Nullable
    private Consumer<String> onChange;
    @Nullable
    private Consumer<String> onSubmit;
    private final Anim focusAnim = new Anim(0.0F, 18.0F);
    private int blink;

    public TextField(int w) {
        super(w, 18);
    }

    public TextField text(String s) {
        this.text = s.length() > maxLength ? s.substring(0, maxLength) : s;
        this.cursor = text.length();
        this.anchor = cursor;
        return this;
    }

    public String text() {
        return text;
    }

    public TextField placeholder(String s) {
        this.placeholder = s;
        return this;
    }

    public TextField maxLength(int n) {
        this.maxLength = n;
        return this;
    }

    public TextField filter(Predicate<Character> f) {
        this.filter = f;
        return this;
    }

    public TextField onChange(Consumer<String> c) {
        this.onChange = c;
        return this;
    }

    /** Called when Enter is pressed. */
    public TextField onSubmit(Consumer<String> c) {
        this.onSubmit = c;
        return this;
    }

    @Override
    public void tick() {
        super.tick();
        blink++;
    }

    private int textX() {
        return 5;
    }

    private int innerWidth() {
        return w - 10;
    }

    @Override
    protected void paint(Gfx g, int mx, int my, float dt) {
        boolean focus = focused();
        focusAnim.to(focus ? 1.0F : 0.0F);
        float f = focusAnim.update(dt);
        theme().field(g, w, h, f, enabled);
        var font = g.font;
        // keep the caret in view
        int cx = font.width(text.substring(0, cursor));
        if (cx - scroll > innerWidth() - 2) {
            scroll = cx - innerWidth() + 2;
        }
        if (cx - scroll < 0) {
            scroll = cx;
        }
        scroll = Math.max(0, scroll);
        g.clip(2, 1, w - 4, h - 2);
        int ty = (h - 8) / 2;
        if (text.isEmpty() && !focus) {
            g.text(placeholder, textX(), ty, theme().textFaint, false);
        }
        if (focus && anchor != cursor) {
            int a = font.width(text.substring(0, Math.min(anchor, cursor))) - scroll;
            int b = font.width(text.substring(0, Math.max(anchor, cursor))) - scroll;
            g.fill(textX() + a, 3, b - a, h - 6, theme().selection);
        }
        g.text(text, textX() - scroll, ty, enabled ? theme().text : theme().textFaint, theme().textShadow);
        if (focus && (blink / 10) % 2 == 0) {
            g.fill(textX() + cx - scroll, 3, 1, h - 6, theme().accent);
        }
        g.unclip();
    }

    private int indexAt(int mx) {
        var font = Minecraft.getInstance().font;
        int px = mx - textX() + scroll;
        return font.plainSubstrByWidth(text, Math.max(0, px)).length();
    }

    @Override
    public boolean mouseClicked(int mx, int my, int button) {
        if (!enabled || button != 0) {
            return false;
        }
        focus();
        capture();
        cursor = indexAt(mx);
        if (!Screen.hasShiftDown()) {
            anchor = cursor;
        }
        blink = 0;
        return true;
    }

    @Override
    public boolean mouseDragged(int mx, int my, int button, int dx, int dy) {
        cursor = indexAt(mx);
        return true;
    }

    @Override
    public boolean mouseReleased(int mx, int my, int button) {
        return true;
    }

    private void changed() {
        if (onChange != null) {
            onChange.accept(text);
        }
    }

    private void insert(String s) {
        int lo = Math.min(anchor, cursor);
        int hi = Math.max(anchor, cursor);
        StringBuilder clean = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (SharedConstants.isAllowedChatCharacter(c) && (filter == null || filter.test(c))) {
                clean.append(c);
            }
        }
        String next = text.substring(0, lo) + clean + text.substring(hi);
        if (next.length() > maxLength) {
            return;
        }
        text = next;
        cursor = lo + clean.length();
        anchor = cursor;
        blink = 0;
        changed();
    }

    private void deleteSelection() {
        int lo = Math.min(anchor, cursor);
        int hi = Math.max(anchor, cursor);
        text = text.substring(0, lo) + text.substring(hi);
        cursor = lo;
        anchor = lo;
        changed();
    }

    private void moveTo(int pos) {
        cursor = Math.max(0, Math.min(text.length(), pos));
        if (!Screen.hasShiftDown()) {
            anchor = cursor;
        }
        blink = 0;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (!focused() || !enabled) {
            return false;
        }
        if (Screen.isSelectAll(key)) {
            anchor = 0;
            cursor = text.length();
            return true;
        }
        if (Screen.isCopy(key)) {
            if (anchor != cursor) {
                Minecraft.getInstance().keyboardHandler.setClipboard(text.substring(Math.min(anchor, cursor), Math.max(anchor, cursor)));
            }
            return true;
        }
        if (Screen.isCut(key)) {
            if (anchor != cursor) {
                Minecraft.getInstance().keyboardHandler.setClipboard(text.substring(Math.min(anchor, cursor), Math.max(anchor, cursor)));
                deleteSelection();
            }
            return true;
        }
        if (Screen.isPaste(key)) {
            insert(Minecraft.getInstance().keyboardHandler.getClipboard());
            return true;
        }
        switch (key) {
            case 259 -> { // backspace
                if (anchor != cursor) {
                    deleteSelection();
                } else if (cursor > 0) {
                    text = text.substring(0, cursor - 1) + text.substring(cursor);
                    cursor--;
                    anchor = cursor;
                    changed();
                }
                return true;
            }
            case 261 -> { // delete
                if (anchor != cursor) {
                    deleteSelection();
                } else if (cursor < text.length()) {
                    text = text.substring(0, cursor) + text.substring(cursor + 1);
                    changed();
                }
                return true;
            }
            case 263 -> {
                moveTo(cursor - 1);
                return true;
            }
            case 262 -> {
                moveTo(cursor + 1);
                return true;
            }
            case 268 -> {
                moveTo(0);
                return true;
            }
            case 269 -> {
                moveTo(text.length());
                return true;
            }
            case 257, 335 -> {
                if (onSubmit != null) {
                    onSubmit.accept(text);
                }
                return true;
            }
            case 256 -> {
                SyScreen s = screen();
                if (s != null) {
                    s.focus(null);
                }
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (!focused() || !enabled) {
            return false;
        }
        insert(String.valueOf(c));
        return true;
    }
}
