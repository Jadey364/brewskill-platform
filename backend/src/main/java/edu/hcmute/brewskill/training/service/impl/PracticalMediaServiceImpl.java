package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.domain.LearningResourceValidation.*;
import static edu.hcmute.brewskill.training.domain.TrainingValidation.invalid;
import static edu.hcmute.brewskill.training.dto.LearningResources.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.hcmute.brewskill.competency.service.TrainingSkillCatalog;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.service.CurrentIdentityFacade;
import edu.hcmute.brewskill.training.dao.PracticalMediaStore;
import edu.hcmute.brewskill.training.domain.LearningResourceValidation;
import edu.hcmute.brewskill.training.service.LearningResourceService.Media;
import edu.hcmute.brewskill.training.service.PracticalMediaService;
import edu.hcmute.brewskill.training.service.TrainingFailure;
import edu.hcmute.brewskill.training.storage.LearningMediaStorage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@Transactional
class PracticalMediaServiceImpl implements PracticalMediaService {
    private final CurrentIdentityFacade identities;
    private final TrainingSkillCatalog skills;
    private final PracticalMediaStore store;
    private final LearningMediaStorage storage;
    private final ObjectMapper mapper;
    private final String ffprobe;

    PracticalMediaServiceImpl(
            CurrentIdentityFacade identities,
            TrainingSkillCatalog skills,
            PracticalMediaStore store,
            LearningMediaStorage storage,
            ObjectMapper mapper,
            @Value("${brewskill.learning.ffprobe:ffprobe}") String ffprobe) {
        this.identities = identities;
        this.skills = skills;
        this.store = store;
        this.storage = storage;
        this.mapper = mapper;
        this.ffprobe = ffprobe;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PracticalMedia> list(Long skill, String search) {
        var actor = staff();
        if (skill != null && skill < 1) throw invalid("Select a valid skill.");
        var filter = search == null || search.isBlank() ? "" : text(search, 120, "Search");
        String pattern =
                "%"
                        + filter.toLowerCase(Locale.ROOT)
                                .replace("\\", "\\\\")
                                .replace("%", "\\%")
                                .replace("_", "\\_")
                        + "%";
        return store.list(actor.id(), actor.manager(), skill, pattern);
    }

    @Override
    public PracticalMedia upload(
            PracticalMediaInput input, String mime, long size, InputStream data) {
        var actor = staff();
        if (size < 1
                || size > MAX_BYTES
                || mime == null
                || !Set.of("video/mp4", "image/png", "image/jpeg").contains(mime))
            throw invalid("Upload an MP4, PNG or JPEG file of at most 10 MiB.");
        boolean video = mime.equals("video/mp4");
        var details = metadata(input, video);
        UUID id = UUID.randomUUID();
        Path work = null;
        try {
            work = storage.workspace();
            Path file = work.resolve(video ? "input.mp4" : "input.img");
            try (var output = Files.newOutputStream(file)) {
                byte[] buffer = new byte[8192];
                long total = 0;
                for (int count; (count = data.read(buffer)) != -1; ) {
                    total += count;
                    if (total > size) throw invalid("The upload exceeds its declared size.");
                    output.write(buffer, 0, count);
                }
                if (total != size) throw invalid("The upload is incomplete.");
            }
            int duration = video ? probe(work, file) : verifyImage(mime, file);
            skills.resolveAndLock(List.of(details.skillId()));
            storage.savePractical(file, id);
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCompletion(int status) {
                            if (status != STATUS_COMMITTED) storage.discardPractical(id);
                        }
                    });
            return store.insert(
                    new PracticalMedia(
                            id,
                            actor.id(),
                            details,
                            video ? "VIDEO" : "IMAGE",
                            mime,
                            size,
                            duration,
                            "DRAFT",
                            null,
                            null,
                            null));
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
            throw new TrainingFailure(
                    503, "PRACTICAL_MEDIA_INTERRUPTED", "Media validation was interrupted.");
        } catch (IOException failure) {
            throw invalid("The practical media could not be read or validated.");
        } finally {
            storage.clean(work);
        }
    }

    private int probe(Path work, Path file) throws IOException, InterruptedException {
        Path report = work.resolve("probe.json");
        MediaProcess.run(
                work,
                () -> {},
                Duration.ofSeconds(15),
                report,
                "Practical clip validation",
                ffprobe,
                "-v",
                "error",
                "-f",
                "mov",
                "-protocol_whitelist",
                "file",
                "-select_streams",
                "V:0",
                "-show_entries",
                "stream=codec_name,width,height:format=duration",
                "-of",
                "json",
                file.toString());
        var result = mapper.readTree(report.toFile());
        var stream = result.path("streams").path(0);
        double seconds = result.path("format").path("duration").asDouble(0);
        if (!"h264".equals(stream.path("codec_name").asText())
                || !dimension(stream.path("width").asInt(), stream.path("height").asInt())
                || !Double.isFinite(seconds)
                || seconds < 1
                || seconds > 60)
            throw invalid("Use a 1–60 second H.264 clip at a resolution up to 1920 × 1920.");
        return (int) Math.round(seconds * 1000);
    }

    private static int verifyImage(String mime, Path file) throws IOException {
        try (var input = ImageIO.createImageInputStream(file.toFile())) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw invalid("Use a valid PNG or JPEG image.");
            var reader = readers.next();
            try {
                reader.setInput(input);
                if (!mime.endsWith(reader.getFormatName().toLowerCase(Locale.ROOT))
                        || !dimension(reader.getWidth(0), reader.getHeight(0))
                        || reader.read(0) == null)
                    throw invalid(
                            "Use a valid PNG or JPEG image at a resolution up to 1920 × 1920.");
            } finally {
                reader.dispose();
            }
        }
        return 0;
    }

    private static boolean dimension(int width, int height) {
        return width > 0 && height > 0 && width <= 1920 && height <= 1920;
    }

    private PracticalMediaInput metadata(PracticalMediaInput input, boolean video) {
        if (input == null || input.skillId() == null || input.skillId() < 1)
            throw invalid("Select a practical media skill.");
        String classification = text(input.classification(), 10, "Classification");
        if (!(video ? Set.of("CORRECT", "MISTAKE") : Set.of("REFERENCE")).contains(classification))
            throw invalid("Classify a video as correct or mistake. Use reference for images.");
        String url = input.sourceUrl();
        if (url != null && !url.isBlank()) {
            url = text(url, 600, "Source URL");
            try {
                var uri = URI.create(url);
                if (!"https".equalsIgnoreCase(uri.getScheme())
                        || uri.getHost() == null
                        || uri.getUserInfo() != null) throw new IllegalArgumentException();
            } catch (IllegalArgumentException failure) {
                throw invalid("Use an HTTPS source URL or leave it blank for an original upload.");
            }
        } else url = null;
        return new PracticalMediaInput(
                input.skillId(),
                text(input.technique(), 120, "Technique"),
                text(input.description(), 600, "Technique description"),
                classification,
                text(input.tags(), 200, "Tags"),
                text(input.author(), 160, "Author"),
                text(input.license(), 160, "License or rights"),
                text(input.attribution(), 400, "Attribution"),
                url);
    }

    @Override
    public PracticalMedia review(UUID id, Command decision) {
        var actor = staff();
        if (!actor.manager()) throw forbidden();
        var action = decision == null ? "" : decision.action();
        String status =
                "APPROVE".equals(action) ? "APPROVED" : "REJECT".equals(action) ? "REJECTED" : null;
        if (status == null) throw invalid("Select approve or reject.");
        return store.review(
                        id,
                        actor.id(),
                        status,
                        comments(decision.comments(), status.equals("REJECTED")))
                .orElseThrow(
                        () ->
                                conflict(
                                        "Only another staff member's unreviewed upload can be reviewed."));
    }

    @Override
    @Transactional(readOnly = true)
    public Media read(UUID id) {
        var actor = staff();
        var asset =
                store.find(id)
                        .filter(
                                media ->
                                        actor.manager()
                                                || media.ownerId() == actor.id()
                                                || media.status().equals("APPROVED"))
                        .orElseThrow(LearningResourceValidation::missing);
        var file = storage.practicalFile(id);
        if (!Files.isRegularFile(file)) throw missing();
        String extension = asset.mimeType().substring(asset.mimeType().indexOf('/') + 1);
        return new Media(
                new FileSystemResource(file), "demonstration." + extension, asset.mimeType());
    }

    private Actor staff() {
        var identity = identities.requireCurrentIdentity();
        var roles = identity.activeRoles();
        if (roles.size() != 1 || (!roles.contains(Role.TRAINER) && !roles.contains(Role.MANAGER)))
            throw forbidden();
        return new Actor(identity.userId(), roles.contains(Role.MANAGER));
    }

    private static TrainingFailure forbidden() {
        return new TrainingFailure(403, "FORBIDDEN", "Access is denied.");
    }

    private record Actor(long id, boolean manager) {}
}
