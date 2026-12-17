package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.dto.LearningResources.Slide;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import javax.sound.sampled.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class NarratedSlides {
    private final String ffmpeg;
    private final String speech;
    private final String voice;

    NarratedSlides(
            @Value("${brewskill.learning.ffmpeg:ffmpeg}") String ffmpeg,
            @Value("${brewskill.learning.speech:espeak-ng}") String speech,
            @Value("${brewskill.learning.voice:en-us}") String voice) {
        this.ffmpeg = ffmpeg;
        this.speech = speech;
        this.voice = voice;
    }

    void render(Path directory, List<Slide> slides, Runnable heartbeat)
            throws IOException, InterruptedException {
        var playlist = new StringBuilder();
        var captions = new StringBuilder("WEBVTT\n\n");
        long position = 0;
        for (int index = 0; index < slides.size(); index++) {
            heartbeat.run();
            String base = "slide-" + index;
            Slide slide = slides.get(index);
            ImageIO.write(image(slide), "png", directory.resolve(base + ".png").toFile());
            Files.writeString(directory.resolve(base + ".txt"), slide.narration());
            run(
                    directory,
                    speech,
                    "-v",
                    voice,
                    "-s",
                    "150",
                    "-f",
                    base + ".txt",
                    "-w",
                    base + ".wav");
            long duration = duration(directory.resolve(base + ".wav"));
            run(
                    directory,
                    ffmpeg,
                    "-nostdin",
                    "-v",
                    "error",
                    "-loop",
                    "1",
                    "-framerate",
                    "25",
                    "-i",
                    base + ".png",
                    "-i",
                    base + ".wav",
                    "-c:v",
                    "libx264",
                    "-threads",
                    "2",
                    "-preset",
                    "veryfast",
                    "-tune",
                    "stillimage",
                    "-pix_fmt",
                    "yuv420p",
                    "-c:a",
                    "aac",
                    "-ar",
                    "48000",
                    "-ac",
                    "1",
                    "-shortest",
                    base + ".mp4");
            playlist.append("file '").append(base).append(".mp4'\n");
            addCaptions(captions, slide.narration(), position, duration);
            position += duration;
        }
        heartbeat.run();
        Files.writeString(directory.resolve("playlist.txt"), playlist);
        Files.writeString(directory.resolve("captions.vtt"), captions);
        run(
                directory,
                ffmpeg,
                "-nostdin",
                "-v",
                "error",
                "-f",
                "concat",
                "-safe",
                "1",
                "-i",
                "playlist.txt",
                "-c",
                "copy",
                "-movflags",
                "+faststart",
                "lesson.mp4");
        if (Files.size(directory.resolve("lesson.mp4")) > 30 * 1024 * 1024)
            throw new IOException("The rendered lesson exceeds the storage limit.");
    }

    private long duration(Path path) throws IOException {
        try (AudioInputStream audio = AudioSystem.getAudioInputStream(path.toFile())) {
            long millis =
                    Math.round(1000d * audio.getFrameLength() / audio.getFormat().getFrameRate());
            if (millis < 100 || millis > 90_000)
                throw new IOException("Invalid slide narration duration.");
            return millis;
        } catch (UnsupportedAudioFileException invalid) {
            throw new IOException("The slide narration could not be read.", invalid);
        }
    }

    private void addCaptions(StringBuilder output, String narration, long position, long duration) {
        var lines = wrap(narration, 64, String::length);
        int units = lines.stream().mapToInt(String::length).sum();
        long start = position;
        int offset = 0;
        for (String line : lines) {
            offset += line.length();
            long end = position + duration * offset / units;
            output.append(timestamp(start))
                    .append(" --> ")
                    .append(timestamp(end))
                    .append('\n')
                    .append(line.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"))
                    .append("\n\n");
            start = end;
        }
    }

    private String timestamp(long millis) {
        return String.format(
                Locale.ROOT,
                "%02d:%02d:%02d.%03d",
                millis / 3_600_000,
                millis / 60_000 % 60,
                millis / 1000 % 60,
                millis % 1000);
    }

    private BufferedImage image(Slide slide) {
        var image = new BufferedImage(1280, 720, BufferedImage.TYPE_INT_RGB);
        var canvas = image.createGraphics();
        try {
            canvas.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            canvas.setColor(new Color(0xFAF8F5));
            canvas.fillRect(0, 0, 1280, 720);
            canvas.setColor(new Color(0x49352B));
            canvas.fillRect(0, 0, 1280, 12);
            canvas.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
            canvas.drawString("BrewSkill", 78, 66);
            canvas.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 48));
            int line = 145;
            for (String title : wrap(slide.title(), 1124, canvas.getFontMetrics()::stringWidth)) {
                canvas.drawString(title, 78, line);
                line += 57;
            }
            canvas.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 34));
            line += 20;
            for (String point : slide.points()) {
                canvas.fillOval(82, line - 16, 9, 9);
                for (String part : wrap(point, 1080, canvas.getFontMetrics()::stringWidth)) {
                    canvas.drawString(part, 106, line);
                    line += 42;
                }
                line += 16;
            }
            canvas.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 20));
            canvas.drawString(
                    "Source PDF pages "
                            + slide.sources().stream()
                                    .map(source -> Integer.toString(source.page()))
                                    .distinct()
                                    .reduce((a, b) -> a + ", " + b)
                                    .orElse(""),
                    78,
                    673);
            return image;
        } finally {
            canvas.dispose();
        }
    }

    private List<String> wrap(
            String text, int limit, java.util.function.ToIntFunction<String> width) {
        var result = new ArrayList<String>();
        StringBuilder line = new StringBuilder();
        for (String word : text.strip().split("(?U)\\s+")) {
            String next = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && width.applyAsInt(next) > limit) {
                result.add(line.toString());
                line.setLength(0);
            }
            if (!line.isEmpty()) line.append(' ');
            word.codePoints()
                    .forEach(
                            cp -> {
                                String letters = line.toString() + Character.toString(cp);
                                if (!line.isEmpty() && width.applyAsInt(letters) > limit) {
                                    result.add(line.toString());
                                    line.setLength(0);
                                }
                                line.appendCodePoint(cp);
                            });
        }
        if (!line.isEmpty()) result.add(line.toString());
        return result;
    }

    private void run(Path directory, String... command) throws IOException, InterruptedException {
        var process =
                new ProcessBuilder(command)
                        .directory(directory.toFile())
                        .redirectErrorStream(true)
                        .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                        .start();
        try {
            if (!process.waitFor(50, TimeUnit.SECONDS) || process.exitValue() != 0)
                throw new IOException("The video renderer did not finish successfully.");
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
    }
}
