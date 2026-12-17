package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.domain.TrainingValidation.invalid;
import static edu.hcmute.brewskill.training.dto.LearningResources.*;

import edu.hcmute.brewskill.training.dao.PracticalMediaStore;
import edu.hcmute.brewskill.training.domain.EspressoAnimationPlan;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

@Component
class PracticalStoryboards {
    private final PracticalMediaStore media;

    PracticalStoryboards(PracticalMediaStore media) {
        this.media = media;
    }

    record SceneMedia(
            Scene scene,
            PracticalMedia demonstration,
            PracticalMedia comparison,
            PracticalMedia visual) {}

    List<PracticalMedia> candidates(Metadata info) {
        return media.candidates(info.skillIds());
    }

    List<SceneMedia> resolve(Tutorial tutorial, List<Long> skills) {
        var scenes = new ArrayList<SceneMedia>();
        for (Scene scene : tutorial.scenes())
            scenes.add(
                    new SceneMedia(
                            scene,
                            verify(scene.demonstration(), skills, "VIDEO", "CORRECT"),
                            verify(scene.comparison(), skills, "VIDEO", "MISTAKE"),
                            verify(scene.visual(), skills, "IMAGE", "REFERENCE")));
        return List.copyOf(scenes);
    }

    private PracticalMedia verify(UUID id, List<Long> skills, String kind, String classification) {
        if (id == null) return null;
        return media.find(id)
                .filter(
                        asset ->
                                asset.status().equals("APPROVED")
                                        && skills.contains(asset.details().skillId())
                                        && asset.kind().equals(kind)
                                        && asset.details().classification().equals(classification))
                .orElseThrow(
                        () ->
                                invalid(
                                        "Assign an approved, skill-matched asset of the required type."));
    }

    static boolean complete(List<SceneMedia> scenes) {
        return scenes.stream()
                .allMatch(
                        scene ->
                                scene.demonstration() != null || scene.scene().animation() != null);
    }

    static void requireOffered(Tutorial tutorial, List<PracticalMedia> proposed) {
        if (tutorial == null)
            throw invalid("Practical generation did not return a tutorial storyboard.");
        if (proposed == null)
            throw invalid("The practical media catalogue is unavailable. Retry generation.");
        var offered = proposed.stream().map(PracticalMedia::id).collect(Collectors.toSet());
        for (Scene scene : tutorial.scenes()) {
            for (UUID id : new UUID[] {scene.demonstration(), scene.comparison(), scene.visual()})
                if (id != null && !offered.contains(id))
                    throw invalid(
                            "The generated storyboard selected an asset outside the offered catalogue.");
        }
    }

    TutorialGuide guide(Tutorial tutorial, List<Long> skills) {
        if (tutorial == null) return null;
        var credits =
                resolve(tutorial, skills).stream()
                        .flatMap(
                                scene ->
                                        Stream.of(
                                                scene.demonstration(),
                                                scene.comparison(),
                                                scene.visual()))
                        .filter(Objects::nonNull)
                        .map(PracticalMedia::details)
                        .map(
                                info ->
                                        new MediaCredit(
                                                info.technique(),
                                                info.author(),
                                                info.license(),
                                                info.attribution(),
                                                info.sourceUrl()))
                        .distinct()
                        .toList();
        return new TutorialGuide(
                tutorial.objectives(),
                tutorial.equipment(),
                tutorial.practice(),
                tutorial.scenes().stream()
                        .map(
                                scene ->
                                        new Instruction(
                                                scene.title(),
                                                scene.action(),
                                                EspressoAnimationPlan.narration(scene),
                                                scene.quality(),
                                                scene.safety(),
                                                scene.mistake(),
                                                scene.correction(),
                                                scene.animation() != null))
                        .toList(),
                credits);
    }
}
