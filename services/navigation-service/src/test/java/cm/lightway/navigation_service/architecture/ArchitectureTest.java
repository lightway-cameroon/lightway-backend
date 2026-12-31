package cm.lightway.navigation_service.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = {
        "cm.lightway.navigation_service.roadnetwork",
        "cm.lightway.navigation_service.shared",
        "cm.lightway.navigation_service.scoring"
}, importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule domain_is_free_of_frameworks = classes()
            .that().resideInAPackage("..domain..")
            .should().onlyDependOnClassesThat().resideInAnyPackage("..domain..", "java..");

    @ArchTest
    static final ArchRule application_does_not_depend_on_infrastructure_or_spring = classes()
            .that().resideInAPackage("..application..")
            .should().onlyDependOnClassesThat().resideInAnyPackage("..application..", "..domain..", "java..");

    @ArchTest
    static final ArchRule domain_does_not_depend_on_outer_layers = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("..application..", "..infrastructure..");

    @ArchTest
    static final ArchRule shared_does_not_depend_on_modules = noClasses()
            .that().resideInAPackage("cm.lightway.navigation_service.shared..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "cm.lightway.navigation_service.roadnetwork..",
                    "cm.lightway.navigation_service.trip..",
                    "cm.lightway.navigation_service.scoring..");

    @ArchTest
    static final ArchRule scoring_does_not_depend_on_trip_internals = noClasses()
            .that().resideInAPackage("cm.lightway.navigation_service.scoring.domain..")
            .or().resideInAPackage("cm.lightway.navigation_service.scoring.application..")
            .should().dependOnClassesThat().resideInAnyPackage("cm.lightway.navigation_service.trip..");
}
