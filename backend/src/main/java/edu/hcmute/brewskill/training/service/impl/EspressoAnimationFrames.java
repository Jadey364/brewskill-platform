package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.dto.LearningResources.Technique;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import javax.imageio.ImageIO;

final class EspressoAnimationFrames {
    private EspressoAnimationFrames() {}

    static void write(
            Path target,
            Technique technique,
            int phase,
            int frames,
            int samplesPerFrame,
            AnimationTiming timing,
            EspressoRecipeIllustration recipe,
            Runnable heartbeat)
            throws IOException, InterruptedException {
        var image = new BufferedImage(1280, 720, BufferedImage.TYPE_INT_RGB);
        for (int frame = 0; frame < frames; frame++) {
            if (Thread.interrupted()) throw new InterruptedException("Animation interrupted.");
            if (frame % 25 == 0) heartbeat.run();
            var canvas = image.createGraphics();
            try {
                canvas.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                canvas.setRenderingHint(
                        RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                double progress = timing.progress((long) frame * samplesPerFrame);
                draw(canvas, technique, phase, progress, recipe);
            } finally {
                canvas.dispose();
            }
            if (!ImageIO.write(
                    image,
                    "jpg",
                    target.resolve(String.format(Locale.ROOT, "%05d.jpg", frame)).toFile()))
                throw new IOException("The animation frame could not be encoded.");
        }
    }

    static void draw(Graphics2D canvas, Technique technique, int phase, double progress) {
        draw(canvas, technique, phase, progress, EspressoRecipeIllustration.NONE);
    }

    private static void draw(
            Graphics2D canvas,
            Technique technique,
            int phase,
            double progress,
            EspressoRecipeIllustration recipe) {
        switch (technique) {
            case DISTRIBUTE_TAMP -> TampingAnimation.draw(canvas, phase, progress);
            case PREPARE, DOSE_GRIND, EXTRACT, TROUBLESHOOT, CLEAN_PRACTICE ->
                    EspressoTechniqueAnimation.draw(canvas, technique, phase, progress, recipe);
            default -> BaristaTechniqueAnimation.draw(canvas, technique, phase, progress);
        }
    }
}
