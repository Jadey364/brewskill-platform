package edu.hcmute.brewskill.training.domain;

import static edu.hcmute.brewskill.training.domain.LearningResourceValidation.normalized;
import static edu.hcmute.brewskill.training.domain.TrainingValidation.invalid;
import static edu.hcmute.brewskill.training.dto.LearningResources.*;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

public final class LearningQuiz {
    private static final int COVERAGE_REWARD = 10_000;
    private static final Pattern POSITIONAL =
            Pattern.compile(
                    "\\b(?:above|below|preceding|following options?|first option|last option|[a-f] (?:and|or) [a-f])\\b");

    private LearningQuiz() {}

    public static void validate(Content content) {
        var plan = new Plan(content);
        var first = plan.pick(plan.indexes(), -1);
        if (first.isEmpty() || plan.different(plan.indexes(), new HashSet<>(first)).isEmpty())
            throw invalid(
                    "The quiz rules need at least two distinct sets. Add approved questions or reduce the question count or coverage constraints.");
    }

    public static List<SelectedQuestion> select(
            Content content,
            Set<Integer> previous,
            Set<Integer> seen,
            Set<String> weakTopics,
            Random random) {
        var plan = new Plan(content);
        var ordered = plan.indexes();
        Collections.shuffle(ordered, random);
        ordered.sort(
                Comparator.<Integer, Boolean>comparing(seen::contains)
                        .thenComparing(
                                index ->
                                        !weakTopics.contains(
                                                normalized(plan.questions.get(index).topic()))));
        var choice = plan.pick(ordered, -1);
        if (new HashSet<>(choice).equals(previous)) choice = plan.different(ordered, previous);
        if (choice.isEmpty()) throw invalid("The approved bank cannot satisfy its quiz rules.");
        Collections.shuffle(choice, random);
        return choice.stream()
                .map(
                        index -> {
                            Question question = plan.questions.get(index);
                            var options =
                                    new ArrayList<>(
                                            IntStream.range(0, question.options().size())
                                                    .boxed()
                                                    .toList());
                            if (!POSITIONAL.matcher(normalized(question.prompt())).find()
                                    && question.options().stream()
                                            .map(LearningResourceValidation::normalized)
                                            .noneMatch(text -> POSITIONAL.matcher(text).find()))
                                Collections.shuffle(options, random);
                            return new SelectedQuestion(index, List.copyOf(options));
                        })
                .toList();
    }

    public static List<PracticeQuestion> publicQuestions(
            Content content, List<SelectedQuestion> selection) {
        return selection.stream()
                .map(
                        selected -> {
                            Question question = content.questions().get(selected.question());
                            return new PracticeQuestion(
                                    question.prompt(),
                                    question.topic(),
                                    question.difficulty(),
                                    options(question, selected));
                        })
                .toList();
    }

    public static List<Explanation> explain(
            Content content, List<SelectedQuestion> selection, List<Integer> answers) {
        if (answers == null || answers.size() != selection.size())
            throw invalid("Answer every question before submitting.");
        return IntStream.range(0, selection.size())
                .mapToObj(
                        i -> {
                            var selected = selection.get(i);
                            var question = content.questions().get(selected.question());
                            Integer choice = answers.get(i);
                            if (choice == null
                                    || choice < 0
                                    || choice >= selected.optionOrder().size())
                                throw invalid("Select a valid answer for every question.");
                            int correct = selected.optionOrder().indexOf(question.correctOption());
                            return new Explanation(
                                    question.prompt(),
                                    question.topic(),
                                    options(question, selected),
                                    choice,
                                    correct,
                                    choice == correct,
                                    question.explanation(),
                                    question.sources());
                        })
                .toList();
    }

    private static List<String> options(Question question, SelectedQuestion selected) {
        return selected.optionOrder().stream().map(question.options()::get).toList();
    }

    private static final class Plan {
        private final List<Question> questions;
        private final QuizRules rules;
        private final Map<String, Integer> nodes = new LinkedHashMap<>();
        private final Map<String, Integer> minimums = new HashMap<>();
        private final int minimumTotal;

        Plan(Content content) {
            this.questions = content.questions();
            this.rules = content.quizRules();
            if (rules == null
                    || rules.count() < 1
                    || rules.count() > 30
                    || rules.count() >= questions.size()
                    || rules.topicMinimums() == null
                    || rules.difficultyCounts() == null)
                throw invalid("Set 1–30 questions per attempt and supply a larger question bank.");
            for (Question question : questions)
                nodes.computeIfAbsent(normalized(question.topic()), key -> nodes.size() + 1);
            rules.topicMinimums()
                    .forEach(
                            (key, value) -> {
                                if (key == null
                                        || !nodes.containsKey(normalized(key))
                                        || value == null
                                        || value < 1
                                        || value > rules.count()
                                        || minimums.putIfAbsent(normalized(key), value) != null)
                                    throw invalid(
                                            "Topic minimums must refer to distinct topics in the question bank.");
                            });
            minimumTotal = minimums.values().stream().mapToInt(Integer::intValue).sum();
            var distribution = rules.difficultyCounts();
            if (minimumTotal > rules.count()
                    || distribution.values().stream()
                            .anyMatch(value -> value == null || value < 0 || value > rules.count())
                    || !distribution.isEmpty()
                            && distribution.values().stream().mapToInt(Integer::intValue).sum()
                                    != rules.count())
                throw invalid(
                        "The topic minimums and difficulty counts must fit the question count.");
        }

