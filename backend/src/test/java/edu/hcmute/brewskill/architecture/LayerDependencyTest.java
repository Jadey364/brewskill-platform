package edu.hcmute.brewskill.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
        packages = "edu.hcmute.brewskill",
        importOptions = ImportOption.DoNotIncludeTests.class)
class LayerDependencyTest {
    @ArchTest
    static final ArchRule controllers_use_facades =
            noClasses()
                    .that()
                    .resideInAPackage("..controller..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "..dao..",
                            "..entity..",
                            "..service.impl..",
                            "java.sql..",
                            "javax.sql..");
}
