package edu.hcmute.brewskill.training.storage;

import edu.hcmute.brewskill.training.service.TrainingFailure;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.cos.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.*;

@Component
public class PrivateTrainingDocuments {
    public static final int MAX_BYTES = 10 * 1024 * 1024;
    private final Path directory;
    private static final org.slf4j.Logger LOG =
            org.slf4j.LoggerFactory.getLogger(PrivateTrainingDocuments.class);

    public PrivateTrainingDocuments(
            @Value("${brewskill.training.documents-directory:../work/training-documents}")
                    String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    public String store(byte[] bytes) {
        validate(bytes);
        return write(bytes);
    }

    private String write(byte[] bytes) {
        if (!TransactionSynchronizationManager.isSynchronizationActive())
            throw new IllegalStateException("Document writes require an active transaction.");
        String key = UUID.randomUUID() + ".pdf";
        try {
            Files.createDirectories(directory);
            Files.write(path(key), bytes, StandardOpenOption.CREATE_NEW);
        } catch (IOException failure) {
            delete(key);
            throw unavailable();
        }
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status != STATUS_COMMITTED) delete(key);
                    }
                });
        return key;
    }

    public String copy(String key) {
        return write(read(key));
    }

    public byte[] read(String key) {
        try {
            var file = path(key);
            if (Files.size(file) > MAX_BYTES) throw unavailable();
            return Files.readAllBytes(file);
        } catch (IOException failure) {
            throw unavailable();
        }
    }

    public void deleteAfterCommit(String key) {
        if (key == null) return;
        if (!TransactionSynchronizationManager.isSynchronizationActive())
            throw new IllegalStateException("Document deletion requires an active transaction.");
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        delete(key);
                    }
                });
    }

    private void delete(String key) {
        if (key != null)
            try {
                Files.deleteIfExists(path(key));
            } catch (IOException failure) {
                LOG.warn("An unused training document could not be removed.");
            }
    }

    private Path path(String key) {
        if (key == null || !key.matches("[0-9a-f-]{36}\\.pdf")) throw unavailable();
        var path = directory.resolve(key).normalize();
        if (!path.getParent().equals(directory)) throw unavailable();
        return path;
    }

    private TrainingFailure unavailable() {
        return new TrainingFailure(
                503,
                "DOCUMENT_UNAVAILABLE",
                "The training document is unavailable. Please try again later.");
    }

    public static String filename(String filename) {
        if (filename == null
                || !filename.toLowerCase(Locale.ROOT).endsWith(".pdf")
                || filename.length() > 200
                || filename.chars().anyMatch(c -> c < 32 || c == 127)
                || filename.contains("/")
                || filename.contains("\\")) throw invalid();
        return filename;
    }

    private static TrainingFailure invalid() {
        return new TrainingFailure(
                400,
                "INVALID_PDF",
                "Upload a static, unencrypted PDF document of at most 10 MB and 100 pages without forms, scripts, attachments or actions.");
    }

    private void validate(byte[] bytes) {
        if (bytes == null
                || bytes.length < 8
                || bytes.length > MAX_BYTES
                || !new String(bytes, 0, 5, java.nio.charset.StandardCharsets.US_ASCII)
                        .equals("%PDF-")) throw invalid();
        try (var document = Loader.loadPDF(bytes)) {
            if (document.isEncrypted()
                    || document.getNumberOfPages() < 1
                    || document.getNumberOfPages() > 100) throw invalid();
            var seen = Collections.newSetFromMap(new IdentityHashMap<COSBase, Boolean>());
            var queue = new ArrayDeque<COSBase>();
            queue.add(document.getDocumentCatalog().getCOSObject());
            var forbidden =
                    Set.of(
                            "JavaScript",
                            "JS",
                            "Launch",
                            "EmbeddedFiles",
                            "EmbeddedFile",
                            "OpenAction",
                            "AA",
                            "AcroForm",
                            "XFA",
                            "RichMedia",
                            "A",
                            "EF",
                            "Collection");
            while (!queue.isEmpty()) {
                COSBase value = queue.removeFirst();
                if (!seen.add(value)) continue;
                if (seen.size() > 100000) throw invalid();
                if (value instanceof COSObject object) {
                    if (object.getObject() != null) queue.add(object.getObject());
                } else if (value instanceof COSDictionary dictionary) {
                    for (var key : dictionary.keySet()) {
                        if (forbidden.contains(key.getName())) throw invalid();
                        var child = dictionary.getDictionaryObject(key);
                        if (child != null) queue.add(child);
                    }
                } else if (value instanceof COSArray array)
                    for (var child : array) if (child != null) queue.add(child);
            }
        } catch (IOException | IllegalArgumentException failure) {
            throw invalid();
        }
    }
}
