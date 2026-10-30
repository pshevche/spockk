plugins {
  `java-test-fixtures`
  id("spockk.artifact-under-test-consumer")
  id("spockk.compiler-plugin-consumer")
}

dependencies {
  testImplementation(projects.spockkCore)
  testImplementation(gradleTestKit())
  testImplementation(platform(libs.junit.bom))
  testImplementation(libs.junit.platform.testkit)
  testImplementation(libs.kotlin.compile.testing)
  testImplementation(libs.spock.junit4)
  testImplementation(libs.junit4)

  testRuntimeOnly(libs.junit.platform.launcher)
  testRuntimeOnly(libs.mockito)
  // Spock's mock maker needs Objenesis for classes without a no-arg constructor;
  // Mockito stopped depending on it in 5.25.
  testRuntimeOnly(libs.objenesis)

  testImplementation(libs.kotlin.stdlib)
  testFixturesImplementation(libs.kotlin.stdlib)
  testFixturesImplementation(projects.spockkCompilerPlugin)
  testFixturesImplementation(projects.spockkCore)
  testFixturesImplementation(gradleTestKit())
  testFixturesImplementation(libs.junit.platform.testkit)
  testFixturesImplementation(libs.kotlin.compile.testing)
  testFixturesImplementation(libs.spock)
  testFixturesImplementation(libs.hamcrest)
}

// spockk-core writes an extra kotlin_module file into its Kotlin classes dir, which javac reads from the classpath.
tasks.named("compileTestFixturesJava") {
  dependsOn(":spockk-core:generateLegacyKotlinModuleMetadata")
}

tasks.test {
  useJUnitPlatform()
  maxParallelForks = Runtime.getRuntime().availableProcessors() / 2

  systemProperty(
    "spockk.workspaceDir",
    layout.buildDirectory.dir("spockk-specs-workspaces").get().asFile.absolutePath
  )
  systemProperty("spockk.junitPlatformVersion", libs.versions.junit.get())

  jvmArgs(
    "-XX:+EnableDynamicAgentLoading" // To disable warning about byte-buddy-agent
  )
}
