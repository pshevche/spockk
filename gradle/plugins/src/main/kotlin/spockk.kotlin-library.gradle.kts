plugins {
  `java-library`
  kotlin("jvm")
  id("io.gitlab.arturbosch.detekt")
  id("com.diffplug.spotless")
}

repositories {
  maven("https://maven-central.storage-download.googleapis.com/maven2/")
  mavenCentral()
}

java {
  toolchain {
    languageVersion = JavaLanguageVersion.of(21)
  }
}

kotlin {
  compilerOptions {
    // Keep emitted metadata readable by the oldest supported Kotlin compiler.
    freeCompilerArgs.add("-Xmetadata-version=2.3.0")
  }
}

detekt {
  config.from(rootProject.layout.projectDirectory.file("gradle/config/detekt.yml"))
}

spotless {
  kotlin {
    // do not format kotlin files in resources
    target(
      "src/main/kotlin/**/*.kt",
      "src/test/kotlin/**/*.kt",
      "src/testFixtures/kotlin/**/*.kt"
    )
    ktlint()
    licenseHeaderFile(rootProject.layout.projectDirectory.file("gradle/config/licenseHeader.txt").asFile)
  }

  kotlinGradle {
    ktlint()
  }
}
