package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.dto.LearningResources.*;
import static org.assertj.core.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.hcmute.brewskill.training.domain.EspressoAnimationPlan;
import edu.hcmute.brewskill.training.service.TrainingFailure;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EspressoAnimationTest {
    @TempDir Path work;

    @Test
    void allowsSupportedScenesWithoutFootageAndReadsLegacyStoryboard() throws Exception {
        var scene =
                scene(press(), "Distribute the grounds evenly across the basket before tamping.");
        var json = new ObjectMapper();
        var copy = json.readValue(json.writeValueAsString(scene), Scene.class);
        EspressoAnimationPlan.validate(copy);
        assertThat(
                        PracticalStoryboards.complete(
                                List.of(
                                        new PracticalStoryboards.SceneMedia(
                                                copy, null, null, null))))
                .isTrue();
        var tree = (com.fasterxml.jackson.databind.node.ObjectNode) json.valueToTree(scene);
        tree.remove("animation");
        var legacy = json.treeToValue(tree, Scene.class);
        assertThat(legacy.animation()).isNull();
        assertThat(
                        PracticalStoryboards.complete(
                                List.of(
                                        new PracticalStoryboards.SceneMedia(
                                                legacy, null, null, null))))
                .isFalse();
    }

    @Test
    void rejectsPracticalGenerationWithoutAStoryboard() {
        assertThatThrownBy(() -> PracticalStoryboards.requireOffered(null, List.of()))
                .isInstanceOf(TrainingFailure.class)
                .hasMessage("Practical generation did not return a tutorial storyboard.");
    }

    @Test
    void rejectsWrongActionOrderDurationsAndUnrelatedEvidence() {
        String quote = "Distribute the grounds evenly across the basket before tamping.";
        assertThatThrownBy(
                        () ->
                                EspressoAnimationPlan.validate(
                                        scene(press(), "Heat the milk in a jug.")))
                .isInstanceOf(TrainingFailure.class)
                .hasMessageContaining("source passages");
        var reordered =
                new Animation(
                        Technique.DISTRIBUTE_TAMP,
                        List.of(
                                new Beat(Motion.PRESS, 4, "Press level."),
                                press().beats().get(0),
                                press().beats().get(2)));
        var overlong =
                new Animation(
                        Technique.DISTRIBUTE_TAMP,
                        List.of(
                                press().beats().get(0),
                                new Beat(Motion.PRESS, 13, "Press level."),
                                press().beats().get(2)));
        for (var invalid : List.of(reordered, overlong))
            assertThatThrownBy(() -> EspressoAnimationPlan.validate(scene(invalid, quote)))
                    .isInstanceOf(TrainingFailure.class)
                    .hasMessageContaining("motion order");
    }

    @Test
    void everyTechniqueChangesPixelsDuringItsMiddleMotion() {
        for (Technique technique : Technique.values()) {
            assertThat(pixels(technique, .1)).isNotEqualTo(pixels(technique, .85));
        }
    }

    @Test
    void stopsBeforeWritingWhenLeaseIsLost() throws Exception {
        var leaseLost = new IllegalStateException("Expired lease");
        assertThatThrownBy(
                        () ->
                                EspressoAnimationFrames.write(
                                        work,
                                        Technique.DISTRIBUTE_TAMP,
                                        1,
                                        25,
                                        960,
                                        new AnimationTiming(0, 24000),
                                        EspressoRecipeIllustration.NONE,
                                        () -> {
                                            throw leaseLost;
                                        }))
                .isSameAs(leaseLost);
        try (var files = Files.list(work)) {
            assertThat(files.count()).isZero();
        }
    }

    @Test
    void actionUsesItsOwnSpokenCueAndHoldsAfterSpeech() {
        var timing =
                AnimationTiming.forNarration(
                        Motion.WIPE,
                        List.of(
                                new AnimationTiming.Cue("Remove any used grounds.", 0, 24000),
                                new AnimationTiming.Cue("Wipe the basket dry.", 27400, 75400)));
        assertThat(timing.progress(26000)).isZero();
        assertThat(timing.progress(51400)).isEqualTo(.5);
        assertThat(timing.progress(84000)).isEqualTo(1);
    }

    @Test
    void physicalReadingsRequireCitedRecipeAndTime() {
        var blank =
                new Tutorial(
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(scene(press(), "Observe the result.")));
        assertThat(EspressoRecipeIllustration.cited(blank))
                .isEqualTo(EspressoRecipeIllustration.NONE);
        var examples =
                new Tutorial(
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(
                                scene(
                                        press(),
                                        "For a sample double espresso, use 18 g of dry coffee and aim for 36 g of beverage."),
                                scene(
                                        press(),
                                        "A training target of 25 to 30 seconds may be used as a starting point.")));
        assertThat(EspressoRecipeIllustration.cited(examples))
                .isEqualTo(new EspressoRecipeIllustration(18, 36, 25, 1, 1));
    }

    private int pixels(Technique technique, double progress) {
        var image = new BufferedImage(1280, 720, BufferedImage.TYPE_INT_RGB);
        var canvas = image.createGraphics();
        try {
            EspressoAnimationFrames.draw(canvas, technique, 1, progress);
            // Only compare the equipment viewport, excluding title and motion annotations.
            return Arrays.hashCode(image.getRGB(225, 220, 620, 290, null, 0, 620));
        } finally {
            canvas.dispose();
        }
    }

    private static Animation press() {
        return new Animation(
                Technique.DISTRIBUTE_TAMP,
                List.of(
                        new Beat(Motion.DISTRIBUTE, 4, "Distribute evenly."),
                        new Beat(Motion.PRESS, 5, "Press level."),
                        new Beat(Motion.CHECK_LEVEL, 4, "Inspect the surface.")));
    }

    private static Scene scene(Animation animation, String quote) {
        return new Scene(
                "Tamp level",
                "Press straight down",
                "Press on a level surface.",
                "Inspect the surface.",
                "",
                "",
                "",
                "Side view",
                null,
                null,
                null,
                List.of(new Citation(1, quote)),
                animation);
    }
}
