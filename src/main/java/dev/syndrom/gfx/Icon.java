package dev.syndrom.gfx;

/**
 * Built-in vector-like icons, drawn with rectangles, lines and triangles at any size (10 to 16 px look best).
 * {@code icon.draw(g, x, y, size, color)} paints it in the square at (x, y).
 */
public enum Icon {
    PLUS, MINUS, CROSS, CHECK, UP, DOWN, LEFT, RIGHT, PLAY, STOP, LOOP, TRASH, PIN, LINK, SAVE, SPLIT, COUPLE, FLIP, GEAR, MAP,
    LIST, TRAIN, BOX, EDIT, BOOK, HORN, ENGINE, ROUTE, STATION, TANK, OPEN_BOX, CHEST;

    public void draw(Gfx g, int x, int y, int size, int c) {
        float u = size / 12.0F;
        switch (this) {
            case PLUS -> {
                g.fill(x + r(5 * u), y + r(1.5F * u), Math.max(2, r(2 * u)), r(9 * u), c);
                g.fill(x + r(1.5F * u), y + r(5 * u), r(9 * u), Math.max(2, r(2 * u)), c);
            }
            case MINUS -> g.fill(x + r(1.5F * u), y + r(5 * u), r(9 * u), Math.max(2, r(2 * u)), c);
            case CROSS -> {
                g.line(x + 2 * u, y + 2 * u, x + 10 * u, y + 10 * u, c, Math.max(1, r(1.6F * u)));
                g.line(x + 10 * u, y + 2 * u, x + 2 * u, y + 10 * u, c, Math.max(1, r(1.6F * u)));
            }
            case CHECK -> {
                g.line(x + 2 * u, y + 6.5F * u, x + 4.8F * u, y + 9.3F * u, c, Math.max(1, r(1.7F * u)));
                g.line(x + 4.8F * u, y + 9.3F * u, x + 10.2F * u, y + 2.7F * u, c, Math.max(1, r(1.7F * u)));
            }
            case UP -> g.triangle(x + 6 * u, y + 3 * u, x + 1.5F * u, y + 9 * u, x + 10.5F * u, y + 9 * u, c);
            case DOWN -> g.triangle(x + 1.5F * u, y + 3 * u, x + 10.5F * u, y + 3 * u, x + 6 * u, y + 9 * u, c);
            case LEFT -> g.triangle(x + 3 * u, y + 6 * u, x + 9 * u, y + 1.5F * u, x + 9 * u, y + 10.5F * u, c);
            case RIGHT -> g.triangle(x + 3 * u, y + 1.5F * u, x + 9 * u, y + 6 * u, x + 3 * u, y + 10.5F * u, c);
            case PLAY -> g.triangle(x + 2.5F * u, y + 1.5F * u, x + 10 * u, y + 6 * u, x + 2.5F * u, y + 10.5F * u, c);
            case STOP -> g.fill(x + r(2.5F * u), y + r(2.5F * u), r(7 * u), r(7 * u), c);
            case LOOP -> {
                g.ring(x + 6 * u, y + 6 * u, 4.5F * u, Math.max(1.0F, 1.4F * u), c);
                g.fill(x + r(6 * u), y + r(0.5F * u), r(5 * u), r(4 * u), 0);
                g.triangle(x + 6 * u, y + 0.5F * u, x + 10.5F * u, y + 2.5F * u, x + 6 * u, y + 4.5F * u, c);
            }
            case TRASH -> {
                g.fill(x + r(2 * u), y + r(2.5F * u), r(8 * u), Math.max(1, r(1.3F * u)), c);
                g.fill(x + r(4.5F * u), y + r(1 * u), r(3 * u), Math.max(1, r(1.3F * u)), c);
                g.fill(x + r(3 * u), y + r(4 * u), r(6 * u), r(6.5F * u), c);
                g.fill(x + r(5 * u), y + r(5 * u), Math.max(1, r(0.9F * u)), r(4 * u), 0x55000000);
                g.fill(x + r(7 * u), y + r(5 * u), Math.max(1, r(0.9F * u)), r(4 * u), 0x55000000);
            }
            case PIN -> {
                g.circle(x + 6 * u, y + 4.5F * u, 3.4F * u, c);
                g.triangle(x + 3 * u, y + 6 * u, x + 9 * u, y + 6 * u, x + 6 * u, y + 11 * u, c);
                g.circle(x + 6 * u, y + 4.5F * u, 1.2F * u, 0x66000000);
            }
            case LINK -> {
                g.ring(x + 4 * u, y + 6 * u, 3 * u, Math.max(1.0F, 1.3F * u), c);
                g.ring(x + 8 * u, y + 6 * u, 3 * u, Math.max(1.0F, 1.3F * u), c);
            }
            case SAVE -> {
                g.fill(x + r(1.5F * u), y + r(1.5F * u), r(9 * u), r(9 * u), c);
                g.fill(x + r(3.5F * u), y + r(1.5F * u), r(5 * u), r(3 * u), 0x66000000);
                g.fill(x + r(3 * u), y + r(7 * u), r(6 * u), r(3.5F * u), 0x66000000);
            }
            case SPLIT -> {
                g.fill(x + r(1 * u), y + r(5 * u), r(4 * u), Math.max(1, r(2 * u)), c);
                g.line(x + 5 * u, y + 6 * u, x + 10 * u, y + 2.5F * u, c, Math.max(1, r(1.5F * u)));
                g.line(x + 5 * u, y + 6 * u, x + 10 * u, y + 9.5F * u, c, Math.max(1, r(1.5F * u)));
                g.triangle(x + 11 * u, y + 1.5F * u, x + 8 * u, y + 2 * u, x + 10 * u, y + 4.5F * u, c);
                g.triangle(x + 11 * u, y + 10.5F * u, x + 8 * u, y + 10 * u, x + 10 * u, y + 7.5F * u, c);
            }
            case COUPLE -> {
                g.fill(x + r(0.5F * u), y + r(3.5F * u), r(4.5F * u), r(5 * u), c);
                g.fill(x + r(7 * u), y + r(3.5F * u), r(4.5F * u), r(5 * u), c);
                g.fill(x + r(4.5F * u), y + r(5.5F * u), r(3 * u), Math.max(1, r(1.4F * u)), c);
            }
            case FLIP -> {
                g.fill(x + r(2 * u), y + r(3.5F * u), r(8 * u), Math.max(1, r(1.4F * u)), c);
                g.triangle(x + 1 * u, y + 4.2F * u, x + 4 * u, y + 1.5F * u, x + 4 * u, y + 6.9F * u, c);
                g.fill(x + r(2 * u), y + r(7.5F * u), r(8 * u), Math.max(1, r(1.4F * u)), c);
                g.triangle(x + 11 * u, y + 8.2F * u, x + 8 * u, y + 5.5F * u, x + 8 * u, y + 10.9F * u, c);
            }
            case GEAR -> {
                g.circle(x + 6 * u, y + 6 * u, 3.8F * u, c);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4.0D;
                    g.fill(x + r((float) (6 * u + Math.cos(a) * 4.6F * u - 1 * u)), y + r((float) (6 * u + Math.sin(a) * 4.6F * u - 1 * u)),
                            Math.max(2, r(2 * u)), Math.max(2, r(2 * u)), c);
                }
                g.circle(x + 6 * u, y + 6 * u, 1.5F * u, 0x88000000);
            }
            case MAP -> {
                g.fill(x + r(1 * u), y + r(2 * u), r(10 * u), r(8 * u), c);
                g.line(x + 4.3F * u, y + 2 * u, x + 4.3F * u, y + 10 * u, 0x77000000);
                g.line(x + 7.7F * u, y + 2 * u, x + 7.7F * u, y + 10 * u, 0x77000000);
            }
            case LIST -> {
                for (int i = 0; i < 3; i++) {
                    g.fill(x + r(1 * u), y + r((2 + i * 3.2F) * u), Math.max(2, r(1.6F * u)), Math.max(1, r(1.6F * u)), c);
                    g.fill(x + r(4 * u), y + r((2 + i * 3.2F) * u), r(7 * u), Math.max(1, r(1.6F * u)), c);
                }
            }
            case TRAIN -> {
                g.fill(x + r(1 * u), y + r(3 * u), r(10 * u), r(5.5F * u), c);
                g.fill(x + r(2.5F * u), y + r(4 * u), r(2.4F * u), r(2 * u), 0x77000000);
                g.fill(x + r(6 * u), y + r(4 * u), r(2.4F * u), r(2 * u), 0x77000000);
                g.circle(x + 3.5F * u, y + 9.3F * u, 1.3F * u, c);
                g.circle(x + 8.5F * u, y + 9.3F * u, 1.3F * u, c);
            }
            case ENGINE -> {
                g.fill(x + r(1 * u), y + r(4 * u), r(7 * u), r(4.5F * u), c);
                g.fill(x + r(7 * u), y + r(2 * u), r(4 * u), r(6.5F * u), c);
                g.fill(x + r(2 * u), y + r(2 * u), r(2 * u), r(2 * u), c);
                g.circle(x + 3.2F * u, y + 9.4F * u, 1.4F * u, c);
                g.circle(x + 8.2F * u, y + 9.4F * u, 1.4F * u, c);
            }
            case BOX -> {
                g.fill(x + r(1 * u), y + r(2.5F * u), r(10 * u), r(7 * u), c);
                g.fill(x + r(5.4F * u), y + r(2.5F * u), Math.max(1, r(1.2F * u)), r(7 * u), 0x66000000);
                g.circle(x + 3.5F * u, y + 10 * u, 1.2F * u, c);
                g.circle(x + 8.5F * u, y + 10 * u, 1.2F * u, c);
            }
            case OPEN_BOX -> {
                g.fill(x + r(1 * u), y + r(5 * u), r(10 * u), r(4.5F * u), c);
                g.fill(x + r(2 * u), y + r(3 * u), r(3 * u), r(2 * u), c);
                g.fill(x + r(6 * u), y + r(2.5F * u), r(4 * u), r(2.5F * u), c);
                g.circle(x + 3.5F * u, y + 10 * u, 1.2F * u, c);
                g.circle(x + 8.5F * u, y + 10 * u, 1.2F * u, c);
            }
            case TANK -> {
                g.roundRect(x + r(0.5F * u), y + r(3 * u), r(11 * u), r(5.5F * u), r(2.5F * u), c);
                g.circle(x + 3.5F * u, y + 10 * u, 1.2F * u, c);
                g.circle(x + 8.5F * u, y + 10 * u, 1.2F * u, c);
            }
            case CHEST -> {
                g.fill(x + r(1 * u), y + r(3 * u), r(10 * u), r(7.5F * u), c);
                g.fill(x + r(1 * u), y + r(5.4F * u), r(10 * u), Math.max(1, r(1.1F * u)), 0x77000000);
                g.fill(x + r(5 * u), y + r(5 * u), r(2 * u), r(2.4F * u), 0xAAFFFFFF);
            }
            case EDIT -> {
                g.line(x + 2 * u, y + 10 * u, x + 9.5F * u, y + 2.5F * u, c, Math.max(2, r(2.2F * u)));
                g.fill(x + r(1.5F * u), y + r(10 * u), r(3 * u), Math.max(1, r(1.2F * u)), c);
            }
            case BOOK -> {
                g.fill(x + r(1 * u), y + r(2 * u), r(10 * u), r(8.5F * u), c);
                g.fill(x + r(5.5F * u), y + r(2 * u), Math.max(1, r(1 * u)), r(8.5F * u), 0x77000000);
            }
            case HORN -> {
                g.fill(x + r(1 * u), y + r(4.5F * u), r(3 * u), r(3 * u), c);
                g.triangle(x + 4 * u, y + 4.5F * u, x + 10 * u, y + 1.5F * u, x + 10 * u, y + 10.5F * u, c);
                g.triangle(x + 4 * u, y + 7.5F * u, x + 4 * u, y + 4.5F * u, x + 10 * u, y + 10.5F * u, c);
            }
            case ROUTE -> {
                g.circle(x + 2.5F * u, y + 9.5F * u, 1.8F * u, c);
                g.circle(x + 9.5F * u, y + 2.5F * u, 1.8F * u, c);
                g.line(x + 2.5F * u, y + 9.5F * u, x + 6 * u, y + 9.5F * u, c, Math.max(1, r(1.3F * u)));
                g.line(x + 6 * u, y + 9.5F * u, x + 6 * u, y + 2.5F * u, c, Math.max(1, r(1.3F * u)));
                g.line(x + 6 * u, y + 2.5F * u, x + 9.5F * u, y + 2.5F * u, c, Math.max(1, r(1.3F * u)));
            }
            case STATION -> {
                g.fill(x + r(5.4F * u), y + r(1 * u), Math.max(1, r(1.3F * u)), r(10 * u), c);
                g.fill(x + r(6.5F * u), y + r(1.5F * u), r(4.5F * u), r(3.5F * u), c);
                g.fill(x + r(2.5F * u), y + r(10.4F * u), r(7 * u), Math.max(1, r(1.2F * u)), c);
            }
        }
    }

    private static int r(float v) {
        return Math.round(v);
    }
}
