package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.dto.LearningResources.Motion;

import java.util.List;
import java.util.Locale;

record AnimationTiming(long start, long end) {
    record Cue(String text, long start, long end) {}

    static AnimationTiming forNarration(Motion motion, List<Cue> cues) {
        String actionWords =
                switch (motion) {
                    case WIPE -> "wipe";
                    case ADD_GROUNDS -> "grind|collect";
                    case DISTRIBUTE -> "spread|distribut";
                    case PRESS -> "tamp|press";
                    case ADJUST_GRIND -> "adjust|setting|variable";
                    case DISCARD_PUCK -> "discard|puck";
                    default -> "";
                };
        if (!actionWords.isEmpty()) {
            String[] words = actionWords.split("\\|");
            for (Cue cue : cues) {
                String text = cue.text().toLowerCase(Locale.ROOT);
                for (String word : words) {
                    if (text.contains(word)) return new AnimationTiming(cue.start(), cue.end());
                }
            }
        }
        if (cues.isEmpty()) return new AnimationTiming(0, 1);
        return new AnimationTiming(cues.get(0).start(), cues.get(cues.size() - 1).end());
    }

    double progress(long sample) {
        return Math.max(0, Math.min(1, (sample - start) / (double) Math.max(1, end - start)));
    }
}
