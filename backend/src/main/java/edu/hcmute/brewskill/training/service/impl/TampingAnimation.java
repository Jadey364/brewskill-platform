package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.service.impl.EspressoIllustrations.*;

import java.awt.*;
import java.awt.geom.*;

final class TampingAnimation {
    private static final Color GROUND = new Color(0x70432D);
    private static final Color GROUND_LIGHT = new Color(0xB17B51);

    private TampingAnimation() {}

    static void draw(Graphics2D g, int phase, double progress) {
        double p = ease(progress);
        String direction =
                switch (phase) {
                    case 0 -> "Support the portafilter and spread the loose grounds evenly";
                    case 1 -> "Keep the tamper face level and press straight down";
                    default -> "Lift vertically. Compare both sides of the bed with the rim";
                };
        stage(
                g,
                "Distribution and tamping",
                direction,
                phase == 0 ? "OVERHEAD CLOSE-UP" : "SIDE CUTAWAY");
        if (phase == 0) {
            distribute(g, p);
            return;
        }
        g.setColor(new Color(0xBDAA95));
        g.drawLine(758, 190, 758, 539);
        callout(g, "LEVEL TAMP", "Tamper face parallel to rim", 64, 189, TEAL);
        callout(g, "TILTED TAMP", "Angled face can leave an uneven bed", 784, 209, RUST);
        profile(g, 352, 427, 1.12, false, phase, p);
        profile(g, 964, 434, .83, true, phase, p);
        label(g, phase == 2 ? "Even bed" : "Portafilter supported on the bench", 77, 542, 16, TEAL);
        label(g, phase == 2 ? "Uneven bed" : "One edge contacts first", 784, 542, 16, RUST);
    }

