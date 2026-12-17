package edu.hcmute.brewskill.training.service.impl;

import java.awt.*;
import java.awt.geom.*;

final class EspressoIllustrations {
    static final Color INK = new Color(0x271E19);
    static final Color BRAND = new Color(0x49352B);
    static final Color CREAM = new Color(0xF6EFE3);
    static final Color MUTED = new Color(0x675B51);
    static final Color TEAL = new Color(0x215D54);
    static final Color RUST = new Color(0x9B4732);
    private static final Color STEEL = new Color(0x77817E);
    private static final Color SKIN = new Color(0xBD8164);
    private static final Color SKIN_LIGHT = new Color(0xE7B091);
    private static final Color SKIN_SHADOW = new Color(0x865040);
    private static final Font LABEL = new Font(Font.SANS_SERIF, Font.BOLD, 16);
    private static final Font TITLE = new Font(Font.SERIF, Font.BOLD, 44);

    private EspressoIllustrations() {}

    static void stage(Graphics2D g, String title, String direction, String camera) {
        g.setPaint(new GradientPaint(0, 0, new Color(0xF4EBDF), 0, 720, new Color(0xC9B69F)));
        g.fillRect(0, 0, 1280, 720);
        g.setPaint(new GradientPaint(0, 137, new Color(0xDFD3C3), 0, 563, new Color(0xF2E9DC)));
        g.fillRoundRect(38, 125, 1204, 439, 19, 19);
        g.setColor(new Color(0xB4A38D));
        g.drawRoundRect(38, 125, 1204, 439, 19, 19);
        fill(g, 0, 0, 1280, 6, 0, BRAND);
        g.setFont(LABEL);
        g.setColor(BRAND);
        g.drawString("BREWSKILL", 44, 43);
        label(g, "PROCEDURAL SIMULATION", 171, 43, 13, MUTED);
        g.setFont(TITLE);
        g.setColor(INK);
        g.drawString(title, 43, 98);
        int cameraWidth = camera.length() * 10 + 34;
        fill(g, 1224 - cameraWidth, 146, cameraWidth, 32, 13, CREAM);
        label(g, camera, 1238 - cameraWidth, 167, 13, MUTED);
        fill(g, 43, 590, 4, 33, 4, TEAL);
        label(g, direction, 59, 615, 23, INK);
    }

    static void callout(Graphics2D g, String heading, String note, int x, int y, Color accent) {
        fill(g, x, y - 21, 5, 39, 4, accent);
        label(g, heading, x + 16, y, 21, accent);
        label(g, note, x + 16, y + 21, 15, MUTED);
    }

    static void label(Graphics2D g, String value, int x, int y, int size, Color color) {
        g.setColor(color);
        g.setFont(LABEL.deriveFont((float) size));
        g.drawString(value, x, y);
    }

    static void fill(Graphics2D g, int x, int y, int w, int h, int radius, Paint paint) {
        g.setPaint(paint);
        g.fillRoundRect(x, y, w, h, radius, radius);
    }

    static void oval(Graphics2D g, double x, double y, double w, double h, Paint paint) {
        g.setPaint(paint);
        g.fill(new Ellipse2D.Double(x, y, w, h));
    }

    static void shadow(Graphics2D g, int x, int y, int w, int h) {
        oval(g, x, y, w, h, new Color(67, 45, 34, 34));
        oval(g, x + w / 12, y + h / 5, w * .83, h * .58, new Color(67, 45, 34, 35));
    }

    static Paint metal(int x, int width) {
        return new LinearGradientPaint(
                x,
                0,
                x + width,
                0,
                new float[] {0, .24f, .55f, .78f, 1},
                new Color[] {
                    new Color(0x465451),
                    new Color(0x899591),
                    new Color(0xE2E6E0),
                    new Color(0xAAB7B2),
                    STEEL
                });
    }

    static void grip(Graphics2D parent, double x, double y, double scale, double angle) {
        var g = (Graphics2D) parent.create();
        try {
            g.translate(x, y);
            g.rotate(angle);
            g.scale(scale, scale);
            var hand = new Path2D.Double();
            hand.moveTo(162, -42);
            hand.curveTo(129, -40, 108, -50, 79, -55);
            hand.curveTo(54, -61, 34, -53, 17, -38);
            hand.curveTo(1, -28, -21, -31, -28, -21);
            hand.curveTo(-33, -9, -23, -4, -11, -4);
            hand.lineTo(20, -8);
            hand.curveTo(6, 0, 3, 12, 16, 18);
            hand.curveTo(12, 27, 18, 36, 31, 36);
            hand.curveTo(31, 47, 43, 48, 58, 43);
            hand.curveTo(91, 34, 115, 25, 163, 29);
            hand.closePath();
            g.setPaint(new GradientPaint(0, -49, SKIN_LIGHT, 0, 42, SKIN));
            g.fill(hand);
            g.setColor(SKIN_SHADOW);
            g.setStroke(new BasicStroke(1.6f));
            g.draw(hand);
            g.draw(new QuadCurve2D.Double(18, 16, 38, 11, 56, 4));
            g.draw(new QuadCurve2D.Double(26, 31, 42, 25, 62, 16));
            g.draw(new QuadCurve2D.Double(42, 41, 58, 36, 71, 26));
            g.draw(new QuadCurve2D.Double(36, -31, 55, -31, 71, -19));
            fill(
                    g,
                    131,
                    -48,
                    112,
                    84,
                    14,
                    new GradientPaint(130, -48, new Color(0x4B625E), 170, 35, new Color(0x253B39)));
            fill(g, 131, -46, 8, 78, 4, new Color(0x627670));
            g.setColor(new Color(0x7B8D85));
            g.drawLine(145, -37, 236, -37);
        } finally {
            g.dispose();
        }
    }

    static void handle(Graphics2D g, int x, int y, int width) {
        fill(g, x - 12, y, 46, 28, 8, metal(x - 12, 46));
        fill(
                g,
                x + 16,
                y - 3,
                width,
                34,
                14,
                new GradientPaint(0, y - 3, new Color(0x775345), 0, y + 31, INK));
        fill(g, x + 31, y + 1, width - 27, 3, 3, new Color(0x946955));
        fill(g, x + width + 7, y + 2, 7, 24, 5, new Color(0x9A7563));
    }

    static void grains(Graphics2D g, Shape shape, int x, int y, int width, int height, int count) {
        Shape clip = g.getClip();
        g.clip(shape);
        Color[] colors = {new Color(0xC88B58), new Color(0x9A613E), new Color(0x513123)};
        for (int index = 0; index < count; index++) {
            int px = x + (index * 67 + index * index * 13) % width;
            int py = y + (index * 39 + index * index * 7) % height;
            oval(g, px, py, 1.5 + index % 4, 1.5 + index % 3, colors[index % colors.length]);
        }
        g.setClip(clip);
    }

    static double ease(double value) {
        double v = Math.max(0, Math.min(1, value));
        return v * v * (3 - 2 * v);
    }
}
