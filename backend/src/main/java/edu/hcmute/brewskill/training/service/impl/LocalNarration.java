package edu.hcmute.brewskill.training.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.BreakIterator;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class LocalNarration {
    private static final int MAX_CUE_LENGTH = 98;
    private final String engine;
    private final String speech;
    private final String voice;
    private final Path kokoroScript;

    LocalNarration(
            @Value("${brewskill.learning.tts-engine:kokoro}") String engine,
            @Value("${brewskill.learning.speech:espeak-ng}") String speech,
            @Value("${brewskill.learning.voice:en-us}") String voice,
            @Value("${brewskill.learning.kokoro-script:/opt/brewskill/tts/render-kokoro.py}")
                    Path kokoroScript) {
        if (!List.of("kokoro", "espeak").contains(engine))
            throw new IllegalArgumentException(
                    "Learning narration engine must be kokoro or espeak.");
        this.engine = engine;
        this.speech = speech;
        this.voice = voice;
        this.kokoroScript = kokoroScript.toAbsolutePath();
    }

    void synthesize(Path directory, List<String> cues, Runnable heartbeat)
            throws IOException, InterruptedException {
        synthesize(directory, cues, heartbeat, Duration.ofSeconds(150));
    }

    void synthesize(Path directory, List<String> cues, Runnable heartbeat, Duration batchTimeout)
            throws IOException, InterruptedException {
        for (int index = 0; index < cues.size(); index++)
            Files.writeString(directory.resolve(cue(index) + ".txt"), spoken(cues.get(index)));
        if (engine.equals("kokoro")) {
            MediaProcess.run(
                    directory,
                    heartbeat,
                    batchTimeout,
                    null,
                    "Kokoro narration",
                    "python3",
                    kokoroScript.toString(),
                    Integer.toString(cues.size()),
                    speech);
            return;
        }
        for (int index = 0; index < cues.size(); index++) {
            String base = cue(index);
            MediaProcess.run(
                    directory,
                    heartbeat,
                    Duration.ofSeconds(15),
                    null,
                    "eSpeak narration",
                    speech,
                    "-v",
                    voice,
                    "-s",
                    "150",
                    "-f",
                    base + ".txt",
                    "-w",
                    base + ".wav");
        }
    }

    static String cue(int index) {
        return "cue-" + index;
    }

    static List<String> cues(String text) {
        String normalized = text.strip().replaceAll("(?U)\\s+", " ");
        var sentences = BreakIterator.getSentenceInstance(Locale.US);
        sentences.setText(normalized);
        var cues = new ArrayList<String>();
        int start = sentences.first();
        for (int end = sentences.next(); end != BreakIterator.DONE; end = sentences.next()) {
            String sentence = normalized.substring(start, end).strip();
            while (sentence.length() > MAX_CUE_LENGTH) {
                // Prefer a clause boundary near the caption limit.
                int space = sentence.lastIndexOf(' ', MAX_CUE_LENGTH);
                if (space < 0) break;
                for (int index = space; index > MAX_CUE_LENGTH / 2; index--) {
                    if (sentence.charAt(index) == ' '
                            && ",;:".indexOf(sentence.charAt(index - 1)) >= 0
                            && !Character.isDigit(sentence.charAt(index + 1))) {
                        space = index;
                        break;
                    }
                }
                // Keep a numerical measurement together at a line or cue boundary.
                if (sentence.substring(0, space).matches(".*\\d$")
                        && sentence.substring(space + 1)
                                .matches("(?i)^(?:g|kg|m[lL]|mg|s|min|bar|°[CF])\\b.*")) {
                    int previous = sentence.lastIndexOf(' ', space - 1);
                    if (previous > 0) space = previous;
                }
                cues.add(sentence.substring(0, space));
                sentence = sentence.substring(space + 1);
            }
            if (!sentence.isEmpty()) cues.add(sentence);
            start = end;
        }
        return cues;
    }

    static String spoken(String cue) {
        return cue.replaceAll("(\\d)\\s*:\\s*(?=\\d)", "$1 to ")
                .replaceAll("(\\d)\\s*[-–—]\\s*(?=\\d)", "$1 to ")
                .replaceAll("(?i)(\\d)\\s*°\\s*C\\b", "$1 degrees Celsius")
                .replaceAll("(?i)(\\d)\\s*°\\s*F\\b", "$1 degrees Fahrenheit")
                .replaceAll("(?i)(?<![\\d.])1\\s*g\\b", "1 gram")
                .replaceAll("(?i)(\\d)\\s*g\\b", "$1 grams")
                .replaceAll("(?i)(?<![\\d.])1\\s*ml\\b", "1 milliliter")
                .replaceAll("(?i)(\\d)\\s*ml\\b", "$1 milliliters")
                .replaceAll("(?i)(?<![\\d.])1\\s*s\\b", "1 second")
                .replaceAll("(?i)(\\d)\\s*s\\b", "$1 seconds");
    }
}
