package edu.hcmute.brewskill.training.domain;

import static edu.hcmute.brewskill.training.domain.TrainingValidation.invalid;
import static edu.hcmute.brewskill.training.dto.LearningResources.*;
import static edu.hcmute.brewskill.training.dto.LearningResources.Motion.*;
import static edu.hcmute.brewskill.training.dto.LearningResources.Technique.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** The supported props and motions are determined by the technique. */
public final class EspressoAnimationPlan {
    private record Template(List<Motion> order, String objects, List<String> evidence) {}

    private static final Map<Technique, Template> REGISTRY =
            Map.ofEntries(
                    Map.entry(
                            PREPARE,
                            new Template(
                                    List.of(INSPECT, WIPE, CHECK_DRY),
                                    "portafilter, basket, cloth and droplets",
                                    List.of("basket|portafilter", "dry|wipe"))),
                    Map.entry(
                            DOSE_GRIND,
                            new Template(
                                    List.of(SET_SCALE, ADD_GROUNDS, CHECK_DOSE),
                                    "grinder, scale, portafilter and grounds",
                                    List.of("dose|weigh|scale", "grind|coffee"))),
                    Map.entry(
                            DISTRIBUTE_TAMP,
                            new Template(
                                    List.of(DISTRIBUTE, PRESS, CHECK_LEVEL),
                                    "portafilter, grounds, tamper and horizontal reference",
                                    List.of("distribut", "tamp"))),
                    Map.entry(
                            EXTRACT,
                            new Template(
                                    List.of(LOCK, POUR, RECORD_YIELD),
                                    "group head, portafilter, espresso stream, cup and scale",
                                    List.of("extract|flow", "yield|cup|scale"))),
                    Map.entry(
                            TROUBLESHOOT,
                            new Template(
                                    List.of(COMPARE_FLOW, ADJUST_GRIND, RECORD_CHANGE),
                                    "espresso streams, grinder adjustment and record card",
                                    List.of(
                                            "fast|slow|flow|quick|grind|finer|coarser",
                                            "variabl|chang|adjust|record"))),
                    Map.entry(
                            CLEAN_PRACTICE,
                            new Template(
                                    List.of(DISCARD_PUCK, CLEAN, RECORD_PRACTICE),
                                    "portafilter, spent puck, knock box, cloth and practice record",
                                    List.of("puck|clean|rinse", "practice|compare|record"))),
                    Map.entry(
                            STEAM_MILK,
                            new Template(
                                    List.of(PREPARE_PITCHER, AERATE, TEXTURE),
                                    "milk pitcher, steam wand, moving milk and thermometer",
                                    List.of(
                                            "milk",
                                            "pitcher|jug",
                                            "steam|wand",
                                            "aerat|introduce air",
                                            "textur|roll|swirl"))),
                    Map.entry(
                            Technique.CHECK_MICROFOAM,
                            new Template(
                                    List.of(COMPARE_TEXTURE, SWIRL_PITCHER, Motion.CHECK_MICROFOAM),
                                    "milk surface, large bubbles, integrated microfoam and pitcher",
                                    List.of(
                                            "milk|microfoam",
                                            "bubble|foam",
                                            "gloss|smooth|silky",
                                            "swirl|rotat"))),
                    Map.entry(
                            ASSEMBLE_BEVERAGE,
                            new Template(
                                    List.of(MEASURE_INGREDIENTS, POUR_MILK, INSPECT_BEVERAGE),
                                    "scale, espresso cup, milk pitcher and pouring stream",
                                    List.of("espresso", "milk", "pour", "weigh|measure|recipe"))),
                    Map.entry(
                            CLEAN_STEAM_WAND,
                            new Template(
                                    List.of(STOP_STEAM, WIPE_WAND, PURGE_WAND),
                                    "wand, steam control, damp cloth and drain tray",
                                    List.of("wand", "wipe|cloth", "purge", "off|stop|close"))),
                    Map.entry(
                            CLEAN_GRINDER,
                            new Template(
                                    List.of(ISOLATE_GRINDER, BRUSH_GRINDER, CHECK_GRINDER),
                                    "grinder, external grounds tray, switch and brush",
                                    List.of(
                                            "grinder",
                                            "brush",
                                            "tray|chute|external",
                                            "off|unplug|disconnect"))));

    private EspressoAnimationPlan() {}

    public static String instructions() {
        return Arrays.stream(Technique.values())
                .map(
                        technique -> {
                            var template = REGISTRY.get(technique);
                            return technique.name()
                                    + ": "
                                    + template.order().stream()
                                            .map(Enum::name)
                                            .collect(Collectors.joining(" -> "))
                                    + " ("
                                    + template.objects()
                                    + ")";
                        })
                .collect(Collectors.joining("\n"));
    }

    public static void validate(Scene scene) {
        Animation animation = scene.animation();
        if (animation == null) return;
        if (animation.technique() == null || animation.beats() == null)
            throw invalid("Choose a supported simulation technique and its motions.");
        Template template = REGISTRY.get(animation.technique());
        if (animation.beats().size() != template.order().size())
            throw invalid("Include every motion in the simulation sequence.");
        for (int index = 0; index < template.order().size(); index++) {
            Beat beat = animation.beats().get(index);
            if (beat == null
                    || beat.action() != template.order().get(index)
                    || beat.seconds() < 2
                    || beat.seconds() > 12)
                throw invalid("Use the registered motion order with 2–12 seconds per motion.");
            LearningResourceValidation.text(beat.narration(), 200, "Motion narration");
        }
        String evidence =
                LearningResourceValidation.normalized(
                        scene.sources().stream()
                                .map(Citation::quote)
                                .collect(Collectors.joining(" ")));
        for (String group : template.evidence()) {
            if (Arrays.stream(group.split("\\|")).noneMatch(evidence::contains))
                throw invalid(
                        "Cite source passages that support the selected simulation technique.");
        }
    }

    public static String narration(Scene scene) {
        return scene.animation() == null
                ? scene.narration()
                : scene.animation().beats().stream()
                        .map(Beat::narration)
                        .collect(Collectors.joining(" "));
    }
}
