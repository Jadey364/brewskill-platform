package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.dto.LearningResources.Technique;
import static edu.hcmute.brewskill.training.service.impl.EspressoIllustrations.*;
import static edu.hcmute.brewskill.training.service.impl.EspressoWorkstation.*;

import java.awt.*;
import java.util.Locale;

final class EspressoTechniqueAnimation {
    private static final Color STEEL_BLUE = new Color(0x748780);
    private static final Color WATER = new Color(0x428797);
    private static final Color COFFEE = new Color(0x7B472C);
    private static final Color CHARCOAL = new Color(0x353E38);

    private EspressoTechniqueAnimation() {}

    static void draw(
            Graphics2D g,
            Technique technique,
            int phase,
            double progress,
            EspressoRecipeIllustration recipe) {
        double eased = ease(progress);
        switch (technique) {
            case PREPARE -> prepare(g, phase, eased);
            case DOSE_GRIND -> dose(g, phase, progress, eased, recipe);
            case EXTRACT -> extraction(g, phase, progress, eased, recipe);
            case TROUBLESHOOT -> troubleshoot(g, phase, progress, eased);
            case CLEAN_PRACTICE -> clean(g, phase, progress, eased);
            default -> throw new IllegalArgumentException("Unsupported technique.");
        }
    }

    private static void prepare(Graphics2D g, int phase, double p) {
        String direction =
                switch (phase) {
                    case 0 -> "Check the machine, grinder and scale before inspecting the basket";
                    case 1 -> "Remove used grounds and wipe the basket dry";
                    default -> "Check for moisture before adding dry coffee";
                };
        stage(
                g,
                "Station preparation",
                direction,
                phase == 0 ? "WORKSTATION OVERVIEW" : "BASKET CLOSE-UP");
        if (phase == 0) {
            machine(g, 86, 192, 1, false);
            grinder(g, 620, 192, .89, false);
            scale(g, 877, 449, 1.12, "READY", "");
            portafilter(g, 953, 414, .85, .18, 0);
            int[] x = {146, 654, 914, 938};
            int[] y = {535, 535, 535, 380};
            String[] names = {"Machine ready", "Grinder clean", "Scale responds", "Inspect basket"};
            int active = Math.min(3, (int) (p * 4));
            for (int index = 0; index <= active; index++)
                label(g, names[index], x[index], y[index], 17, TEAL);
            if (active == 3) grip(g, 988, 395, .62, -.22);
            return;
        }
        basketCloseup(g, phase == 1, p);
        callout(
                g,
                phase == 1 ? "DRY THE BASKET" : "INSPECT BEFORE DOSING",
                phase == 1 ? "Wipe along the inside and rim" : "The inside should be empty and dry",
                864,
                371,
                TEAL);
    }

    private static void basketCloseup(Graphics2D g, boolean wiping, double p) {
        shadow(g, 215, 455, 560, 49);
        portafilter(g, 425, 380, 2.25, .15, 0);
        grip(g, 690, 448, .76, .08);
        if (wiping) {
            for (int index = 0; index < 14; index++) {
                int x = 291 + index * 23;
                if (x > 260 + p * 344) oval(g, x, 363 + (index * 11 % 29), 7 + index % 3, 5, WATER);
            }
            cloth(g, 244 + (int) (p * 357), 354, 1.4, -.19);
        } else {
            g.setColor(TEAL);
            g.setStroke(new BasicStroke(2.6f));
            g.drawOval(257 + (int) (p * 163), 350, 154, 50);
        }
    }

