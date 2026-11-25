package edu.hcmute.brewskill.identity.avatar;

import edu.hcmute.brewskill.identity.config.AvatarProperties;
import edu.hcmute.brewskill.identity.service.AuthenticationFailure;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.*;
import javax.imageio.stream.MemoryCacheImageInputStream;
import org.springframework.stereotype.Component;

@Component
public class LocalAvatarStorage {
    public static final int MAX_UPLOAD_BYTES =
            edu.hcmute.brewskill.identity.service.ProfileService.MAX_AVATAR_BYTES;
    private final Path directory;

    public LocalAvatarStorage(AvatarProperties properties) {
        try {
            Files.createDirectories(properties.directory());
            directory = properties.directory().toRealPath();
        } catch (IOException error) {
            throw new IllegalStateException("Avatar storage is unavailable.");
        }
    }

    public String store(byte[] input, String contentType) {
        if (input.length == 0 || input.length > MAX_UPLOAD_BYTES)
            throw invalid(413, "Choose an image up to 2 MB.");
        String type =
                contentType == null ? "" : contentType.split(";", 2)[0].toLowerCase(Locale.ROOT);
        String expected =
                switch (type) {
                    case "image/jpeg" -> "jpeg";
                    case "image/png" -> "png";
                    case "image/webp" -> "webp";
                    default -> throw invalid(415, "Choose a JPEG, PNG or WebP image.");
                };
        byte[] canonical;
        try (var stream = new MemoryCacheImageInputStream(new ByteArrayInputStream(input))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw invalid(400, "The image could not be decoded.");
            ImageReader reader = readers.next();
            try {
                reader.addIIOReadWarningListener(
                        (source, warning) -> {
                            throw invalid(400, "The image contains invalid or incomplete data.");
                        });
                reader.setInput(stream, true, true);
                if (!reader.getFormatName().equalsIgnoreCase(expected))
                    throw invalid(415, "The image content does not match its media type.");
                int width = reader.getWidth(0), height = reader.getHeight(0);
                if (width < 1
                        || height < 1
                        || width > 4096
                        || height > 4096
                        || (long) width * height > 4_000_000)
                    throw invalid(
                            400,
                            "Choose an image with at most 4 million pixels and dimensions up to 4096.");
                BufferedImage image = reader.read(0);
                if (image == null) throw invalid(400, "The image could not be decoded.");
                var output = new ByteArrayOutputStream();
                if (!ImageIO.write(image, "png", output)) throw new IOException();
                canonical = output.toByteArray();
                if (canonical.length > 8 * 1024 * 1024)
                    throw invalid(400, "The processed image is too large.");
            } finally {
                reader.dispose();
            }
        } catch (AuthenticationFailure failure) {
            throw failure;
        } catch (IOException | RuntimeException error) {
            throw invalid(400, "The image could not be decoded.");
        }
        String key = UUID.randomUUID() + ".png";
        Path temporary = null;
        try {
            temporary = Files.createTempFile(directory, "upload-", ".tmp");
            Files.write(temporary, canonical);
            try {
                Files.move(temporary, path(key), StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, path(key));
            }
            return key;
        } catch (IOException error) {
            throw new AuthenticationFailure(
                    503,
                    "AVATAR_STORAGE_UNAVAILABLE",
                    "Your avatar could not be saved. Please try again.");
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
            throw new AuthenticationFailure(404, "AVATAR_NOT_FOUND", "The avatar is unavailable.");
        }
    }

    public void remove(String key) {
        if (key == null) return;
        try {
            Files.deleteIfExists(path(key));
        } catch (IOException error) {
            org.slf4j.LoggerFactory.getLogger(LocalAvatarStorage.class)
                    .warn("An unused avatar could not be removed.");
        }
    }

    private Path path(String key) {
        if (key == null
                || !key.matches(
                        "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.png"))
            throw new IllegalArgumentException("Invalid avatar reference.");
        return directory.resolve(key);
    }

    private AuthenticationFailure invalid(int status, String message) {
        return new AuthenticationFailure(status, "INVALID_AVATAR", message);
    }
}
