package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.service.impl.EspressoIllustrations.*;

import java.awt.*;
import java.awt.geom.*;

/** Reusable side and three-quarter views. All readings are supplied by the scene. */
final class EspressoWorkstation {
    private static final Color DARK_STEEL = new Color(0x273230);
    private static final Color STEEL_EDGE = new Color(0x83928C);
    private static final Color COFFEE = new Color(0x713D24);

    private EspressoWorkstation() {}

    static void machine(Graphics2D parent, int x, int y, double size, boolean active) {
        var g = part(parent, x, y, size);
        try {
            shadow(g, -18, 302, 528, 33);
            fill(
                    g,
                    24,
                    25,
                    452,
                    273,
                    28,
                    new GradientPaint(10, 40, new Color(0x81877A), 455, 259, DARK_STEEL));
            fill(
                    g,
                    361,
                    49,
                    95,
                    228,
                    16,
                    new GradientPaint(360, 0, new Color(0x785A46), 455, 0, BRAND));
            fill(g, 25, 95, 334, 183, 21, DARK_STEEL);
            fill(
                    g,
                    42,
                    103,
                    296,
                    169,
                    11,
                    new GradientPaint(0, 100, new Color(0x353D37), 0, 273, new Color(0x54594D)));
            fill(g, 9, 37, 351, 72, 20, metal(9, 351));
            fill(g, 19, 41, 331, 4, 3, new Color(0xEBE8DC));
            for (int i = 0; i < 5; i++) {
                fill(g, 206 + 24 * i, 61, 16, 23, 5, DARK_STEEL);
                oval(
                        g,
                        211 + 24 * i,
                        68,
                        5,
                        5,
                        active && i == 1 ? new Color(0xD2C878) : STEEL_EDGE);
            }
            fill(g, 96, 92, 144, 32, 12, metal(96, 144));
            oval(g, 98, 111, 139, 23, DARK_STEEL);
            oval(g, 110, 111, 117, 15, STEEL_EDGE);
            fill(g, 289, 85, 22, 38, 12, DARK_STEEL);
            g.setColor(STEEL_EDGE);
            g.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new QuadCurve2D.Double(299, 118, 325, 163, 302, 211));
            fill(g, 20, 272, 349, 34, 10, metal(20, 349));
            for (int i = 0; i < 13; i++) fill(g, 31 + i * 24, 279, 17, 3, 3, DARK_STEEL);
            fill(g, 37, 302, 38, 12, 5, DARK_STEEL);
            fill(g, 312, 302, 38, 12, 5, DARK_STEEL);
            label(g, "BREWSKILL", 38, 76, 14, BRAND);
        } finally {
            g.dispose();
        }
    }

    static void grinder(Graphics2D parent, int x, int y, double size, boolean active) {
        var g = part(parent, x, y, size);
        try {
            shadow(g, 9, 328, 278, 29);
            fill(
                    g,
                    50,
                    81,
                    212,
                    256,
                    23,
                    new GradientPaint(49, 115, new Color(0x3C4843), 246, 294, DARK_STEEL));
            fill(g, 63, 98, 176, 62, 12, metal(63, 176));
            fill(g, 68, 103, 164, 3, 3, new Color(0xE8EADF));
            fill(g, 77, 168, 111, 84, 15, new Color(0x1C261F));
            fill(g, 106, 160, 59, 46, 10, metal(106, 59));
            fill(g, 117, 190, 36, 13, 4, DARK_STEEL);
            fill(g, 211, 177, 34, 95, 10, BRAND);
            fill(g, 27, 311, 224, 30, 12, metal(27, 224));
            var hopper = new Path2D.Double();
            hopper.moveTo(48, 20);
            hopper.lineTo(233, 20);
            hopper.quadTo(219, 94, 180, 97);
            hopper.lineTo(98, 97);
            hopper.quadTo(64, 88, 48, 20);
            hopper.closePath();
            g.setPaint(
                    new GradientPaint(48, 12, new Color(0xA08F71), 212, 92, new Color(0x575449)));
            g.fill(hopper);
            Shape previous = g.getClip();
            g.clip(hopper);
            for (int index = 0; index < 44; index++) {
                int bx = 58 + (index * 46 + index * index * 29) % 172;
                int by = 32 + (index * 25 + index * index * 11) % 64;
                oval(g, bx, by, 18, 9, new Color(0x754931));
                g.setColor(new Color(0xB58155));
                g.draw(new QuadCurve2D.Double(bx + 5, by + 5, bx + 9, by + 3, bx + 13, by + 5));
            }
            g.setClip(previous);
            fill(g, 44, 11, 193, 17, 10, DARK_STEEL);
            fill(g, 193, 116, 33, 25, 8, DARK_STEEL);
            oval(g, 203, 124, 8, 8, active ? new Color(0xDFCC76) : STEEL_EDGE);
        } finally {
            g.dispose();
        }
    }

    static void scale(Graphics2D parent, int x, int y, double size, String reading, String label) {
        var g = part(parent, x, y, size);
        try {
            shadow(g, -9, 53, 261, 22);
            fill(g, 0, 3, 239, 63, 17, DARK_STEEL);
            fill(g, 5, 3, 229, 27, 14, metal(5, 229));
            fill(g, 13, 7, 211, 2, 2, new Color(0xEDF0E6));
            fill(g, 56, 30, 126, 29, 8, new Color(0x151F1A));
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));
            g.setColor(new Color(0xD3E4B9));
            g.drawString(reading, 66, 53);
            EspressoIllustrations.label(g, label, 13, 51, 11, CREAM);
            oval(g, 200, 38, 12, 12, STEEL_EDGE);
        } finally {
            g.dispose();
        }
    }

    static void portafilter(
            Graphics2D parent, int x, int y, double size, double angle, double dose) {
        var g = part(parent, x, y, size);
        try {
            g.rotate(angle);
            handle(g, 68, 12, 164);
            oval(g, -82, 0, 166, 44, STEEL_EDGE);
            oval(g, -87, -15, 175, 42, metal(-87, 175));
            oval(g, -75, -10, 151, 29, DARK_STEEL);
            var basket = new Ellipse2D.Double(-70, -7, 141, 23);
            g.setPaint(new GradientPaint(0, -8, new Color(0xC1C8BA), 0, 16, STEEL_EDGE));
            g.fill(basket);
            if (dose > .01) {
                var grounds = new Ellipse2D.Double(-70, -3 - dose * 12, 141, 18 + dose * 12);
                g.setPaint(new GradientPaint(0, -18, new Color(0xA87548), 0, 19, COFFEE));
                g.fill(grounds);
                grains(g, grounds, -70, -15, 141, 33, 128);
            } else {
                for (int i = -53; i < 54; i += 9)
                    oval(g, i, 4 + (int) (Math.abs(i) % 9), 2, 2, DARK_STEEL);
            }
        } finally {
            g.dispose();
        }
    }

    static void cup(Graphics2D parent, int x, int y, double size, double amount) {
        var g = part(parent, x, y, size);
        try {
            shadow(g, -16, 72, 188, 17);
            oval(g, 94, 12, 53, 43, new Color(0xCED3C4));
            oval(g, 103, 19, 33, 27, new Color(0xC8B6A0));
            var body = new Path2D.Double();
            body.moveTo(0, 0);
            body.lineTo(115, 0);
            body.curveTo(108, 58, 101, 79, 59, 80);
            body.curveTo(17, 80, 9, 56, 0, 0);
            body.closePath();
            g.setPaint(new GradientPaint(2, 15, new Color(0xC7D1BF), 107, 53, new Color(0xF9F5E9)));
            g.fill(body);
            oval(g, 0, -12, 115, 28, new Color(0xEDEEE0));
            oval(g, 7, -7, 101, 20, new Color(0xA5A68F));
            if (amount > .01) {
                int level = 61 - (int) (40 * amount);
                fill(g, 19, level, 77, 68 - level, 13, COFFEE);
                oval(g, 19, level - 4, 77, 10, new Color(0xC48952));
            }
        } finally {
            g.dispose();
        }
    }

    static void stream(Graphics2D g, int x, int y, int end, double pulse, boolean dripping) {
        if (dripping) {
            for (int index = 0; index < 4; index++) {
                double travel = (pulse * 3.75 + .25 * index) % 1;
                oval(g, x - 3 + Math.sin(index) * 2, y + (end - y) * travel, 6, 9, COFFEE);
            }
        } else {
            var curve =
                    new QuadCurve2D.Double(
                            x, y, x + 9 * Math.sin(pulse * 11), (y + end) / 2d, x + 3, end);
            g.setColor(COFFEE);
            g.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(curve);
            g.setColor(new Color(0xAD6D38));
            g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(
                    new QuadCurve2D.Double(
                            x - 1,
                            y + 2,
                            x + 9 * Math.sin(pulse * 11) - 1,
                            (y + end) / 2d,
                            x + 2,
                            end - 3));
        }
    }

    static void cloth(Graphics2D parent, int x, int y, double size, double angle) {
        var g = part(parent, x, y, size);
        try {
            g.rotate(angle);
            fill(
                    g,
                    -35,
                    -12,
                    118,
                    52,
                    14,
                    new GradientPaint(-35, 0, new Color(0x75988D), 82, 49, TEAL));
            g.setStroke(new BasicStroke(1.5f));
            g.setColor(new Color(0xACBDB0));
            for (int i = 0; i < 4; i++) g.drawLine(-31, i * 8, 76, i * 8 + 4);
            grip(g, 28, -11, .67, -.23);
        } finally {
            g.dispose();
        }
    }

    static void recordCard(
            Graphics2D g, int x, int y, String title, String[] rows, double progress) {
        shadow(g, x - 7, y + 237, 460, 25);
        fill(g, x, y, 447, 248, 15, CREAM);
        fill(g, x + 1, y + 1, 445, 48, 15, BRAND);
        label(g, title, x + 28, y + 32, 20, CREAM);
        for (int i = 0; i < rows.length; i++) {
            int row = y + 81 + i * 53;
            label(g, rows[i], x + 61, row + 5, 18, INK);
            g.setColor(new Color(0xCBBAA7));
            g.drawRect(x + 28, row - 11, 15, 15);
            g.drawLine(x + 26, row + 20, x + 410, row + 20);
            if (progress >= i * .31) {
                g.setColor(TEAL);
                g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(x + 27, row - 2, x + 34, row + 3);
                g.drawLine(x + 34, row + 3, x + 46, row - 13);
            }
        }
    }

    static Graphics2D part(Graphics2D parent, double x, double y, double size) {
        var g = (Graphics2D) parent.create();
        g.translate(x, y);
        g.scale(size, size);
        return g;
    }
}