    private static void dose(
            Graphics2D g, int phase, double t, double p, EspressoRecipeIllustration recipe) {
        stage(
                g,
                "Dosing and grinding",
                switch (phase) {
                    case 0 -> "Set the portafilter on the scale and check the selected dose";
                    case 1 -> "Run the grinder and collect the grounds";
                    default -> "Confirm the dose before comparing grind settings";
                },
                phase == 1 ? "GRINDER OUTLET CLOSE-UP" : "WEIGHING CLOSE-UP");
        grinder(g, 208, 159, 1.1, phase == 1);
        int offset = phase == 0 ? (int) (157 * (1 - p)) : 0;
        double fill = phase == 0 ? 0 : phase == 1 ? Math.min(1, p * 1.13) : 1;
        scale(g, 245, 466, 1.18, grams(recipe.dose(), recipe.recipePage(), fill), "DOSE");
        portafilter(g, 358 + offset, 442, .98, .06, fill);
        if (phase == 0) grip(g, 529 + offset, 452, .72, -.12);
        if (phase == 1 && p < .9) {
            for (int index = 0; index < 25; index++) {
                double fall = (t * 6 + index * .039) % 1;
                oval(
                        g,
                        358 + index * 23 % 40 - 20 + (int) (14 * fall),
                        381 + (int) (fall * 65),
                        3 + index % 4,
                        4,
                        index % 3 == 0 ? new Color(0xBB8154) : COFFEE);
            }
        }
        fill(g, 695, 259, 398, 172, 19, CREAM);
        label(
                g,
                recipe.recipePage() > 0
                        ? "SOURCE EXAMPLE  ·  PDF p. " + recipe.recipePage()
                        : "APPROVED RECIPE",
                724,
                296,
                16,
                TEAL);
        label(g, grams(recipe.dose(), recipe.recipePage(), fill), 724, 367, 49, INK);
        label(
                g,
                phase == 0 ? "Scale before grinding" : "Verify the dry coffee mass",
                724,
                400,
                17,
                MUTED);
    }

    private static void extraction(
            Graphics2D g, int phase, double t, double p, EspressoRecipeIllustration recipe) {
        stage(
                g,
                "Extraction",
                switch (phase) {
                    case 0 -> "Lock the portafilter and place the cup on the scale";
                    case 1 -> "Watch the stream, the elapsed time and the yield";
                    default -> "Record the dose, beverage yield and actual time";
                },
                "GROUP HEAD AND CUP");
        int center = 388;
        machine(g, 187, 172, 1.2, phase == 1);
        double locking = phase == 0 ? ease(p / .52) : 1;
        double positioning = phase == 0 ? ease((p - .36) / .53) : 1;
        int lockShift = (int) (114 * (1 - locking));
        int cupShift = (int) (177 * (1 - positioning));
        portafilter(
                g,
                center - lockShift,
                326 + (int) (40 * (1 - locking)),
                .87,
                .39 * (1 - locking),
                1);
        if (phase == 0 && p < .6)
            grip(g, 528 - lockShift, 335 + (int) (40 * (1 - locking)), .67, .04);
        scale(g, center - 110, 489, .96, "", "");
        double yield = phase == 0 ? 0 : phase == 1 ? p : 1;
        cup(g, center - 54 + cupShift, 407, 1, yield);
        if (phase == 0 && p >= .35 && p < .91) grip(g, center + 58 + cupShift, 449, .62, .1);
        if (phase == 1) stream(g, center, 353, 422, t, p < .12 || p > .92);
        fill(g, 753, 240, 393, 236, 19, CREAM);
        label(g, "BEVERAGE YIELD", 782, 281, 16, TEAL);
        label(g, grams(recipe.yield(), recipe.recipePage(), yield), 782, 328, 38, INK);
        label(g, "ELAPSED TIME", 782, 372, 16, TEAL);
        String timer =
                recipe.timePage() == 0
                        ? "—"
                        : String.format(
                                Locale.ROOT, "00:%02d", Math.round(recipe.seconds() * yield));
        label(g, timer, 782, 414, 31, INK);
        String explanation =
                recipe.timePage() > 0
                        ? "Source example  ·  time compressed  ·  PDF p. " + recipe.timePage()
                        : recipe.recipePage() > 0
                                ? "Source example  ·  PDF p. " + recipe.recipePage()
                                : "Follow the approved recipe";
        label(g, explanation, 782, 452, 15, MUTED);
    }