    private static void distribute(Graphics2D g, double p) {
        shadow(g, 268, 449, 675, 60);
        var handleView = (Graphics2D) g.create();
        try {
            handleView.translate(694, 379);
            handleView.rotate(.14);
            handle(handleView, 0, 0, 215);
            grip(handleView, 152, 14, .68, -.05);
        } finally {
            handleView.dispose();
        }
        oval(
                g,
                306,
                211,
                452,
                283,
                new GradientPaint(0, 245, new Color(0x35423E), 0, 490, new Color(0x7F8F87)));
        oval(g, 306, 199, 452, 277, metal(306, 452));
        oval(g, 321, 211, 419, 252, new Color(0x566960));
        oval(g, 332, 224, 397, 224, new Color(0xDBDED0));
        var ground = new Ellipse2D.Double(351, 239, 359, 191);
        g.setPaint(new GradientPaint(0, 239, GROUND_LIGHT, 0, 430, GROUND));
        g.fill(ground);
        var mound = new Ellipse2D.Double(382 + 47 * p, 259, 171 + 82 * p, 120 - 49 * p);
        g.setPaint(new Color(195, 133, 79, (int) (91 * (1 - p))));
        g.fill(mound);
        grains(g, ground, 354, 240, 350, 184, 365);
        g.setColor(CREAM);
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(410, 267, 242, 111, 210, 197, Arc2D.OPEN));
        double toolX = 413 + 217 * p;
        double toolY = 309 + 37 * Math.sin(p * Math.PI);
        var tool = (Graphics2D) g.create();
        try {
            tool.translate(toolX, toolY);
            tool.rotate(-.64);
            fill(
                    tool,
                    -8,
                    -11,
                    123,
                    22,
                    11,
                    new GradientPaint(0, -11, new Color(0xD19B67), 0, 11, BRAND));
            fill(tool, -39, -5, 46, 10, 5, metal(-39, 46));
            grip(tool, 55, -12, .74, -.31);
        } finally {
            tool.dispose();
        }
        callout(g, "EVEN DISTRIBUTION", "Spread grounds before pressing", 62, 213, TEAL);
        label(g, "Steady the handle", 858, 478, 17, BRAND);
    }

    private static void profile(
            Graphics2D parent, int x, int y, double scale, boolean tilted, int phase, double p) {
        Graphics2D g = (Graphics2D) parent.create();
        try {
            g.translate(x, y);
            g.scale(scale, scale);
            shadow(g, -178, 66, 423, 36);
            handle(g, 108, 23, 192);
            double contact = phase == 1 ? ease((p - .42) / .4) : 1;
            double center = 14 + contact * 24;
            double skew = tilted ? contact * 23 : 0;
            basket(g, center, skew);
            if (phase == 1) {
                double tip = -105 + 119 * ease(p / .45) + 24 * contact;
                tamper(g, tip, tilted, 1f);
                g.setColor(tilted ? RUST : TEAL);
                g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(-158, -128, -158, -39);
                g.drawLine(-158, -39, -169, -53);
                g.drawLine(-158, -39, -147, -53);
            } else {
                if (p < .66)
                    tamper(
                            g,
                            center - 148 * ease(p / .66),
                            tilted,
                            (float) (1 - .8 * ease((p - .36) / .30)));
                Color accent = tilted ? RUST : TEAL;
                g.setColor(accent);
                g.setStroke(
                        new BasicStroke(
                                2.2f,
                                BasicStroke.CAP_ROUND,
                                BasicStroke.JOIN_ROUND,
                                1,
                                new float[] {8, 6},
                                0));
                g.drawLine(-147, 19, 147, 19);
                g.setStroke(new BasicStroke(3));
                g.draw(new Line2D.Double(-109, center - skew, 109, center + skew));
            }
        } finally {
            g.dispose();
        }
    }

    private static void basket(Graphics2D g, double surface, double skew) {
        var shell = new Path2D.Double();
        shell.moveTo(-131, 0);
        shell.lineTo(131, 0);
        shell.curveTo(124, 23, 120, 63, 93, 77);
        shell.lineTo(-93, 77);
        shell.curveTo(-120, 63, -124, 23, -131, 0);
        shell.closePath();
        g.setPaint(metal(-131, 262));
        g.fill(shell);
        fill(g, -32, 73, 64, 18, 7, metal(-32, 64));
        fill(g, -141, -9, 282, 15, 7, metal(-141, 282));
        fill(g, -138, -8, 276, 3, 3, new Color(0xE6E9E2));

        var puck = new Path2D.Double();
        puck.moveTo(-109, surface - skew);
        puck.lineTo(109, surface + skew);
        puck.lineTo(94, 66);
        puck.lineTo(-94, 66);
        puck.closePath();
        g.setPaint(new GradientPaint(0, 9, GROUND_LIGHT, 0, 66, GROUND));
        g.fill(puck);
        grains(g, puck, -110, 8, 219, 58, 180);
        g.setColor(new Color(0x4B4940));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new Line2D.Double(-94, 69, 94, 69));
        for (int i = -82; i <= 82; i += 13) oval(g, i, 70, 4, 2.5, INK);
    }

    private static void tamper(Graphics2D parent, double tip, boolean tilted, float alpha) {
        var g = (Graphics2D) parent.create();
        try {
            g.translate(0, tip);
            g.rotate(tilted ? .2 : 0);
            g.setComposite(AlphaComposite.SrcOver.derive(alpha));
            var gripShape = new Path2D.Double();
            gripShape.moveTo(-19, -45);
            gripShape.curveTo(-16, -57, -30, -63, -41, -80);
            gripShape.curveTo(-62, -113, -32, -139, 0, -140);
            gripShape.curveTo(39, -141, 61, -111, 40, -79);
            gripShape.curveTo(29, -64, 16, -57, 19, -45);
            gripShape.closePath();
            g.setPaint(
                    new GradientPaint(
                            -42, -122, new Color(0x482D23), 35, -72, new Color(0xB47D54)));
            g.fill(gripShape);
            g.setStroke(new BasicStroke(1.6f));
            g.setColor(BRAND);
            g.draw(gripShape);
            fill(g, -27, -46, 54, 29, 12, metal(-27, 54));
            fill(g, -112, -22, 224, 22, 11, metal(-112, 224));
            fill(g, -103, -10, 206, 2, 2, new Color(0xE2E8E1));
            grip(g, 4, -101, .72, -.12);
        } finally {
            g.dispose();
        }
    }

    static double ease(double progress) {
        return EspressoIllustrations.ease(progress);
    }
}
