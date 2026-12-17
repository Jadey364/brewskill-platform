package edu.hcmute.brewskill.training.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NarrationTest {
    @TempDir Path work;

    @Test
    void derivesReadableCuesAndChangesOnlyTheSpokenMeasurements() {
        String text = "Use 18 g for a 1:2 ratio and aim for 25–30 s. Set the water to 93 °C.";
        var cues = LocalNarration.cues(text);
        assertThat(cues)
                .containsExactly(
                        "Use 18 g for a 1:2 ratio and aim for 25–30 s.", "Set the water to 93 °C.");
        assertThat(cues.stream().map(LocalNarration::spoken))
                .containsExactly(
                        "Use 18 grams for a 1 to 2 ratio and aim for 25 to 30 seconds.",
                        "Set the water to 93 degrees Celsius.");
        assertThat(LocalNarration.spoken("Add 1 ml, wait 1 s, and use 1 g."))
                .isEqualTo("Add 1 milliliter, wait 1 second, and use 1 gram.");
    }

    @Test
    void longCuePreservesTextAndPrefersClauseBoundaries() {
        String clause =
                "Before pulling a shot, make sure the portafilter is clean and completely dry;";
        String following =
                " then weigh and distribute the ground espresso evenly across the basket.";
        assertThat(LocalNarration.cues(clause + following))
                .containsExactly(clause, following.strip());
    }

    @Test
    void slideFramesCoverTheWholeSpeechAndReadingPauseForBothEngines() {
        for (int sampleRate : new int[] {22050, 24000}) {
            assertThat(NarratedSlides.slideFrames(sampleRate, sampleRate)).isEqualTo(100);
            long samples = sampleRate * 4L + 1;
            long expected = samples + sampleRate * 300L / 1000;
            long samplesPerFrame = sampleRate / 25L;
            assertThat(NarratedSlides.slideFrames(samples, sampleRate) * samplesPerFrame)
                    .isBetween(expected, expected + samplesPerFrame - 1);
        }
    }

    @Test
    void closesTimedOutProcess() throws Exception {
        Path source = childSource();
        assertThatThrownBy(
                        () ->
                                MediaProcess.run(
                                        work,
                                        () -> {},
                                        Duration.ofMillis(150),
                                        null,
                                        "Test narration",
                                        java(),
                                        source.toString()))
                .isInstanceOf(java.io.IOException.class)
                .hasMessage("Test narration timed out.");
    }

    @Test
    void lossOfLeaseStopsRunningNarration() throws Exception {
        Path source = childSource();
        var heartbeats = new AtomicInteger();
        var leaseLost = new IllegalStateException("The generation claim has expired.");
        assertThatThrownBy(
                        () ->
                                MediaProcess.run(
                                        work,
                                        () -> {
                                            if (heartbeats.incrementAndGet() == 2) throw leaseLost;
                                        },
                                        Duration.ofSeconds(20),
                                        null,
                                        "Test narration",
                                        java(),
                                        source.toString()))
                .isSameAs(leaseLost);
        long pid = Long.parseLong(Files.readString(work.resolve("process-id")));
        assertThat(ProcessHandle.of(pid).filter(ProcessHandle::isAlive)).isEmpty();
    }

    private Path childSource() throws Exception {
        return Files.writeString(
                work.resolve("WaitingNarration.java"),
                """
                import java.nio.file.*;
                class WaitingNarration {
                    public static void main(String[] args) throws Exception {
                        Files.writeString(Path.of("process-id"), Long.toString(ProcessHandle.current().pid()));
                        Thread.sleep(30_000);
                    }
                }
                """);
    }

    private static String java() {
        return ProcessHandle.current().info().command().orElseThrow();
    }
}
