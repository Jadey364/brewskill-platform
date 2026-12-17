package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.dto.LearningResources.Citation;
import static edu.hcmute.brewskill.training.dto.LearningResources.Tutorial;

import edu.hcmute.brewskill.training.domain.LearningResourceValidation;
import java.util.List;
import java.util.regex.Pattern;

record EspressoRecipeIllustration(int dose, int yield, int seconds, int recipePage, int timePage) {
    static final EspressoRecipeIllustration NONE = new EspressoRecipeIllustration(0, 0, 0, 0, 0);
    private static final Pattern EXAMPLE_DOSE =
            Pattern.compile(
                    "\\bsample double espresso, use (\\d{1,2}) ?g of dry coffee and aim for (\\d{1,3}) ?g of beverage\\b");
    private static final Pattern EXAMPLE_TIME =
            Pattern.compile(
                    "\\b(?:training target|observation window|window) of (\\d{1,2}) (?:to|–|-) (\\d{1,2}) seconds\\b");
    private static final Pattern DOSE =
            Pattern.compile("\\b(\\d{1,2}) ?(?:g|grams?) (?:of dry coffee|(?:dry )?dose)\\b");
    private static final Pattern YIELD =
            Pattern.compile("\\b(\\d{1,3}) ?(?:g|grams?) of (?:espresso|beverage)\\b");

    static EspressoRecipeIllustration cited(Tutorial tutorial) {
        List<Citation> sources =
                tutorial.scenes().stream().flatMap(scene -> scene.sources().stream()).toList();
        int dose = 0, yield = 0, seconds = 0, recipePage = 0, timePage = 0;
        for (var source : sources) {
            String quote = LearningResourceValidation.normalized(source.quote());
            var recipe = EXAMPLE_DOSE.matcher(quote);
            if (recipePage == 0 && recipe.find()) {
                dose = Integer.parseInt(recipe.group(1));
                yield = Integer.parseInt(recipe.group(2));
                if (dose > 0 && yield > 0) recipePage = source.page();
            }
            if (recipePage == 0) {
                var citedDose = DOSE.matcher(quote);
                var citedYield = YIELD.matcher(quote);
                if (citedDose.find() && citedYield.find()) {
                    int candidateDose = Integer.parseInt(citedDose.group(1));
                    int candidateYield = Integer.parseInt(citedYield.group(1));
                    if (candidateDose > 0 && candidateYield > 0) {
                        dose = candidateDose;
                        yield = candidateYield;
                        recipePage = source.page();
                    }
                }
            }
            var time = EXAMPLE_TIME.matcher(quote);
            if (timePage == 0 && time.find()) {
                seconds = Integer.parseInt(time.group(1));
                if (seconds > 0 && seconds <= Integer.parseInt(time.group(2)))
                    timePage = source.page();
            }
        }
        return new EspressoRecipeIllustration(dose, yield, seconds, recipePage, timePage);
    }
}
