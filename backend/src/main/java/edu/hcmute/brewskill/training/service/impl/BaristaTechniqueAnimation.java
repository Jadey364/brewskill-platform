package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.service.impl.EspressoIllustrations.*;
import static edu.hcmute.brewskill.training.service.impl.EspressoWorkstation.*;

import edu.hcmute.brewskill.training.dto.LearningResources.Technique;
import java.awt.*;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.Path2D;

final class BaristaTechniqueAnimation {
    private static final Color MILK = new Color(0xFFF5DC);
    private static final Color MACHINE = new Color(0x445452);
    private static final Color COFFEE = new Color(0x89552F);

    private BaristaTechniqueAnimation() {}

    static void draw(Graphics2D g, Technique technique, int phase, double progress) {
        double p = ease(progress);
        switch (technique) {
            case STEAM_MILK -> steam(g, phase, p);
            case CHECK_MICROFOAM -> foam(g, phase, p);
            case ASSEMBLE_BEVERAGE -> beverage(g, phase, p);
            case CLEAN_STEAM_WAND -> wandCare(g, phase, p);
            case CLEAN_GRINDER -> grinderCare(g, phase, p);
            default -> throw new IllegalArgumentException("Unsupported barista technique.");
        }
    }

    private static void steam(Graphics2D g, int phase, double p) {
        stage(
                g,
                "Milk preparation",
                switch (phase) {
                    case 0 -> "Prepare the pitcher and position it at the steam wand";
                    case 1 -> "Introduce air near the surface";
                    default -> "Roll the milk and monitor the recipe's temperature guidance";
                },
                "STEAM WAND CLOSE-UP");
        wandStation(g, phase > 0);
        int x = phase == 0 ? 510 - (int) (p * 150) : 360;
        int y = phase == 0 ? 416 - (int) (p * 40) : 376 - (phase == 2 ? (int) (p * 20) : 0);
        pitcher(g, x, y, 0, .86);
        grip(g, x + 243, y + 21, .69, -.08);
        if (phase > 0) {
            int shift = (int) (p * 100);
            for (int i = 0; i < 5; i++) {
                int size = phase == 1 ? 9 + i * 2 : 4 + i;
                int spread = (shift + 26 * i) % 133;
                oval(g, x + 30 + spread, y + 6 + i % 2 * 8, size, size * .62, Color.WHITE);
            }
            g.setColor(TEAL);
            g.setStroke(new BasicStroke(2.6f));
            g.drawArc(x + 32, y + 3, 126, 30, (int) (30 - p * 240), 215);
        }
        if (phase == 2) {
            fill(g, x + 174, y - 73, 8, 89, 6, metal(x + 174, 8));
            fill(g, x + 158, y - 92, 41, 24, 5, MACHINE);
            label(g, "TEMP", x + 163, y - 76, 11, CREAM);
        }
        callout(
                g,
                phase == 2 ? "ROLL AND MONITOR" : "PITCHER AND TIP",
                phase == 2
                        ? "Follow the cited recipe or machine guidance"
                        : "Watch the position of the wand",
                797,
                382,
                TEAL);
    }

    private static void foam(Graphics2D g, int phase, double p) {
        stage(
                g,
                "Inspecting microfoam",
                switch (phase) {
                    case 0 -> "Compare visibly coarse bubbles with a more even surface";
                    case 1 -> "Swirl the pitcher gently and observe how the surface moves";
                    default -> "Check the finished surface for visible bubbles and gloss";
                },
                phase == 0 ? "MATCHED TOP VIEWS" : "PITCHER TOP VIEW");
        if (phase == 0) {
            milkSurface(g, 220, 314, p, true);
            milkSurface(g, 738, 314, p, false);
            label(g, "LARGE, VISIBLE BUBBLES", 226, 495, 21, RUST);
            label(g, "MORE EVEN SURFACE", 763, 495, 21, TEAL);
        } else {
            milkSurface(g, 320, 297, p, false);
            grip(g, 615, 429 + (int) (12 * Math.sin(p * Math.PI * 2)), .76, -.24);
            callout(g, "SURFACE CHECK", "Observe the bubbles and reflection", 830, 380, TEAL);
        }
    }

    private static void milkSurface(Graphics2D g, int x, int y, double p, boolean coarse) {
        shadow(g, x - 10, y + 105, 323, 48);
        oval(g, x, y, 310, 126, metal(x, 310));
        oval(g, x + 12, y + 9, 286, 104, MACHINE);
        oval(g, x + 19, y + 17, 272, 89, MILK);
        g.setColor(new Color(0xCCC2A9));
        g.setStroke(new BasicStroke(3));
        g.drawArc(x + 66, y + 35, 177, 50, (int) (60 + p * 265), 122);
        if (coarse) {
            for (int i = 0; i < 11; i++) {
                int size = 10 + i % 4 * 5;
                int bx = x + 48 + (i * 37 + (int) (p * 31)) % 210;
                int by = y + 37 + i * 13 % 41;
                oval(g, bx, by, size, size * .63, new Color(0xD4C39C));
                oval(g, bx + 2, by + 1, size * .52, size * .23, Color.WHITE);
            }
        } else {
            oval(g, x + 47 + p * 84, y + 41, 106, 11, new Color(255, 255, 255, 166));
        }
    }

