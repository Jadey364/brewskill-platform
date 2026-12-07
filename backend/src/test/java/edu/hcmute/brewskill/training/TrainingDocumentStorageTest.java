package edu.hcmute.brewskill.training;

import static org.assertj.core.api.Assertions.*;

import edu.hcmute.brewskill.training.service.TrainingFailure;
import edu.hcmute.brewskill.training.storage.PrivateTrainingDocuments;
import java.io.*;
import java.nio.file.*;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.interactive.action.PDActionJavaScript;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.transaction.support.*;

class TrainingDocumentStorageTest {
    @TempDir Path directory;

    byte[] pdf(boolean active) throws Exception {
        try (var document = new PDDocument();
                var out = new ByteArrayOutputStream()) {
            document.addPage(new PDPage());
            if (active)
                document.getDocumentCatalog()
                        .setOpenAction(new PDActionJavaScript("app.alert('no')"));
            document.save(out);
            return out.toByteArray();
        }
    }

    @Test
    void validatesActualPdfAndRejectsActiveContentAndSpoofedDocuments() throws Exception {
        var store = new PrivateTrainingDocuments(directory.toString());
        TransactionSynchronizationManager.initSynchronization();
        try {
            var bytes = pdf(false);
            String key = store.store(bytes);
            assertThat(store.read(key)).isEqualTo(bytes);
            assertThat(key).endsWith(".pdf");
            byte[] active = pdf(true);
            assertThatThrownBy(() -> store.store(active)).isInstanceOf(TrainingFailure.class);
            assertThatThrownBy(() -> store.store("%PDF-not-a-document".getBytes()))
                    .isInstanceOf(TrainingFailure.class);
            assertThatThrownBy(() -> store.store(new byte[PrivateTrainingDocuments.MAX_BYTES + 1]))
                    .isInstanceOf(TrainingFailure.class);
        } finally {
            for (var sync : TransactionSynchronizationManager.getSynchronizations())
                sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
            TransactionSynchronizationManager.clearSynchronization();
        }
        try (var files = Files.list(directory)) {
            assertThat(files.count()).isZero();
        }
    }

    @Test
    void documentCopiesHaveIndependentPrivateOwnership() throws Exception {
        var store = new PrivateTrainingDocuments(directory.toString());
        TransactionSynchronizationManager.initSynchronization();
        try {
            String first = store.store(pdf(false)), second = store.copy(first);
            assertThat(first).isNotEqualTo(second);
            assertThat(store.read(first)).isEqualTo(store.read(second));
            store.deleteAfterCommit(first);
            for (var sync : TransactionSynchronizationManager.getSynchronizations())
                sync.afterCommit();
            assertThat(store.read(second)).isNotEmpty();
            assertThatThrownBy(() -> store.read(first)).isInstanceOf(TrainingFailure.class);
        } finally {
            for (var sync : TransactionSynchronizationManager.getSynchronizations())
                sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void filenamesAndPrivateKeysCannotEscapeStorage() {
        for (String name :
                new String[] {
                    "../theory.pdf", "C:\\theory.pdf", "theory.pdf\r\nInjected: yes", "theory.html"
                })
            assertThatThrownBy(() -> PrivateTrainingDocuments.filename(name))
                    .isInstanceOf(TrainingFailure.class);
        var store = new PrivateTrainingDocuments(directory.toString());
        assertThatThrownBy(() -> store.read("../private.pem")).isInstanceOf(TrainingFailure.class);
    }
}
