package edu.hcmute.brewskill.training.domain;

import static edu.hcmute.brewskill.training.domain.TrainingValidation.invalid;
import static edu.hcmute.brewskill.training.dto.LearningResources.*;

import edu.hcmute.brewskill.training.service.TrainingFailure;
import java.text.Normalizer;
import java.util.*;
import java.util.function.Consumer;

public final class LearningResourceValidation {
    private LearningResourceValidation() {}

    public static Metadata metadata(Metadata data) {
        if (data == null) throw invalid("Resource details are required.");
        var ids = bounded(data.skillIds(), 1, 30, "competency skills");
        ids.forEach(TrainingValidation::positive);
        if (new HashSet<>(ids).size() != ids.size())
            throw invalid("Select unique competency skills.");
        return new Metadata(
                text(data.name(), 160, "Resource name"),
                text(data.description(), 4000, "Description"),
                text(data.category(), 80, "Category"),
                ids.stream().sorted().toList());
    }

    public static void content(Content content, Consumer<Citation> verify) {
        if (content == null) throw invalid("Lesson, video and question content is required.");
        for (Lesson lesson : bounded(content.lessons(), 1, 12, "lessons")) {
            text(lesson.title(), 120, "Lesson title");
            text(lesson.text(), 3600, "Lesson text");
            sources(lesson.sources(), verify);
        }
        for (Slide slide : bounded(content.slides(), 2, 12, "slides")) {
            text(slide.title(), 85, "Slide title");
            bounded(slide.points(), 1, 4, "slide points")
                    .forEach(point -> text(point, 90, "Slide point"));
            text(slide.narration(), 380, "Slide narration");
            sources(slide.sources(), verify);
        }
        var prompts = new HashSet<String>();
        for (Question question : bounded(content.questions(), 2, 120, "questions")) {
            if (!prompts.add(normalized(text(question.prompt(), 500, "Question"))))
                throw invalid("The question bank contains duplicate questions.");
            text(question.topic(), 80, "Question topic");
            text(question.explanation(), 800, "Answer explanation");
            if (question.difficulty() == null) throw invalid("Select a question difficulty.");
            var options = bounded(question.options(), 2, 6, "answer options");
            if (options.stream()
                                    .map(option -> normalized(text(option, 240, "Answer option")))
                                    .distinct()
                                    .count()
                            != options.size()
                    || question.correctOption() < 0
                    || question.correctOption() >= options.size())
                throw invalid("Use distinct answer options and select the correct one.");
            sources(question.sources(), verify);
        }
        if (content.tutorial() != null) tutorial(content.tutorial(), verify);
    }

    public static void tutorial(Tutorial tutorial, Consumer<Citation> verify) {
        bounded(tutorial.objectives(), 1, 6, "objectives")
                .forEach(value -> text(value, 200, "Objective"));
        bounded(tutorial.equipment(), 1, 12, "equipment items")
                .forEach(value -> text(value, 100, "Equipment"));
        bounded(tutorial.practice(), 1, 10, "practice steps")
                .forEach(value -> text(value, 220, "Practice step"));
        for (Scene scene : bounded(tutorial.scenes(), 2, 10, "instructional scenes")) {
            text(scene.title(), 85, "Scene title");
            text(scene.action(), 200, "Action");
            text(scene.narration(), 620, "Scene narration");
            text(scene.quality(), 150, "Measurement or quality check");
            text(scene.mediaRequirement(), 240, "Demonstration required");
            optional(scene.safety(), 180, "Safety note");
            optional(scene.mistake(), 180, "Common mistake");
            optional(scene.correction(), 240, "Correction");
            if (hasText(scene.mistake()) != hasText(scene.correction())
                    || scene.comparison() != null && !hasText(scene.correction()))
                throw invalid("Include a mistake and its correction together.");
            sources(scene.sources(), verify);
            EspressoAnimationPlan.validate(scene);
        }
    }

    private static void optional(String input, int limit, String label) {
        if (hasText(input)) text(input, limit, label);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static void sources(List<Citation> sources, Consumer<Citation> verify) {
        for (Citation citation : bounded(sources, 1, 4, "source references")) {
            if (citation.page() < 1
                    || text(citation.quote(), 360, "Source quotation").length() < 12)
                throw invalid("Provide a source page and a quotation of at least 12 characters.");
            verify.accept(citation);
        }
    }

    public static String normalized(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFKC)
                .strip()
                .replaceAll("(?U)\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }

    public static String text(String input, int limit, String label) {
        String value = input == null ? "" : input.strip();
        if (value.isEmpty()
                || value.length() > limit
                || value.codePoints()
                        .anyMatch(
                                c ->
                                        Character.isISOControl(c)
                                                && c != '\n'
                                                && c != '\r'
                                                && c != '\t'))
            throw invalid(label + " must contain valid text of at most " + limit + " characters.");
        return value;
    }

    public static String comments(String input, boolean required) {
        if (!required && (input == null || input.isBlank())) return "";
        return text(input, 2000, "Review reason");
    }

    private static <T> List<T> bounded(List<T> values, int minimum, int maximum, String label) {
        if (values == null
                || values.size() < minimum
                || values.size() > maximum
                || values.stream().anyMatch(Objects::isNull))
            throw invalid("Provide " + minimum + "–" + maximum + " valid " + label + ".");
        return values;
    }

    public static void expect(Integer requested, int current) {
        if (requested == null || requested < 1) throw invalid("A positive version is required.");
        if (requested != current)
            throw conflict("The item has changed. Reload it before continuing.");
    }

    public static TrainingFailure conflict(String message) {
        return new TrainingFailure(409, "LEARNING_CONFLICT", message);
    }

    public static TrainingFailure missing() {
        return new TrainingFailure(
                404, "LEARNING_NOT_FOUND", "The learning resource is unavailable.");
    }
}
