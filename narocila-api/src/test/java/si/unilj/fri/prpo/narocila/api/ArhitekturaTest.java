package si.unilj.fri.prpo.narocila.api;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "si.unilj.fri.prpo.narocila", importOptions = ImportOption.DoNotIncludeTests.class)
class ArhitekturaTest {

    @ArchTest
    static final ArchRule sloji = layeredArchitecture()
            .consideringAllDependencies()
            .layer("API").definedBy("..api..")
            .layer("Storitve").definedBy("..services..")
            .layer("Persistenca").definedBy("..persistence..")
            .whereLayer("API").mayNotBeAccessedByAnyLayer()
            .whereLayer("Storitve").mayOnlyBeAccessedByLayers("API")
            .whereLayer("Persistenca").mayOnlyBeAccessedByLayers("Storitve");

    @ArchTest
    static final ArchRule storitveNePoznajoHttp = noClasses()
            .that().resideInAPackage("..services..")
            .should().dependOnClassesThat().resideInAPackage("jakarta.ws.rs..");

    @ArchTest
    static final ArchRule apiNePoznaJpa = noClasses()
            .that().resideInAPackage("..api..")
            .should().dependOnClassesThat().resideInAPackage("jakarta.persistence..");
}