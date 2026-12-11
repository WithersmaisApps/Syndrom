# Syndrom

**A light, complete UI library for Minecraft Forge 1.20.1.** Vector-style graphics, themes, a full widget set, animated
screens and an old-book reader, all drawn with plain rectangles: no shaders, no textures to ship, no dependency besides
Minecraft and Forge.

Syndrom was written for the *TrainSimulator* mod (the Train Tweaker screen and the guide book), and is released under the
MIT licence so any mod can use it.

## What is inside

| Package | Content |
|---|---|
| `dev.syndrom.gfx` | `Gfx` (rounded rectangles, rings, circles, lines, triangles, soft shadows, horizontal gradients, scaled and wrapped text, items, images, correct scissor clipping), `Icon` (about 35 vector icons), `Color`, `Ease`, `Anim` (smoothed or tweened numbers) |
| `dev.syndrom.theme` | `Theme` (the contract), `Themes.DARK` (modern, amber accent) and `Themes.PARCHMENT` (leather, gold and aged paper) |
| `dev.syndrom.ui` | `SyScreen`, `Widget`, `Box` (row/column layout with weights), `Panel`, `Label`, `Button`, `Toggle`, `Slider`, `Stepper`, `TextField`, `ListView` (selection, double click, drag to reorder), `ScrollView`, `Tabs`, `Dropdown`, `Dialog` (confirm / prompt), `Toasts`, tooltips, `ProgressBar`, `ItemIcon`, `Image`, `Canvas` |
| `dev.syndrom.book` | `Book`, `Blocks` (headings, paragraphs, bullets, tables, callouts, item rows, pictures, custom), `BookView` (two-page spread, automatic pagination, table of contents, chapter ribbons, page-turn animation) and `BookScreen` |

## Quick start

```java
public class HelloScreen extends SyScreen {
    public HelloScreen() { super("Hello"); }

    @Override
    protected void build(int width, int height) {
        Panel window = new Panel(220, 120, Panel.Style.WINDOW);
        window.x = (width - 220) / 2;
        window.y = (height - 120) / 2;
        root().add(window);

        Box column = Box.column(196, 96).gap(8).pad(0);
        column.x = 12; column.y = 12;
        window.add(column);
        column.add(new Label("Hello, Syndrom").scale(1.4F));
        column.add(new Toggle("Enabled", 196).value(true));
        column.add(new Button("Close", 196, 20).primary().onClick(this::onClose));
    }
}
```

Open it from client code with `Minecraft.getInstance().setScreen(new HelloScreen())`.

A book:

```java
Book book = new Book("My Guide", "A short manual", "v1");
book.chapter("Start", Icon.BOOK)
    .add(Blocks.p("Welcome!"), Blocks.bullets("First", "Second"));
Minecraft.getInstance().setScreen(new BookScreen(book));
```

## Using it in a mod

Syndrom is plain source code with no mod entry point: copy `src/main/java/dev/syndrom` into your project (or add this
repository as a Git submodule and point `sourceSets.main.java.srcDir` at it) and, if you want to avoid class-path clashes
with another mod that does the same, relocate the package with your build tool.

Coordinates passed to widgets are always relative to the parent; `Gfx` keeps its own origin so scissor rectangles stay
correct whatever the nesting.

## Writing a theme

Extend `Theme`, fill the palette fields and implement the paint methods (`window`, `card`, `inset`, `button`, `tab`,
`field`, `track`, `knob`, `scrollbar`, `toggle`, `tooltip`, `separator`, `row`). Then call `screen.theme(myTheme)`.

## Building

`build.gradle` here compiles the sources against Minecraft 1.20.1 with ForgeGradle (`gradlew compileJava`).

## Licence

MIT, see `LICENSE`.
