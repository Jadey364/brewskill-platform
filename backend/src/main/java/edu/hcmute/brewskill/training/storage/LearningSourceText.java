package edu.hcmute.brewskill.training.storage;

import static edu.hcmute.brewskill.training.domain.TrainingValidation.invalid;

import edu.hcmute.brewskill.training.domain.LearningResourceValidation;
import edu.hcmute.brewskill.training.dto.LearningResources.Citation;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;

public record LearningSourceText(List<String> pages) {
    private static final int MAX_TEXT = 90_000;

    public LearningSourceText {
        pages = List.copyOf(pages);
    }

    public static LearningSourceText extract(byte[] pdf) {
        try (var document = Loader.loadPDF(pdf)) {
            var stripper = new PDFTextStripper();
            var pages = new ArrayList<String>();
            var output = new BoundedText();
            for (int page = 1; page <= document.getNumberOfPages(); page++) {
                stripper.setStartPage(page);
                stripper.setEndPage(page);
                stripper.writeText(document, output);
                pages.add(output.take());
            }
            if (pages.stream().allMatch(String::isEmpty))
                throw invalid(
                        "The PDF needs selectable text. Upload a text-based or OCR-processed PDF.");
            return new LearningSourceText(pages);
        } catch (IOException error) {
            throw invalid("The PDF text could not be read or exceeds 90,000 characters.");
        }
    }

    public void verify(Citation citation) {
        if (citation.page() < 1
                || citation.page() > pages.size()
                || !LearningResourceValidation.normalized(pages.get(citation.page() - 1))
                        .contains(LearningResourceValidation.normalized(citation.quote())))
            throw invalid("A source quotation does not match its PDF page.");
    }

    private static final class BoundedText extends Writer {
        private final StringBuilder text = new StringBuilder();
        private int size;

        @Override
        public void write(char[] buffer, int offset, int length) throws IOException {
            if (length > MAX_TEXT - size) throw new IOException("PDF text limit exceeded.");
            size += length;
            text.append(buffer, offset, length);
        }

        String take() {
            String value = text.toString().strip();
            text.setLength(0);
            return value;
        }

        @Override
        public void flush() {}

        @Override
        public void close() {}
    }
}
