package edu.hcmute.brewskill.practice.media;

import edu.hcmute.brewskill.practice.config.PracticeMediaProperties;
import edu.hcmute.brewskill.practice.dto.MediaUpload;
import edu.hcmute.brewskill.practice.service.PracticeFailure;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class PracticeMediaStorage {
    public static final long MAX_UPLOAD_BYTES = 50L * 1024 * 1024;
    private static final Set<String> MP4_BRANDS =
            Set.of(
                    "isom", "iso2", "iso4", "iso5", "iso6", "mp41", "mp42", "avc1", "M4V ", "mmp4",
                    "dash", "mp4v");
    private final Path directory;

    public PracticeMediaStorage(PracticeMediaProperties properties) {
        try {
            Files.createDirectories(properties.directory());
            directory = properties.directory().toRealPath();
        } catch (IOException error) {
            throw new IllegalStateException("Practice media storage is unavailable.");
        }
    }

    public String store(MediaUpload upload) {
        if (upload == null || upload.size() <= 0) throw missingFile();
        if (upload.size() > MAX_UPLOAD_BYTES) throw invalidMedia();
        String type =
                upload.contentType() == null
                        ? ""
                        : upload.contentType().split(";", 2)[0].strip().toLowerCase(Locale.ROOT);
        String extension =
                switch (type) {
                    case "image/jpeg" -> "jpg";
                    case "video/mp4" -> "mp4";
                    default -> throw invalidMedia();
                };
        Path temporary = null;
        try {
            temporary = Files.createTempFile(directory, "upload-", ".tmp");
            long total = 0;
            byte[] header = new byte[16];
            int headerLength = 0;
            try (InputStream input = upload.content();
                    OutputStream output = Files.newOutputStream(temporary)) {
                byte[] buffer = new byte[65536];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    total += read;
                    if (total > MAX_UPLOAD_BYTES) throw invalidMedia();
                    if (headerLength < header.length) {
                        int copy = Math.min(header.length - headerLength, read);
                        System.arraycopy(buffer, 0, header, headerLength, copy);
                        headerLength += copy;
                    }
                    output.write(buffer, 0, read);
                }
            }
            if (total == 0) throw missingFile();
            validateContent(type, header, headerLength);
            String key = UUID.randomUUID() + "." + extension;
            try {
                Files.move(temporary, path(key), StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, path(key));
            }
            temporary = null;
            return key;
        } catch (PracticeFailure failure) {
            throw failure;
        } catch (IOException error) {
            throw new PracticeFailure(
                    503,
                    "PRACTICE_STORAGE_UNAVAILABLE",
                    "The evidence file could not be saved. Please try again.");
        } finally {
            if (temporary != null)
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException ignored) {
                }
        }
    }

    public byte[] read(String key) {
        try {
            Path path = path(key);
            if (Files.isSymbolicLink(path)) throw new IOException();
            return Files.readAllBytes(path);
        } catch (IOException | IllegalArgumentException error) {
            throw new PracticeFailure(
                    404,
                    "MEDIA_NOT_FOUND",
                    "Media file could not be loaded. Please try again later or contact support.");
        }
    }

    public void remove(String key) {
        if (key == null) return;
        try {
            Files.deleteIfExists(path(key));
        } catch (IOException | IllegalArgumentException error) {
            org.slf4j.LoggerFactory.getLogger(PracticeMediaStorage.class)
                    .warn("An unused evidence file could not be removed.");
        }
    }

    private void validateContent(String type, byte[] header, int length) {
        if (type.equals("image/jpeg")) {
            if (length < 3
                    || (header[0] & 0xFF) != 0xFF
                    || (header[1] & 0xFF) != 0xD8
                    || (header[2] & 0xFF) != 0xFF) throw invalidMedia();
            return;
        }
        if (length < 12
                || header[4] != 'f'
                || header[5] != 't'
                || header[6] != 'y'
                || header[7] != 'p') throw invalidMedia();
        String brand = new String(header, 8, 4, StandardCharsets.US_ASCII);
        if (!MP4_BRANDS.contains(brand)) throw invalidMedia();
    }

    private Path path(String key) {
        if (key == null
                || !key.matches(
                        "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|mp4)"))
            throw new IllegalArgumentException("Invalid evidence reference.");
        return directory.resolve(key);
    }

    private PracticeFailure missingFile() {
        return new PracticeFailure(400, "MISSING_FILE", "Please select a file to upload.");
    }

    private PracticeFailure invalidMedia() {
        return new PracticeFailure(
                413, "INVALID_MEDIA", "Invalid file type or file size exceeds the allowed limit.");
    }
}
