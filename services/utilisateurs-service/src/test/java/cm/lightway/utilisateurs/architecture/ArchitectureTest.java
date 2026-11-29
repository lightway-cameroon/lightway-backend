package cm.lightway.utilisateurs.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "cm.lightway.utilisateurs", importOptions = ImportOption.DoNotIncludeTests.class)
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
    static final ArchRule user_application_is_isolated = noClasses()
            .that().resideInAPackage("cm.lightway.utilisateurs.user.application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "cm.lightway.utilisateurs.consent..",
                    "cm.lightway.utilisateurs.audit..");

    @ArchTest
    static final ArchRule consent_core_is_isolated = noClasses()
            .that().resideInAnyPackage(
                    "cm.lightway.utilisateurs.consent.domain..",
                    "cm.lightway.utilisateurs.consent.application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "cm.lightway.utilisateurs.user..",
                    "cm.lightway.utilisateurs.audit..");

    @ArchTest
    static final ArchRule audit_core_is_isolated = noClasses()
            .that().resideInAnyPackage(
                    "cm.lightway.utilisateurs.audit.domain..",
                    "cm.lightway.utilisateurs.audit.application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "cm.lightway.utilisateurs.user..",
                    "cm.lightway.utilisateurs.consent..");
}
