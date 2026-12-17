package edu.hcmute.brewskill.training.storage;

import edu.hcmute.brewskill.training.service.TrainingFailure;
import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
public class LearningMediaStorage {
    private static final Logger LOG = LoggerFactory.getLogger(LearningMediaStorage.class);
    private final Path root;

    public LearningMediaStorage(
            @Value("${brewskill.learning.media-directory:../work/learning-media}") String root) {
        this.root = Path.of(root).toAbsolutePath().normalize();
    }

    public Path workspace() throws IOException {
        Files.createDirectories(root);
        return Files.createTempDirectory(root, ".generation-");
    }

    public void save(Path workspace, UUID id) throws IOException {
        Path output = Files.createDirectory(workspace.resolve("assets"));
        Files.move(workspace.resolve("lesson.mp4"), output.resolve("lesson.mp4"));
        Files.move(workspace.resolve("captions.vtt"), output.resolve("captions.vtt"));
        if (Files.isRegularFile(workspace.resolve("chapters.json")))
            Files.move(workspace.resolve("chapters.json"), output.resolve("chapters.json"));
        Files.move(output, root.resolve(id.toString()), StandardCopyOption.ATOMIC_MOVE);
    }

    public Resource read(UUID id, String extension) {
        Path folder = root.resolve(id.toString());
        String name =
                switch (extension) {
                    case "mp4" -> "lesson.mp4";
                    case "vtt" -> "captions.vtt";
                    case "chapters" -> "chapters.json";
                    default -> throw new IllegalArgumentException("Unknown learning asset.");
                };
        Path file = folder.resolve(name);
        if (!Files.isDirectory(folder, LinkOption.NOFOLLOW_LINKS)
                || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS))
            throw new TrainingFailure(
                    503,
                    "LEARNING_MEDIA_UNAVAILABLE",
                    "The learning media is currently unavailable.");
        return new FileSystemResource(file);
    }

    public void discard(UUID id) {
        clean(root.resolve(id.toString()));
    }

    public Path practicalFile(UUID id) {
        return root.resolve("practical").resolve(id.toString());
    }

    public void savePractical(Path source, UUID id) throws IOException {
        Path destination = practicalFile(id);
        Files.createDirectories(destination.getParent());
        Files.move(source, destination, StandardCopyOption.ATOMIC_MOVE);
    }

    public void discardPractical(UUID id) {
        try {
            Files.deleteIfExists(practicalFile(id));
        } catch (IOException failure) {
            LOG.warn("An uncommitted practical media upload could not be removed.");
        }
    }

    public void clean(Path folder) {
        if (folder == null
                || !root.equals(folder.getParent())
                || !Files.exists(folder, LinkOption.NOFOLLOW_LINKS)) return;
        try (var paths = Files.walk(folder)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList())
                Files.deleteIfExists(path);
        } catch (IOException failure) {
            LOG.warn("A learning media workspace could not be cleaned.");
        }
    }
}