    private static void beverage(Graphics2D g, int phase, double p) {
        stage(
                g,
                "Beverage assembly",
                switch (phase) {
                    case 0 -> "Measure ingredients for the cited recipe";
                    case 1 -> "Pour milk into the prepared espresso";
                    default -> "Inspect the finished drink against the recipe";
                },
                "CUP AND PITCHER CLOSE-UP");
        int cupX = 507, cupY = 407;
        scale(g, 487, 498, 1.14, "", "RECIPE");
        cup(g, cupX, cupY, 1.18, phase == 0 ? .3 : .4 + p * .48);
        if (phase < 2) {
            int x = phase == 0 ? 225 + (int) (p * 80) : 312 + (int) (p * 19);
            int y = phase == 0 ? 355 : 283;
            double angle = phase == 0 ? 0 : .15 + p * .48;
            pitcher(g, x, y, angle, .70 - (phase == 1 ? p * .4 : 0));
            grip(g, x + 200, y - 17, .58, angle - .26);
            if (phase == 1 && p > .14) {
                g.setColor(MILK);
                g.setStroke(new BasicStroke(9, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(
                        new CubicCurve2D.Double(
                                x + 186, y + 48, x + 229, y + 60, cupX + 67, cupY - 87, cupX + 58,
                                cupY + 6));
            }
        } else {
            oval(g, cupX + 28 + p * 15, cupY + 1, 69, 15, MILK);
        }
        callout(
                g,
                "RECIPE CHECK",
                "Compare with the source's ingredients and sequence",
                798,
                389,
                TEAL);
    }

    private static void wandCare(Graphics2D g, int phase, double p) {
        stage(
                g,
                "Steam wand hygiene",
                switch (phase) {
                    case 0 -> "Stop steam before moving the pitcher";
                    case 1 -> "Wipe the outside using the source and machine procedure";
                    default -> "Purge toward the drip tray as specified for the machine";
                },
                "WAND AND DRIP TRAY");
        wandStation(g, phase == 2);
        if (phase == 0) {
            int x = 362 - (int) (p * 80);
            pitcher(g, x, 386 + (int) (p * 33), 0, .64);
            grip(g, 587 + p * 32, 279, .63, -.16);
        } else if (phase == 1) {
            int y = 292 + (int) (p * 71);
            cloth(g, 394, y, 1.15, -.11);
            grip(g, 529, y + 9, .77, -.12);
        } else {
            for (int i = 0; i < 7; i++) {
                double distance = (p * 117 + 17 * i) % 110;
                oval(g, 449 - i * 4, 381 + distance, 5 + i * .7, 13, new Color(0x78A7A2));
            }
        }
        callout(
                g,
                "MACHINE PROCEDURE",
                "The exact purge and cleaning routine is model-specific",
                752,
                391,
                TEAL);
    }

    private static void grinderCare(Graphics2D g, int phase, double p) {
        stage(
                g,
                "Grinder hygiene",
                switch (phase) {
                    case 0 -> "Isolate power according to the equipment instructions";
                    case 1 -> "Brush the accessible grounds tray";
                    default -> "Inspect and refit the tray as specified";
                },
                "GRINDER TRAY CLOSE-UP");
        grinder(g, 294, 190, 1.1, false);
        int x = phase == 2 ? 410 - (int) (p * 55) : 393;
        fill(g, x, 503, 191, 24, 9, metal(x, 191));
        fill(g, x + 9, 501, 173, 10, 6, MACHINE);
        if (phase == 1) {
            int brush = x + (int) (p * 131);
            fill(g, brush, 472, 76, 13, 7, BRAND);
            fill(g, brush - 15, 481, 38, 20, 5, RUST);
            grip(g, brush + 69, 471, .65, -.12);
            grains(
                    g,
                    new Rectangle(x + 7, 501, 166, 12),
                    x + 7,
                    501,
                    166,
                    12,
                    (int) (28 * (1 - p)));
        } else {
            grip(g, phase == 0 ? 479 + p * 43 : x + 166, phase == 0 ? 325 : 505, .65, -.12);
        }
        callout(
                g,
                "ACCESSIBLE SURFACES",
                "Follow the manual for service and internal parts",
                776,
                396,
                TEAL);
    }

    private static void wandStation(Graphics2D g, boolean active) {
        fill(g, 190, 203, 450, 64, 12, metal(190, 450));
        oval(g, 560, 216, 45, 42, active ? TEAL : MACHINE);
        fill(g, 422, 248, 27, 53, 8, metal(422, 27));
        fill(g, 426, 283, 17, 102, 7, metal(426, 17));
        fill(g, 425, 370, 21, 17, 6, MACHINE);
        fill(g, 188, 498, 444, 34, 8, metal(188, 444));
        for (int x = 211; x < 602; x += 19) fill(g, x, 509, 12, 5, 3, MACHINE);
    }

    private static void pitcher(Graphics2D parent, int x, int y, double angle, double level) {
        var g = (Graphics2D) parent.create();
        try {
            g.translate(x, y);
            g.rotate(angle, 174, 4);
            g.setColor(MACHINE);
            g.setStroke(new BasicStroke(16));
            g.drawRoundRect(143, 24, 72, 68, 25, 25);
            g.setPaint(metal(0, 166));
            var body = new Path2D.Double();
            body.moveTo(0, 8);
            body.lineTo(170, 8);
            body.lineTo(155, 124);
            body.quadTo(83, 145, 17, 124);
            body.closePath();
            g.fill(body);
            oval(g, -5, -13, 185, 45, metal(0, 170));
            oval(g, 3, -8, 167, 35, MACHINE);
            oval(g, 11, 11 - level * 14, 151, 11 + level * 13, MILK);
            fill(g, 20, 41, 7, 68, 5, new Color(235, 241, 228, 150));
        } finally {
            g.dispose();
        }
    }
}