        ArrayList<Integer> indexes() {
            return new ArrayList<>(IntStream.range(0, questions.size()).boxed().toList());
        }

        List<Integer> different(List<Integer> ordered, Set<Integer> previous) {
            for (int position = ordered.size() - 1; position >= 0; position--) {
                int ignored = ordered.get(position);
                if (!previous.contains(ignored)) continue;
                var other = pick(ordered, ignored);
                if (!other.isEmpty()) return other;
            }
            return List.of();
        }

        List<Integer> pick(List<Integer> ordered, int excluded) {
            int difficultyStart = nodes.size() + 1;
            int end = difficultyStart + Difficulty.values().length;
            var network = new Network(end + 1);
            var mandatory = new ArrayList<Edge>();
            nodes.forEach(
                    (topic, node) -> {
                        int minimum = minimums.getOrDefault(topic, 0);
                        if (minimum > 0)
                            mandatory.add(network.connect(0, node, minimum, -COVERAGE_REWARD));
                        network.connect(0, node, rules.count() - minimum, 0);
                    });
            for (Difficulty difficulty : Difficulty.values()) {
                int capacity =
                        rules.difficultyCounts().isEmpty()
                                ? rules.count()
                                : rules.difficultyCounts().getOrDefault(difficulty, 0);
                network.connect(difficultyStart + difficulty.ordinal(), end, capacity, 0);
            }
            var candidates = new LinkedHashMap<Integer, Edge>();
            for (int rank = 0; rank < ordered.size(); rank++) {
                int index = ordered.get(rank);
                if (index == excluded) continue;
                Question q = questions.get(index);
                candidates.put(
                        index,
                        network.connect(
                                nodes.get(normalized(q.topic())),
                                difficultyStart + q.difficulty().ordinal(),
                                1,
                                rank));
            }
            for (int count = 0; count < rules.count(); count++) {
                if (!network.augment(end)) return List.of();
            }
            if (mandatory.stream().anyMatch(edge -> edge.remaining != 0)) return List.of();
            var chosen = new ArrayList<Integer>();
            candidates.forEach(
                    (index, edge) -> {
                        if (edge.remaining == 0) chosen.add(index);
                    });
            return chosen;
        }
    }

    private static final class Edge {
        final int source;
        final int target;
        final int cost;
        int remaining;
        Edge reverse;

        Edge(int source, int target, int remaining, int cost) {
            this.source = source;
            this.target = target;
            this.remaining = remaining;
            this.cost = cost;
        }
    }

    /** Small min-cost flow: topic quotas on the left, difficulty quotas on the right. */
    private static final class Network {
        private final List<List<Edge>> graph;

        Network(int nodes) {
            graph =
                    IntStream.range(0, nodes)
                            .<List<Edge>>mapToObj(ignored -> new ArrayList<>())
                            .toList();
        }

        Edge connect(int source, int target, int capacity, int cost) {
            var forward = new Edge(source, target, capacity, cost);
            var reverse = new Edge(target, source, 0, -cost);
            forward.reverse = reverse;
            reverse.reverse = forward;
            graph.get(source).add(forward);
            graph.get(target).add(reverse);
            return forward;
        }

        boolean augment(int end) {
            var distance = new int[graph.size()];
            Arrays.fill(distance, Integer.MAX_VALUE);
            var path = new Edge[graph.size()];
            var queued = new boolean[graph.size()];
            var queue = new ArrayDeque<Integer>();
            distance[0] = 0;
            queue.add(0);
            while (!queue.isEmpty()) {
                int source = queue.removeFirst();
                queued[source] = false;
                for (Edge edge : graph.get(source)) {
                    int next = distance[source] + edge.cost;
                    if (edge.remaining == 0 || next >= distance[edge.target]) continue;
                    distance[edge.target] = next;
                    path[edge.target] = edge;
                    if (!queued[edge.target]) {
                        queued[edge.target] = true;
                        queue.addLast(edge.target);
                    }
                }
            }
            if (path[end] == null) return false;
            for (int node = end; node != 0; node = path[node].source) {
                path[node].remaining--;
                path[node].reverse.remaining++;
            }
            return true;
        }
    }
}
