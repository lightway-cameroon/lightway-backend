package cm.lightway.auth.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "cm.lightway.auth", importOptions = ImportOption.DoNotIncludeTests.class)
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
    static final ArchRule account_core_is_isolated = noClasses()
            .that().resideInAPackage("cm.lightway.auth.account.domain..")
            .or().resideInAPackage("cm.lightway.auth.account.application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "cm.lightway.auth.session..",
                    "cm.lightway.auth.passwordreset..");

    @ArchTest
    static final ArchRule session_core_is_isolated = noClasses()
            .that().resideInAPackage("cm.lightway.auth.session.domain..")
            .or().resideInAPackage("cm.lightway.auth.session.application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "cm.lightway.auth.account..",
                    "cm.lightway.auth.passwordreset..");

    @ArchTest
    static final ArchRule passwordreset_core_is_isolated = noClasses()
            .that().resideInAPackage("cm.lightway.auth.passwordreset.domain..")
            .or().resideInAPackage("cm.lightway.auth.passwordreset.application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "cm.lightway.auth.account..",
                    "cm.lightway.auth.session..");
}
