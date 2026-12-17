package edu.hcmute.brewskill.training;

import static edu.hcmute.brewskill.training.dto.LearningResources.*;
import static org.assertj.core.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.hcmute.brewskill.training.domain.LearningQuiz;
import edu.hcmute.brewskill.training.service.TrainingFailure;
import java.util.*;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class LearningQuizTest {
    private final List<Question> bank =
            List.of(
                    question("Temperature", "Extraction", Difficulty.EASY),
                    question("Grind", "Extraction", Difficulty.EASY),
                    question("Ratio", "Extraction", Difficulty.HARD),
                    question("Water", "Preparation", Difficulty.HARD),
                    question("Tools", "Preparation", Difficulty.HARD),
                    question("Station", "Preparation", Difficulty.EASY));

    @Test
    void meetsCrossedQuotasAndChangesQuestionSetsAcrossRepeatedPractice() {
        var content =
                content(
                        new QuizRules(
                                3,
                                Map.of("Extraction", 2, "Preparation", 1),
                                Map.of(Difficulty.EASY, 1, Difficulty.HARD, 2)));
        LearningQuiz.validate(content);
        Set<Integer> previous = Set.of();
        for (int iteration = 0; iteration < 40; iteration++) {
            var selected =
                    LearningQuiz.select(
                            content,
                            previous,
                            Set.of(0, 1, 2, 3, 4, 5),
                            Set.of("extraction"),
                            new Random(iteration));
            var indexes =
                    selected.stream().map(SelectedQuestion::question).collect(Collectors.toSet());
            assertThat(indexes).hasSize(3).isNotEqualTo(previous);
            assertThat(indexes.stream().map(bank::get).filter(q -> q.topic().equals("Extraction")))
                    .hasSize(2);
            assertThat(
                            indexes.stream()
                                    .map(bank::get)
                                    .filter(q -> q.difficulty() == Difficulty.HARD))
                    .hasSize(2);
            previous = indexes;
        }
    }

    @Test
    void rejectsImpossibleAndSingleSetRulesAndPrioritizesUnseenThenWeakTopics() {
        var impossible =
                content(new QuizRules(3, Map.of("Extraction", 3), Map.of(Difficulty.HARD, 3)));
        var single = content(new QuizRules(3, Map.of("Extraction", 3), Map.of()));
        assertThatThrownBy(() -> LearningQuiz.validate(impossible))
                .isInstanceOf(TrainingFailure.class);
        assertThatThrownBy(() -> LearningQuiz.validate(single)).isInstanceOf(TrainingFailure.class);
        var chosen =
                LearningQuiz.select(
                        content(new QuizRules(1, Map.of(), Map.of())),
                        Set.of(),
                        Set.of(0, 1),
                        Set.of("extraction"),
                        new Random(4));
        assertThat(chosen).extracting(SelectedQuestion::question).containsExactly(2);
    }

    @Test
    void publicProjectionHidesAnswersAndGradesDisplayedOptionPositions() throws Exception {
        var content = content(new QuizRules(1, Map.of(), Map.of()));
        var selected = List.of(new SelectedQuestion(0, List.of(1, 0)));
        String before =
                new ObjectMapper()
                        .writeValueAsString(LearningQuiz.publicQuestions(content, selected));
        assertThat(before)
                .doesNotContain("correctOption", "explanation", "sources", "correctChoice");
        assertThat(LearningQuiz.explain(content, selected, List.of(1)).get(0).correct()).isTrue();
        assertThat(LearningQuiz.explain(content, selected, List.of(0)).get(0).correct()).isFalse();
        assertThatThrownBy(() -> LearningQuiz.explain(content, selected, List.of(2)))
                .isInstanceOf(TrainingFailure.class);
    }

    private Content content(QuizRules rules) {
        return new Content(List.of(), List.of(), bank, rules);
    }

    private static Question question(String prompt, String topic, Difficulty difficulty) {
        return new Question(
                prompt,
                topic,
                difficulty,
                List.of("First", "Second"),
                0,
                "An explanation",
                List.of());
    }
}
