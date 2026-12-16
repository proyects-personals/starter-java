plugins {
  java
  id("org.springframework.boot") version "3.3.5"
  id("io.spring.dependency-management") version "1.1.6"
  id("com.github.ben-manes.versions") version "0.51.0"
  checkstyle
}

group = "com.banking"
version = "1.0.0"

// El BOM de Spring Boot 3.3.5 gestiona Testcontainers en 1.19.8, cuyo
// docker-java 3.3.6 negocia la API de Docker 1.32; el Docker Engine 29.x de
// los runners de GitHub ya no la acepta (minimo 1.40) y los tests de
// integracion fallaban con "Could not find a valid Docker environment".
// Testcontainers 2.0.5 usa docker-java 3.7.1 (API 1.44).
extra["testcontainers.version"] = "2.0.5"

java {
  toolchain {
    languageVersion = JavaLanguageVersion.of(21)
  }
}

repositories {
  mavenCentral()
}

dependencies {
  // ===== Web, validacion y docs (capa api) =====
  implementation(libs.spring.boot.starter.web)
  implementation(libs.spring.boot.starter.validation)
  implementation(libs.springdoc.openapi)

  // ===== Persistencia (capa infrastructure) =====
  implementation(libs.spring.boot.starter.data.jpa)
  runtimeOnly(libs.postgresql)
  implementation(libs.flyway.core)
  implementation(libs.flyway.postgresql)

  // ===== Seguridad (capa infrastructure) =====
  implementation(libs.spring.boot.starter.security)

  // ===== Monitoreo =====
  implementation(libs.spring.boot.starter.actuator)

  // ===== Reportes PDF =====
  implementation(libs.openpdf)

  // ===== Lombok =====
  compileOnly(libs.lombok)
  annotationProcessor(libs.lombok)

  // ===== Pruebas =====
  testImplementation(libs.spring.boot.starter.test)
  testImplementation(libs.spring.security.test)
  testImplementation(libs.testcontainers.junit)
  testImplementation(libs.testcontainers.postgresql)
  testImplementation(libs.archunit.junit5)
  testRuntimeOnly(libs.junit.platform.launcher)
}

// ===== Checkstyle (el "ESLint de Java"): estilo y prohibiciones =====
checkstyle {
  toolVersion = "10.20.1"
  configFile = file("config/checkstyle/checkstyle.xml")
  isShowViolations = true
  isIgnoreFailures = false
}

tasks.withType<Checkstyle> {
  reports {
    html.required.set(true)
    xml.required.set(false)
  }
}

tasks.withType<Test> {
  useJUnitPlatform()
  // Los tests de integracion (Testcontainers, @Tag("integration")) requieren Docker:
  // se excluyen del run por defecto y se ejecutan con -DincludeIntegration=true
  val includeIntegration = project.findProperty("includeIntegration")?.toString()?.toBoolean() ?: false
  if (!includeIntegration) {
    useJUnitPlatform {
      excludeTags("integration")
    }
  }
  testLogging {
    events("passed", "skipped", "failed")
  }
}

tasks.withType<JavaCompile> {
  options.encoding = "UTF-8"
}