    private static void troubleshoot(Graphics2D g, int phase, double t, double p) {
        stage(
                g,
                "Troubleshooting the shot",
                switch (phase) {
                    case 0 -> "Compare a faster stream with a slower stream";
                    case 1 -> "Check dose and distribution. Adjust one variable";
                    default -> "Record the change and compare the next shot";
                },
                phase == 0
                        ? "MATCHED STREAM CLOSE-UPS"
                        : phase == 1 ? "GRIND ADJUSTMENT" : "SHOT RECORD");
        if (phase == 0) {
            g.setColor(new Color(0xBBA790));
            g.drawLine(640, 193, 640, 535);
            for (int index = 0; index < 2; index++) {
                int center = 330 + index * 606;
                boolean slow = index == 1;
                portafilter(g, center, 303, .9, .07, 1);
                scale(g, center - 119, 468, 1, "", "");
                cup(g, center - 66, 370, 1.15, Math.min(1, p * (slow ? .55 : 1.6)));
                stream(g, center, 327, 383, t, slow);
                callout(
                        g,
                        slow ? "SLOWER FLOW" : "FASTER FLOW",
                        slow
                                ? "Check grind and an overdosed basket"
                                : "Check dose, grind and distribution",
                        center - 204,
                        224,
                        slow ? BRAND : TEAL);
            }
        } else if (phase == 1) {
            grinder(g, 319, 182, 1.04, false);
            oval(g, 499, 322, 126, 126, metal(500, 126));
            oval(g, 513, 336, 98, 98, BRAND);
            g.setColor(CREAM);
            g.setStroke(new BasicStroke(4));
            double angle = -Math.PI / 2 + .59 * p;
            g.drawLine(
                    562,
                    385,
                    562 + (int) (41 * Math.cos(angle)),
                    385 + (int) (41 * Math.sin(angle)));
            grip(g, 546 + 19 * p, 371, .89, .11 + .43 * p);
            callout(g, "CHANGE ONE VARIABLE", "Keep the other settings consistent", 779, 348, TEAL);
        } else {
            portafilter(g, 357, 381, 1.08, .16, 1);
            cup(g, 269, 434, .85, 1);
            recordCard(
                    g,
                    701,
                    222,
                    "Compare with the approved recipe",
                    new String[] {"Dose", "Yield and time", "Taste and compare"},
                    p);
        }
    }

    private static void clean(Graphics2D g, int phase, double t, double p) {
        stage(
                g,
                "Quality control and practice",
                switch (phase) {
                    case 0 -> "Discard the spent puck";
                    case 1 -> "Clean the basket and rinse according to the machine procedure";
                    default -> "Compare two shots and ask a Trainer to verify the results";
                },
                phase == 0
                        ? "KNOCK BOX CLOSE-UP"
                        : phase == 1 ? "CLEANING STATION" : "PRACTICE RECORD");
        if (phase == 0) {
            shadow(g, 283, 492, 594, 36);
            fill(g, 319, 374, 468, 137, 28, metal(319, 468));
            fill(g, 310, 362, 485, 37, 18, CHARCOAL);
            fill(g, 398, 365, 27, 39, 7, STEEL_BLUE);
            fill(g, 694, 365, 27, 39, 7, STEEL_BLUE);
            fill(g, 409, 374, 305, 14, 8, BRAND);
            var tool = part(g, 516, 327, 1.06);
            try {
                tool.rotate(.97 * p);
                portafilter(tool, 0, 0, 1, 0, p < .47 ? 1 : 0);
                grip(tool, 139, 27, .82, -.18);
            } finally {
                tool.dispose();
            }
            if (p >= .47) {
                double fall = ease((p - .47) / .44);
                oval(g, 486 + 13 * fall, 327 + 87 * fall, 101, 20, COFFEE);
            }
            callout(g, "SPENT PUCK", "Use the knock box for used grounds", 857, 292, TEAL);
        } else if (phase == 1) {
            machine(g, 112, 199, .95, p > .48);
            portafilter(g, 688, 409, 1.4, .19, 0);
            if (p < .73) cloth(g, 623 + (int) (p * 267), 389, 1.1, -.17);
            if (p > .48) {
                stream(g, 272, 326, 448, t, true);
                label(g, "Rinse per the machine procedure", 128, 527, 16, TEAL);
            }
            label(g, "Wipe the basket", 674, 483, 17, TEAL);
        } else {
            scale(g, 266, 437, 1, "", "");
            cup(g, 271, 356, .95, .85);
            cup(g, 414, 355, .95, .85);
            recordCard(
                    g,
                    691,
                    221,
                    "Two-shot practice",
                    new String[] {
                        "Use the same recipe",
                        "Compare dose, yield and time",
                        "Ask your Trainer to verify"
                    },
                    p);
        }
    }

    private static String grams(int maximum, int sourcePage, double fraction) {
        return sourcePage == 0 ? "— g" : String.format(Locale.ROOT, "%.1f g", maximum * fraction);
    }
}
