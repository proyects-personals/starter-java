package com.banking.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.Architectures;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * El "linter de arquitectura" del proyecto: valida con tests que el codigo
 * respeta el flujo Controller -> Use Case -> Repository -> Mapper ->
 * Infrastructure Service y las prohibiciones de capas. Si alguien rompe una
 * regla, el build falla.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@AnalyzeClasses(packages = "com.banking", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

  // ===== Flujo obligatorio de capas =====

  /** Ningun controller puede acceder a infrastructure directamente. */
  @ArchTest
  static final ArchRule CONTROLADORES_NO_ACCEDEN_INFRASTRUCTURE =
      noClasses()
          .that()
          .resideInAPackage("..api..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..infrastructure..")
          .because("la capa api no conoce detalles de infraestructura");

  /** Los use cases no acceden a los services de infrastructure directamente. */
  @ArchTest
  static final ArchRule USE_CASES_NO_ACCEDEN_SERVICES =
      noClasses()
          .that()
          .resideInAPackage("..application.use_cases..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..infrastructure.services..", "..infrastructure.persistence..")
          .because("los use cases solo conocen el contrato abstracto del repository");

  /** Los repositories de application SI pueden usar los services abstractos y mappers. */
  @ArchTest
  static final ArchRule REPOSITORIES_USAN_SERVICES_ABSTRACTOS =
      classes()
          .that()
          .resideInAPackage("..application.repositories..")
          .and()
          .haveNameMatching(".*Repository")
          .and()
          .haveNameNotMatching(".*Abstract")
          .should()
          .dependOnClassesThat()
          .haveNameMatching(".*(ServiceAbstract|Mapper)")
          .because("el repository orquesta mappers y services abstractos");

  /** Los repositories NO pueden usar JPA directo ni los services concretos. */
  @ArchTest
  static final ArchRule REPOSITORIES_NO_USAN_JPA_NI_SERVICES_CONCRETOS =
      noClasses()
          .that()
          .resideInAPackage("..application.repositories..")
          .should()
          .dependOnClassesThat()
          .haveNameMatching(".*JpaRepository")
          .orShould()
          .dependOnClassesThat()
          .haveNameMatching("ClientService|AccountService|MovementsService")
          .because("la persistencia tecnica vive solo en infrastructure");

  /** Los mappers no acceden a la base de datos ni a services. */
  @ArchTest
  static final ArchRule MAPPERS_NO_ACCEDEN_PERSISTENCIA =
      noClasses()
          .that()
          .resideInAPackage("..application.mappers..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..infrastructure..", "jakarta.persistence..")
          .because("los mappers solo transforman datos");

  /** Los services concretos no dependen de repositories (sin reglas de negocio). */
  @ArchTest
  static final ArchRule SERVICES_NO_DEPENDEN_DE_REPOSITORIES =
      noClasses()
          .that()
          .resideInAPackage("..infrastructure.services..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..application.repositories..")
          .because("infrastructure no conoce la logica de negocio de application");

  /** El dominio no depende de Spring ni de otras capas. */
  @ArchTest
  static final ArchRule DOMINIO_INDEPENDIENTE =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "org.springframework..",
              "com.banking.api..",
              "com.banking.application..",
              "com.banking.infrastructure..")
          .because("el nucleo del dominio no conoce frameworks ni otras capas");

  /** Los models del dominio son independientes de las entidades JPA (los enums si son compartidos). */
  @ArchTest
  static final ArchRule MODELS_NO_DEPENDEN_DE_ENTIDADES =
      noClasses()
          .that()
          .resideInAPackage("..domain.models..")
          .should()
          .dependOnClassesThat()
          .areAnnotatedWith("jakarta.persistence.Entity")
          .because("los Request/Response Models son independientes de las entidades JPA");

  // ===== Prohibiciones globales =====

  /** Prohibido adapters: no puede existir ningun paquete adapter. */
  @ArchTest
  static final ArchRule PROHIBIDO_ADAPTERS =
      noClasses()
          .should()
          .resideInAPackage("..adapter..")
          .because("la arquitectura usa repositories + services, no adapters");

  /** Prohibido puertos *Port entre capas. */
  @ArchTest
  static final ArchRule PROHIBIDO_PUERTOS =
      noClasses()
          .should()
          .haveNameMatching(".*Port")
          .because("los contratos son las clases abstractas de repositories y services");

  /** Prohibido System.out/System.err en codigo de produccion (currentTimeMillis si esta permitido). */
  @ArchTest
  static final ArchRule PROHIBIDO_SYSTEM_OUT =
      noClasses()
          .should()
          .callMethod(java.lang.System.class, "out")
          .orShould()
          .callMethod(java.lang.System.class, "err")
          .orShould()
          .callMethod(java.lang.System.class, "exit")
          .because("el logging se hace con SLF4J, no con la consola");

  /** Prohibido @Autowired en clases (inyeccion por constructor). */
  @ArchTest
  static final ArchRule INYECCION_POR_CONSTRUCTOR =
      noClasses()
          .should()
          .beAnnotatedWith("org.springframework.beans.factory.annotation.Autowired")
          .because("la inyeccion de dependencias es por constructor");

  /** Los controllers deben terminar en Controller. */
  @ArchTest
  static final ArchRule CONTROLADORES_CON_NOMBRE_ESTANDAR =
      classes()
          .that()
          .areAnnotatedWith("org.springframework.web.bind.annotation.RestController")
          .should()
          .haveNameMatching(".*Controller")
          .because("convencion de nombres de la capa api");

  /** Los use cases deben vivir en application.use_cases. */
  @ArchTest
  static final ArchRule USE_CASES_EN_SU_PAQUETE =
      classes()
          .that()
          .haveSimpleNameEndingWith("UseCase")
          .should()
          .resideInAPackage("..application.use_cases..")
          .because("organizacion por capas y modulos");

  /** Estructura de capas completa (regla global de dependencias). */
  @ArchTest
  static final ArchRule ESTRUCTURA_EN_CAPAS =
      Architectures.layeredArchitecture()
          .consideringOnlyDependenciesInLayers()
          .layer("Api")
          .definedBy("..api..")
          .layer("Application")
          .definedBy("..application..")
          .layer("Infrastructure")
          .definedBy("..infrastructure..")
          .layer("Domain")
          .definedBy("..domain..")
          .whereLayer("Api")
          .mayNotBeAccessedByAnyLayer()
          .whereLayer("Application")
          .mayOnlyBeAccessedByLayers("Api")
          .whereLayer("Infrastructure")
          .mayOnlyBeAccessedByLayers("Application", "Api")
          .whereLayer("Domain")
          .mayOnlyBeAccessedByLayers("Application", "Infrastructure", "Api");
}
