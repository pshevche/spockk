/*
 * Copyright 2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *     https://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.pshevche.spockk.compilation.fixture

import com.tschuchort.compiletesting.SourceFile
import io.github.pshevche.spockk.compilation.BaseCompilationTest
import io.github.pshevche.spockk.compilation.TestDataFactory.specWithBody
import io.github.pshevche.spockk.fixtures.compilation.CompilationUtils.transform
import io.github.pshevche.spockk.fixtures.coverage.MigratedFrom
import io.github.pshevche.spockk.lang.given
import io.github.pshevche.spockk.lang.then
import io.github.pshevche.spockk.lang.variable
import io.github.pshevche.spockk.lang.`when`
import io.github.pshevche.spockk.lang.where
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.spockframework.runtime.SpecInfoBuilder
import org.spockframework.runtime.SpockException
import org.spockframework.runtime.model.MethodKind
import spock.lang.PendingFeature

@OptIn(ExperimentalCompilerApi::class)
class FixtureMethodValidationTest : BaseCompilationTest() {

  fun `accepts valid fixture methods`() {
    `when`
    val result =
      transform(
        specWithBody(
          """
                fun setup() { println("setup") }
                fun cleanup() { println("cleanup") }
                fun setupSpec() { println("setupSpec") }
                fun cleanupSpec() { println("cleanupSpec") }

                fun `some feature`() {
                    io.github.pshevche.spockk.lang.expect
                    assert(true)
                }
                """
            .trimIndent()
        )
      )

    then
    result.isSuccess()
  }

  fun `rejects fixture method with block labels`(fixtureMethodName: String) {
    `when`
    val result =
      transform(
        specWithBody(
          """
                fun $fixtureMethodName() {
                    io.github.pshevche.spockk.lang.given
                    println("body")
                }
                """
            .trimIndent()
        )
      )

    then
    !result.isSuccess()
    result.compilation.messages.contains("Fixture method '$fixtureMethodName' must not contain block labels, but found 'given'")

    where
    variable(fixtureMethodName).from("setup", "cleanup", "setupSpec", "cleanupSpec")
  }

  @MigratedFrom("org.spockframework.smoke.SpecInheritance#cannot call super method from fixture method")
  fun `rejects fixture method calling super`(fixtureMethodName: String) {
    `when`
    val result =
      transform(
        SourceFile.kotlin(
          "Spec.kt",
          """
                abstract class BaseSpec : spock.lang.Specification() {
                    open fun $fixtureMethodName() { println("base") }
                }

                class Spec : BaseSpec() {
                    override fun $fixtureMethodName() {
                        super.$fixtureMethodName()
                    }
                }
                """
            .trimIndent()
        )
      )

    then
    !result.isSuccess()
    result.compilation.messages.contains("Fixture method '$fixtureMethodName' must not call 'super.$fixtureMethodName()'")

    where
    variable(fixtureMethodName).from("setup", "cleanup", "setupSpec", "cleanupSpec")
  }

  fun `rejects spec-scoped fixture method accessing instance field`(fixtureMethodName: String) {
    `when`
    val result =
      transform(
        specWithBody(
          """
                class Resource {
                  fun reset() {
                  }
                }

                val resource = Resource()

                fun $fixtureMethodName() {
                    resource.reset()
                }

                fun `some feature`() {
                    io.github.pshevche.spockk.lang.expect
                    assert(true)
                }
                """
            .trimIndent()
        )
      )

    then
    !result.isSuccess()
    result.compilation.messages.contains("Only companion object members and @Shared fields may be accessed from here")

    where
    variable(fixtureMethodName).from("setupSpec", "cleanupSpec")
  }

  @MigratedFrom("org.spockframework.smoke.FixtureMethods#setupSpec() may not access instance fields (only @Shared and static fields)")
  fun `setupSpec() may not access instance fields (only @Shared and static fields)`() {
    `when`
    val result =
      transform(
        specWithBody(
          """
                val x = 42

                fun setupSpec() {
                    val foo = x
                }

                fun `some feature`() {
                    io.github.pshevche.spockk.lang.expect
                    assert(true)
                }
                """
            .trimIndent()
        )
      )

    then
    !result.isSuccess()
    result.compilation.messages.contains("@Shared")
  }

  @MigratedFrom("org.spockframework.smoke.FixtureMethods#cleanupSpec() may not access instance fields (only @Shared and static fields)")
  fun `cleanupSpec() may not access instance fields (only @Shared and static fields)`() {
    `when`
    val result =
      transform(
        specWithBody(
          """
                var x = 42

                fun cleanupSpec() {
                    repeat(3) { x = 0 }
                }

                fun `some feature`() {
                    io.github.pshevche.spockk.lang.expect
                    assert(true)
                }
                """
            .trimIndent()
        )
      )

    then
    !result.isSuccess()
    result.compilation.messages.contains("@Shared")
  }

  fun `supports feature-scoped fixture method accessing instance field`(fixtureMethodName: String) {
    `when`
    val result =
      transform(
        specWithBody(
          """
                class Resource {
                  fun reset() {
                  }
                }

                val resource = Resource()

                fun $fixtureMethodName() {
                    println(resource)
                    resource.reset()
                }

                fun `some feature`() {
                    io.github.pshevche.spockk.lang.expect
                    assert(true)
                }
                """
            .trimIndent()
        )
      )

    then
    result.isSuccess()

    where
    variable(fixtureMethodName).from("setup", "cleanup")
  }

  fun `rejects fixture methods with parameters`(fixtureMethodName: String) {
    `when`
    val result =
      transform(
        specWithBody(
          """
                fun $fixtureMethodName(param: String) {
                    println("body")
                }
                """
            .trimIndent()
        )
      )

    then
    !result.isSuccess()
    result.compilation.messages.contains("Fixture method '$fixtureMethodName' must not have any parameters, but found 'param'")

    where
    variable(fixtureMethodName).from("setup", "cleanup", "setupSpec", "cleanupSpec")
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/792")
  @MigratedFrom("org.spockframework.runtime.model.SpecInfoSpec#multiple fixture methods are not supported")
  fun `multiple fixture methods are not supported`(fixtureMethod: String, kind: MethodKind) {
    given
    val result =
      transform(
        specWithBody(
          """
                fun $fixtureMethod() {
                    println("default")
                }

                fun $fixtureMethod(param: String) {
                    println(param)
                }

                fun `some feature`() {
                    io.github.pshevche.spockk.lang.expect
                    assert(true)
                }
                """
            .trimIndent()
        )
      )

    `when`
    SpecInfoBuilder(result.compilation.classLoader.loadClass("Spec")).build()

    then
    val ex = thrown(SpockException::class.java)
    ex.message ==
      "Multiple $kind methods found in 'Spec'. " +
      "Methods [public final void Spec.$fixtureMethod(), public final void Spec.$fixtureMethod(java.lang.String)]. " +
      "There can only be one per specification class."

    where
    fixtureMethod ; kind
    "setup"       ; MethodKind.SETUP
    "cleanup"     ; MethodKind.CLEANUP
    "setupSpec"   ; MethodKind.SETUP_SPEC
    "cleanupSpec" ; MethodKind.CLEANUP_SPEC
  }

  fun `supports @Shared fields accessed in #fixtureMethodName`(fixtureMethodName: String) {
    `when`
    val result =
      transform(
        specWithBody(
          """
                class Resource {
                  fun reset() {
                  }
                }

                @spock.lang.Shared
                val resource = Resource()

                fun $fixtureMethodName() {
                    println(resource)
                    resource.reset()
                }

                fun `some feature`() {
                    io.github.pshevche.spockk.lang.expect
                    assert(true)
                }
                """
            .trimIndent()
        )
      )

    then
    result.isSuccess()

    where
    variable(fixtureMethodName).from("setupSpec", "setup", "cleanup", "cleanupSpec")
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/755")
  @MigratedFrom("org.spockframework.smoke.CompileTimeErrorReporting#constructor declaration")
  fun `constructor declaration`() {
    `when`
    val result =
      transform(
        SourceFile.kotlin(
          "Spec.kt",
          """
          class Spec : spock.lang.Specification {
              constructor() : super()

              fun `some feature`() {
                  io.github.pshevche.spockk.lang.expect
                  assert(true)
              }
          }
          """
            .trimIndent()
        )
      )

    then
    !result.isSuccess()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/756")
  @MigratedFrom("org.spockframework.smoke.MisspelledFixtureMethods#misspelled setup causes compile error")
  fun `misspelled setup causes compile error`() {
    `when`
    val result = transform(specWithBody("fun setUp() {}"))

    then
    !result.isSuccess()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/756")
  @MigratedFrom("org.spockframework.smoke.MisspelledFixtureMethods#misspelled cleanup causes compile error")
  fun `misspelled cleanup causes compile error`() {
    `when`
    val result = transform(specWithBody("fun cLeanup() {}"))

    then
    !result.isSuccess()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/756")
  @MigratedFrom("org.spockframework.smoke.MisspelledFixtureMethods#misspelled setupSpec causes compile error")
  fun `misspelled setupSpec causes compile error`() {
    `when`
    val result = transform(specWithBody("fun setupspec() {}"))

    then
    !result.isSuccess()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/756")
  @MigratedFrom("org.spockframework.smoke.CompileTimeErrorReporting#wrong spelling of 'setup' method")
  fun `wrong spelling of 'setup' method`() {
    `when`
    val result =
      transform(
        specWithBody(
          """
          fun setUp() {}

          fun `some feature`() {
              io.github.pshevche.spockk.lang.expect
              assert(true)
          }
          """
            .trimIndent()
        )
      )

    then
    !result.isSuccess()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/756")
  @MigratedFrom("org.spockframework.smoke.MisspelledFixtureMethods#misspelled cleanupSpec causes compile error")
  fun `misspelled cleanupSpec causes compile error`() {
    `when`
    val result = transform(specWithBody("fun CleanupSpec() {}"))

    then
    !result.isSuccess()
  }

  @MigratedFrom("org.spockframework.smoke.MisspelledFixtureMethods#correctly spelled setup compiles successfully")
  fun `correctly spelled setup compiles successfully`() {
    `when`
    val result = transform(specWithBody("fun setup() {}"))

    then
    result.isSuccess()
  }
}
