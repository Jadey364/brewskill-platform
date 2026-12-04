package edu.hcmute.brewskill.training;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.*;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
        packages = "edu.hcmute.brewskill",
        importOptions = ImportOption.DoNotIncludeTests.class)
class TrainingArchitectureTest {
    @ArchTest
    static final ArchRule trainingDoesNotAccessProviderPersistence =
            noClasses()
                    .that()
                    .resideInAPackage("..training..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "..identity.dao..",
                            "..identity.entity..",
                            "..identity.service.impl..",
                            "..competency.dao..",
                            "..competency.entity..",
                            "..competency.service.impl..");

    @ArchTest
    static final ArchRule trainingDoesNotDependOnDownstreamImplementations =
            noClasses()
                    .that()
                    .resideInAPackage("..training..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "..practice..",
                            "..assessment..",
                            "..analytics..",
                            "..recommendation..",
                            "..certification..");
}
