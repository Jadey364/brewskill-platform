package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.dto.LearningResources.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.hcmute.brewskill.training.storage.LearningMediaStorage;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;
import javax.sound.sampled.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class NarratedSlides {
    private static final int FPS = 25;
    private static final long MAX_VIDEO_BYTES = 30L * 1024 * 1024;
    private static final long MAX_PRACTICAL_VIDEO_BYTES = 64L * 1024 * 1024;
    private static final String LOUDNESS = "loudnorm=I=-16:TP=-1.5:LRA=11";
    private static final double EXPORT_PEAK_LIMIT = -1.05;
    private static final Duration FFMPEG_TIMEOUT = Duration.ofSeconds(90);
    private final String ffmpeg;
    private final LocalNarration narration;
    private final ObjectMapper mapper;

    NarratedSlides(
            @Value("${brewskill.learning.ffmpeg:ffmpeg}") String ffmpeg,
            LocalNarration narration,
            ObjectMapper mapper) {
        this.ffmpeg = ffmpeg;
        this.narration = narration;
        this.mapper = mapper;
    }

    void render(Path directory, List<Slide> slides, Runnable heartbeat)
            throws IOException, InterruptedException {
        compose(
                directory,
                slides.stream().map(slide -> new Shot(slide, null, null, null)).toList(),
                heartbeat,
                false,
                EspressoRecipeIllustration.NONE);
    }

    void renderPractical(
            Path directory,
            Metadata info,
            Tutorial tutorial,
            List<PracticalStoryboards.SceneMedia> scenes,
            LearningMediaStorage storage,
            Runnable heartbeat)
            throws IOException, InterruptedException {
        var shots = new ArrayList<Shot>();
        String title = info.name();
        shots.add(
                new Shot(
                        new Slide(
                                title,
                                tutorial.objectives().stream().limit(2).toList(),
                                tutorial.objectives().get(0),
                                scenes.get(0).scene().sources()),
                        null,
                        null,
                        "Introduction"));
        for (int index = 0; index < scenes.size(); index++) {
            var item = scenes.get(index);
            var scene = item.scene();
            String step = "Step " + (index + 1) + " · " + scene.title();
            String quality = scene.quality();
            String chapter = scene.title();
            if (item.visual() != null) {
                shots.add(
                        new Shot(
                                new Slide(step, List.of(quality), "", scene.sources()),
                                item.visual(),
                                storage.practicalFile(item.visual().id()),
                                chapter));
                chapter = null;
            }
            if (scene.animation() != null) {
                for (int phase = 0; phase < scene.animation().beats().size(); phase++) {
                    Beat beat = scene.animation().beats().get(phase);
                    shots.add(
                            new Shot(
                                    new Slide(
                                            step,
                                            List.of(quality),
                                            beat.narration(),
                                            scene.sources()),
                                    null,
                                    null,
                                    chapter,
                                    new MotionShot(
                                            scene.animation().technique(),
                                            beat.action(),
                                            phase,
                                            beat.seconds())));
                    chapter = null;
                }
            }
            if (item.demonstration() != null)
                shots.add(
                        new Shot(
                                new Slide(
                                        scene.animation() == null
                                                ? step
                                                : "Approved footage · " + scene.title(),
                                        List.of(quality),
                                        scene.animation() == null ? scene.narration() : "",
                                        scene.sources()),
                                item.demonstration(),
                                storage.practicalFile(item.demonstration().id()),
                                chapter));
            if (item.comparison() != null) {
                shots.add(
                        new Shot(
                                new Slide(
                                        "Common mistake · " + scene.title(),
                                        List.of(scene.correction()),
                                        scene.mistake() + " " + scene.correction(),
                                        scene.sources()),
                                item.comparison(),
                                storage.practicalFile(item.comparison().id()),
                                null));
            } else if (scene.mistake() != null && !scene.mistake().isBlank()) {
                shots.add(
                        new Shot(
                                new Slide(
                                        "Common mistake · " + scene.title(),
                                        List.of(scene.mistake(), scene.correction()),
                                        scene.mistake() + " " + scene.correction(),
                                        scene.sources()),
                                null,
                                null,
                                null));
            }
        }
        var practice = tutorial.practice().stream().limit(4).toList();
        shots.add(
                new Shot(
                        new Slide(
                                "Practice checklist",
                                practice,
                                String.join(" ", practice),
                                List.of()),
                        null,
                        null,
                        "Practice checklist"));
        compose(directory, shots, heartbeat, true, EspressoRecipeIllustration.cited(tutorial));
    }

    private record MotionShot(Technique technique, Motion action, int phase, int seconds) {}

    private record Shot(
            Slide slide, PracticalMedia media, Path file, String chapter, MotionShot motion) {
        Shot(Slide slide, PracticalMedia media, Path file, String chapter) {
            this(slide, media, file, chapter, null);
        }
    }

    private void compose(
            Path directory,
            List<Shot> shots,
            Runnable heartbeat,
            boolean practical,
            EspressoRecipeIllustration recipe)
            throws IOException, InterruptedException {
        var script =
                shots.stream().map(shot -> LocalNarration.cues(shot.slide().narration())).toList();
        var cuesForVideo = script.stream().flatMap(List::stream).toList();
        if (practical)
            narration.synthesize(directory, cuesForVideo, heartbeat, Duration.ofMinutes(12));
        else narration.synthesize(directory, cuesForVideo, heartbeat);
        int rate;
        try (var first = readAudio(directory.resolve("cue-0.wav"))) {
            rate = (int) first.getFormat().getSampleRate();
        }
        int samplesPerFrame = rate / FPS;
        var playlist = new StringBuilder();
        var captions = new StringBuilder("WEBVTT\n\n");
        int cueIndex = 0;
        long position = 0;
        var chapterStarts = new ArrayList<Chapter>();
        try (var pcm = Files.newOutputStream(directory.resolve("narration.pcm"))) {
            for (int index = 0; index < shots.size(); index++) {
                heartbeat.run();
                Shot shot = shots.get(index);
                long slideStart = position;
                if (shot.chapter() != null)
                    chapterStarts.add(
                            new Chapter(shot.chapter(), Math.round(slideStart * 1000d / rate), 0));
                List<String> cues = script.get(index);
                var motionCues = new ArrayList<AnimationTiming.Cue>();
                for (int part = 0; part < cues.size(); part++) {
                    String text = cues.get(part);
                    long spokenSamples = appendCue(directory, cueIndex++, rate, pcm);
                    addCaption(captions, text, position, position + spokenSamples, rate);
                    if (shot.motion() != null)
                        motionCues.add(
                                new AnimationTiming.Cue(
                                        text,
                                        position - slideStart,
                                        position + spokenSamples - slideStart));
                    position += spokenSamples;
                    if (part + 1 < cues.size()) {
                        int pause = text.matches(".*[.!?][\"'”’)]*$") ? 140 : 70;
                        position += silence(pcm, rate * pause / 1000);
                    }
                }
                long frames = slideFrames(position - slideStart, rate);
                if (shot.motion() != null) {
                    long speechFrames =
                            (position - slideStart + rate / 4 + samplesPerFrame - 1)
                                    / samplesPerFrame;
                    frames = Math.max(shot.motion().seconds() * FPS, speechFrames);
                }
                if (shot.media() != null)
                    frames = Math.max(frames, (shot.media().durationMs() * FPS + 999L) / 1000);
                position += silence(pcm, frames * samplesPerFrame - (position - slideStart));
                String base = "slide-" + index;
                if (shot.motion() != null)
                    encodeAnimation(
                            directory,
                            heartbeat,
                            shot.motion(),
                            base,
                            frames,
                            samplesPerFrame,
                            AnimationTiming.forNarration(shot.motion().action(), motionCues),
                            recipe);
                else if (shot.media() != null)
                    encodeFootage(directory, heartbeat, shot, base, frames);
                else {
                    ImageIO.write(
                            image(shot.slide()), "png", directory.resolve(base + ".png").toFile());
                    run(
                            directory,
                            heartbeat,
                            null,
                            "Slide encoding",
                            "-loop",
                            "1",
                            "-framerate",
                            Integer.toString(FPS),
                            "-i",
                            base + ".png",
                            "-frames:v",
                            Long.toString(frames),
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
                            base + ".mp4");
                }
                playlist.append("file '").append(base).append(".mp4'\n");
            }
        }
        Files.writeString(directory.resolve("playlist.txt"), playlist);
        Files.writeString(directory.resolve("captions.vtt"), captions);
        if (practical) {
            var chapters = new ArrayList<Chapter>();
            for (int index = 0; index < chapterStarts.size(); index++) {
                var start = chapterStarts.get(index);
                long end =
                        index + 1 < chapterStarts.size()
                                ? chapterStarts.get(index + 1).startMs()
                                : Math.round(position * 1000d / rate);
                chapters.add(new Chapter(start.title(), start.startMs(), end));
            }
            mapper.writeValue(directory.resolve("chapters.json").toFile(), chapters);
        }
        var metrics = directory.resolve("loudness.txt");
        String frequency = Integer.toString(rate);
        run(
                directory,
                heartbeat,
                metrics,
                "Narration loudness analysis",
                "-f",
                "s16le",
                "-ar",
                frequency,
                "-ac",
                "1",
                "-i",
                "narration.pcm",
                "-af",
                LOUDNESS + ":print_format=json",
                "-f",
                "null",
                "-");
        var measured = loudnessReport(metrics);
        var filter = new StringBuilder(LOUDNESS);
        for (String[] value :
                List.of(
                        new String[] {"measured_I", "input_i"},
                        new String[] {"measured_TP", "input_tp"},
                        new String[] {"measured_LRA", "input_lra"},
                        new String[] {"measured_thresh", "input_thresh"},
                        new String[] {"offset", "target_offset"})) {
            double number = measured.path(value[1]).asDouble(Double.NaN);
            if (!Double.isFinite(number))
                throw new IOException("Narration loudness could not be measured.");
            filter.append(':').append(value[0]).append('=').append(number);
        }
        String normalization = filter + ":linear=true";
        mux(directory, heartbeat, frequency, normalization);
        if (practical) verifyExportPeak(directory, heartbeat, frequency, normalization);
        long maxBytes = practical ? MAX_PRACTICAL_VIDEO_BYTES : MAX_VIDEO_BYTES;
        if (Files.size(directory.resolve("lesson.mp4")) > maxBytes)
            throw new IOException("The rendered lesson exceeds the storage limit.");
    }

    private JsonNode loudnessReport(Path path) throws IOException {
        String report = Files.readString(path);
        int start = report.lastIndexOf('{');
        int end = report.lastIndexOf('}');
        if (start < 0 || end <= start)
            throw new IOException("Narration loudness could not be measured.");
        return mapper.readTree(report.substring(start, end + 1));
    }

    private void verifyExportPeak(
            Path directory, Runnable heartbeat, String frequency, String normalization)
            throws IOException, InterruptedException {
        Path report = directory.resolve("decoded-loudness.txt");
        double peak = exportedPeak(directory, heartbeat, report);
        if (peak <= EXPORT_PEAK_LIMIT) return;
        double limitDb = Math.min(-2.6, -2.95 - peak);
        String limiter =
                normalization
                        + ",aresample=192000,alimiter=limit="
                        + Math.pow(10, limitDb / 20)
                        + ":attack=2:release=60:level=0:latency=1,aresample=48000";
        mux(directory, heartbeat, frequency, limiter);
        peak = exportedPeak(directory, heartbeat, report);
        if (peak <= EXPORT_PEAK_LIMIT) return;
        mux(directory, heartbeat, frequency, limiter + ",volume=" + (-1.4 - peak) + "dB");
        if (exportedPeak(directory, heartbeat, report) > EXPORT_PEAK_LIMIT)
            throw new IOException("The decoded narration exceeded the true-peak limit.");
    }

    private double exportedPeak(Path directory, Runnable heartbeat, Path report)
            throws IOException, InterruptedException {
        run(
                directory,
                heartbeat,
                report,
                "Decoded narration true-peak analysis",
                "-i",
                "lesson.mp4",
                "-map",
                "0:a:0",
                "-af",
                LOUDNESS + ":print_format=json",
                "-f",
                "null",
                "-");
        double peak = loudnessReport(report).path("input_tp").asDouble(Double.NaN);
        if (!Double.isFinite(peak))
            throw new IOException("Decoded narration true peak could not be measured.");
        return peak;
    }

    private void mux(Path directory, Runnable heartbeat, String frequency, String filter)
            throws IOException, InterruptedException {
        run(
                directory,
                heartbeat,
                null,
                "Lesson audio and video mux",
                "-y",
                "-f",
                "concat",
                "-safe",
                "1",
                "-i",
                "playlist.txt",
                "-f",
                "s16le",
                "-ar",
                frequency,
                "-ac",
                "1",
                "-i",
                "narration.pcm",
                "-map",
                "0:v",
                "-map",
                "1:a",
                "-c:v",
                "copy",
                "-af",
                filter,
                "-c:a",
                "aac",
                "-ar",
                "48000",
                "-ac",
                "1",
                "-b:a",
                "128k",
                "-movflags",
                "+faststart",
                "lesson.mp4");
    }

    private void encodeAnimation(
            Path directory,
            Runnable heartbeat,
            MotionShot motion,
            String base,
            long frames,
            int samplesPerFrame,
            AnimationTiming timing,
            EspressoRecipeIllustration recipe)
            throws IOException, InterruptedException {
        var staging = Files.createDirectory(directory.resolve(base + "-frames"));
        EspressoAnimationFrames.write(
                staging,
                motion.technique(),
                motion.phase(),
                Math.toIntExact(frames),
                samplesPerFrame,
                timing,
                recipe,
                heartbeat);
        run(
                directory,
                heartbeat,
                null,
                "Animation encoding",
                "-framerate",
                Integer.toString(FPS),
                "-start_number",
                "0",
                "-i",
                staging.getFileName() + "/%05d.jpg",
                "-frames:v",
                Long.toString(frames),
                "-c:v",
                "libx264",
                "-threads",
                "2",
                "-preset",
                "veryfast",
                "-crf",
                "23",
                "-pix_fmt",
                "yuv420p",
                base + ".mp4");
        try (var images = Files.list(staging)) {
            for (Path frame : images.toList()) Files.delete(frame);
        }
        Files.delete(staging);
    }

    private void encodeFootage(
            Path directory, Runnable heartbeat, Shot shot, String base, long frames)
            throws IOException, InterruptedException {
        String panel = base + "-panel.png";
        ImageIO.write(annotation(shot), "png", directory.resolve(panel).toFile());
        boolean still = shot.media().kind().equals("IMAGE");
        var arguments = new ArrayList<String>();
        if (still) {
            String format = shot.media().mimeType().equals("image/png") ? "png" : "mjpeg";
            arguments.addAll(
                    List.of(
                            "-loop",
                            "1",
                            "-framerate",
                            "25",
                            "-f",
                            "image2",
                            "-pattern_type",
                            "none",
                            "-c:v",
                            format));
        } else arguments.addAll(List.of("-f", "mov"));
        arguments.addAll(
                List.of(
                        "-protocol_whitelist",
                        "file",
                        "-i",
                        shot.file().toString(),
                        "-i",
                        panel,
                        "-filter_complex_threads",
                        "2",
                        "-filter_complex",
                        "[0:V:0]fps=25,scale=1280:570:force_original_aspect_ratio=decrease:force_divisible_by=2,"
                                + "setsar=1,pad=1280:720:(ow-iw)/2:(570-ih)/2,"
                                + (still ? "fade=t=in:d=0.24," : "")
                                + "tpad=stop_mode=clone:stop=-1[v];"
                                + "[v][1:v]overlay=0:570[out]",
                        "-map",
                        "[out]",
                        "-frames:v",
                        Long.toString(frames),
                        "-c:v",
                        "libx264",
                        "-threads",
                        "2",
                        "-preset",
                        "veryfast",
                        "-crf",
                        "26",
                        "-maxrate",
                        "1400k",
                        "-bufsize",
                        "2800k",
                        "-pix_fmt",
                        "yuv420p",
                        base + ".mp4"));
        run(
                directory,
                heartbeat,
                null,
                "Practical scene encoding",
                arguments.toArray(String[]::new));
    }

    private BufferedImage annotation(Shot shot) {
        var panel = new BufferedImage(1280, 150, BufferedImage.TYPE_INT_RGB);
        var canvas = panel.createGraphics();
        try {
            canvas.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            canvas.setColor(new Color(0x49352B));
            canvas.fillRect(0, 0, 1280, 150);
            canvas.setColor(Color.WHITE);
            canvas.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 27));
            canvas.drawString("BrewSkill  |  " + shot.slide().title(), 40, 35);
            canvas.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 23));
            int line = 65;
            for (String text :
                    wrap(
                            shot.slide().points().get(0),
                            1190,
                            canvas.getFontMetrics()::stringWidth)) {
                canvas.drawString(text, 40, line);
                line += 24;
            }
            canvas.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
            var details = shot.media().details();
            var credit =
                    wrap(
                            details.attribution() + " · " + details.license(),
                            1200,
                            canvas.getFontMetrics()::stringWidth);
            canvas.drawString(credit.get(0), 40, 136);
            return panel;
        } finally {
            canvas.dispose();
        }
    }

    static long slideFrames(long speechSamples, int rate) {
        int samplesPerFrame = rate / FPS;
        // Keep the slide visible through the final word and a small reading pause.
        long padded = Math.max(4L * rate, speechSamples + rate * 300L / 1000);
        return (padded + samplesPerFrame - 1) / samplesPerFrame;
    }

    private AudioInputStream readAudio(Path path) throws IOException {
        try {
            return AudioSystem.getAudioInputStream(path.toFile());
        } catch (UnsupportedAudioFileException invalid) {
            throw new IOException("The slide narration could not be read.", invalid);
        }
    }

    private long appendCue(Path directory, int index, int rate, OutputStream pcm)
            throws IOException {
        try (var wav = readAudio(directory.resolve(LocalNarration.cue(index) + ".wav"))) {
            var format = wav.getFormat();
            long samples = wav.getFrameLength();
            if (rate < 8000
                    || rate % FPS != 0
                    || format.getSampleRate() != rate
                    || !AudioFormat.Encoding.PCM_SIGNED.equals(format.getEncoding())
                    || format.isBigEndian()
                    || format.getChannels() != 1
                    || format.getSampleSizeInBits() != 16
                    || format.getFrameSize() != 2
                    || samples < rate / 10
                    || samples > 90L * rate)
                throw new IOException("Invalid narration audio format or duration.");
            if (wav.transferTo(pcm) != samples * 2)
                throw new IOException("The narration audio is incomplete.");
            return samples;
        }
    }

    private static long silence(OutputStream pcm, long samples) throws IOException {
        byte[] zeros = new byte[8192];
        for (long bytes = samples * 2; bytes > 0; bytes -= zeros.length)
            pcm.write(zeros, 0, (int) Math.min(bytes, zeros.length));
        return samples;
    }

    private void addCaption(StringBuilder output, String text, long start, long end, int rate) {
        output.append(timestamp(Math.round(start * 1000d / rate)))
                .append(" --> ")
                .append(timestamp(Math.round(end * 1000d / rate)))
                .append('\n')
                .append(
                        String.join("\n", wrap(text, 50, String::length))
                                .replace("&", "&amp;")
                                .replace("<", "&lt;")
                                .replace(">", "&gt;"))
                .append("\n\n");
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

    private void run(
            Path directory, Runnable heartbeat, Path metrics, String step, String... arguments)
            throws IOException, InterruptedException {
        var command =
                new ArrayList<>(
                        List.of(ffmpeg, "-nostdin", "-v", metrics == null ? "error" : "info"));
        command.addAll(List.of(arguments));
        MediaProcess.run(
                directory,
                heartbeat,
                FFMPEG_TIMEOUT,
                metrics,
                step,
                command.toArray(String[]::new));
    }
}
