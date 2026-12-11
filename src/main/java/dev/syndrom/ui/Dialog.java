package dev.syndrom.ui;

import dev.syndrom.gfx.Anim;
import dev.syndrom.gfx.Gfx;

import javax.annotation.Nullable;
import java.util.function.Consumer;

/** A modal window: a title, a message or custom content, and buttons. Open it with {@link #show(SyScreen)}. */
public class Dialog extends Widget {
    private final String title;
    private final Box body;
    private final Box buttons;
    private final Anim open = new Anim(0.0F, 16.0F);
    @Nullable
    private SyScreen shownOn;

    public Dialog(String title, int w) {
        super(w, 80);
        this.title = title;
        this.body = Box.column(w - 24, 10).gap(6).fit();
        this.buttons = Box.row(w - 24, 20).gap(6).justify(Box.Justify.END);
        add(body);
        add(buttons);
        open.set(0.0F);
    }

    /** The content area: add labels and fields to it. */
    public Box body() {
        return body;
    }

    public Dialog message(String text) {
        body.add(new Label(text).dim().fitWidth(w - 24));
        return this;
    }

    public Dialog button(String label, Runnable action) {
        return button(label, action, false);
    }

    /** Adds a button that runs the action and closes the dialog. */
    public Dialog button(String label, Runnable action, boolean primary) {
        Button b = Button.auto(label, 18);
        if (primary) {
            b.primary();
        }
        b.onClick(() -> {
            close();
            action.run();
        });
        buttons.add(b);
        return this;
    }

    public Dialog cancel(String label) {
        return button(label, () -> {
        });
    }

    /** Asks a yes/no question. */
    public static void confirm(SyScreen screen, String title, String message, String yes, String no, boolean danger, Runnable onYes) {
        Dialog d = new Dialog(title, 240).message(message);
        d.cancel(no);
        Button b = Button.auto(yes, 18);
        b.style(danger ? dev.syndrom.theme.Theme.ButtonStyle.DANGER : dev.syndrom.theme.Theme.ButtonStyle.PRIMARY);
        b.onClick(() -> {
            d.close();
            onYes.run();
        });
        d.buttons.add(b);
        d.show(screen);
    }

    /** Asks for a line of text. */
    public static void prompt(SyScreen screen, String title, String hint, String initial, String ok, String cancel, Consumer<String> onOk) {
        Dialog d = new Dialog(title, 240);
        TextField f = new TextField(216).placeholder(hint).text(initial);
        d.body.add(f);
        d.cancel(cancel);
        Button b = Button.auto(ok, 18).primary();
        b.onClick(() -> {
            String v = f.text().trim();
            d.close();
            if (!v.isEmpty()) {
                onOk.accept(v);
            }
        });
        d.buttons.add(b);
        f.onSubmit(v -> {
            String t = v.trim();
            d.close();
            if (!t.isEmpty()) {
                onOk.accept(t);
            }
        });
        d.show(screen);
        f.focus();
    }

    private void layoutAll() {
        body.x = 12;
        body.y = 30;
        body.setSize(w - 24, body.h);
        body.layout();
        buttons.x = 12;
        buttons.setSize(w - 24, 20);
        buttons.y = body.y + body.h + 10;
        buttons.layout();
        h = buttons.y + 20 + 12;
    }

    public void show(SyScreen screen) {
        shownOn = screen;
        layoutAll();
        x = (screen.width - w) / 2;
        y = (screen.height - h) / 2;
        screen.openOverlay(this, true);
        open.set(0.0F);
        open.to(1.0F);
    }

    public void close() {
        if (shownOn != null) {
            shownOn.closeOverlay(this);
            shownOn = null;
        }
    }

    @Override
    protected void paint(Gfx g, int mx, int my, float dt) {
        float o = open.update(dt);
        if (shownOn != null) {
            // dim everything behind
            int ax = absX();
            int ay = absY();
            g.translate(-ax, -ay);
            g.fill(0, 0, shownOn.width, shownOn.height, dev.syndrom.gfx.Color.fade(0x90000000, o));
            g.translate(ax, ay);
        }
        int slide = Math.round((1.0F - o) * 8.0F);
        g.translate(0, slide);
        theme().window(g, w, h);
        g.text(title, 12, 11, theme().text, theme().textShadow);
        theme().separator(g, 12, 24, w - 24, true);
        g.translate(0, -slide);
    }

    @Override
    protected void paintChildren(Gfx g, int mx, int my, float dt) {
        int slide = Math.round((1.0F - open.get()) * 8.0F);
        g.translate(0, slide);
        super.paintChildren(g, mx, my - slide, dt);
        g.translate(0, -slide);
    }

    @Override
    public boolean mouseClicked(int mx, int my, int button) {
        super.mouseClicked(mx, my, button);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 256) {
            close();
            return true;
        }
        return false;
    }
}
