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

package io.github.pshevche.spockk.compilation.interaction

import com.tschuchort.compiletesting.SourceFile.Companion.kotlin
import io.github.pshevche.spockk.compilation.BaseCompilationTest
import io.github.pshevche.spockk.compilation.TransformationSample.Companion.sampleFromResource
import io.github.pshevche.spockk.fixtures.compilation.CompilationUtils.transform
import io.github.pshevche.spockk.fixtures.coverage.MigratedFrom
import io.github.pshevche.spockk.lang.expect
import io.github.pshevche.spockk.lang.given
import io.github.pshevche.spockk.lang.then
import io.github.pshevche.spockk.lang.verifyAll
import io.github.pshevche.spockk.lang.`when`
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import spock.lang.PendingFeature

/**
 * Covers the when/then interaction scoping shape
 * ([io.github.pshevche.spockk.compilation.transformer.WhenBlockRewriter]), which
 * *moves* interaction-building statements out of the `then` block rather than rewriting in place.
 * Runtime pass/fail behavior is covered separately by
 * [io.github.pshevche.spockk.smoke.mock.InteractionsSmokeTest].
 */
@OptIn(ExperimentalCompilerApi::class)
class InteractionCompilationTest : BaseCompilationTest() {

  fun `when block is bracketed with enterScope-leaveScope around a paired interaction`() {
    expect
    assertTransformation(sampleFromResource("interaction/BasicCardinality"))
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/936")
  @MigratedFrom("org.spockframework.smoke.ast.mock.MocksAstSpec#simple interaction")
  fun `simple interaction`() {
    expect
    assertTransformation(sampleFromResource("interaction/SimpleInteraction"))
  }

  /**
   * A mocked method returning a numeric primitive resolves `N * mock.method()` to Kotlin's own
   * `Int.times` member rather than Spockk's extension, so pin that it still compiles to the same
   * cardinality-plus-response chain as any other return type.
   */
  fun `a primitive-returning method still gets its cardinality and response`() {
    expect
    assertTransformation(sampleFromResource("interaction/PrimitiveReturnCardinality"))
  }

  /**
   * `noMoreInteractions()` called with zero mocks is a no-op (it builds no `addInteraction`
   * statements at all), but the `then` block still had an interaction-shaped statement, so
   * `enterScope`/`leaveScope` must still be emitted as a pair - otherwise the paired `then` block's
   * unconditional `leaveScope()` pops a scope nothing ever pushed.
   */
  fun `when block still gets enterScope-leaveScope for a then block whose only interaction is a no-op`() {
    given
    val source = kotlin(
      "NoOpNoMoreInteractions.kt",
      """
      import io.github.pshevche.spockk.lang.noMoreInteractions

      interface Greeter {
        fun greet(name: String)
      }

      class NoOpNoMoreInteractions : spock.lang.Specification() {
        fun `some feature`() {
          io.github.pshevche.spockk.lang.given
          val obj = Mock(Greeter::class.java)

          io.github.pshevche.spockk.lang.`when`
          obj.greet("Alice")

          io.github.pshevche.spockk.lang.then
          noMoreInteractions()
        }
      }
      """.trimIndent()
    )

    `when`
    val result = transform(source)
    val dump = result.irDump

    then
    verifyAll {
      result.isSuccess()
      dump.indexOf("fun enterScope") > 0
      dump.indexOf("fun leaveScope") > 0
    }
  }

  /**
   * Asserted structurally (call ordering) rather than via exact-dump comparison, unlike the sibling
   * test above: `thrown(Type)`'s own call-site rewrite carries a Java `@FlexibleNullability`
   * platform-type marker that ordinary hand-written Kotlin source can't reproduce byte-for-byte -
   * the same reason [io.github.pshevche.spockk.compilation.condition.ExceptionConditionsCompilationTest]
   * doesn't snapshot-test `thrown(Type)` either. This test's own concern (interaction scope nesting
   * *outside* the exception try/catch) is unaffected by that and unrelated to interactions themselves.
   */
  fun `interaction scope is the outer bracket around a nested exception condition`() {
    given
    val source = kotlin(
      "InteractionWithExceptionCondition.kt",
      """
      import io.github.pshevche.spockk.lang.times

      interface Greeter {
        fun greet(name: String)
      }

      class InteractionWithExceptionCondition : spock.lang.Specification() {
        fun `some feature`() {
          io.github.pshevche.spockk.lang.given
          val obj = Mock(Greeter::class.java)

          io.github.pshevche.spockk.lang.`when`
          obj.greet("Alice")

          io.github.pshevche.spockk.lang.then
          1 * obj.greet("Alice")
          thrown(IllegalStateException::class.java)
        }
      }
      """.trimIndent()
    )

    `when`
    val result = transform(source)
    val dump = result.irDump

    then
    result.isSuccess()
    val setThrownExceptionNullIdx = dump.indexOf("fun setThrownException")
    val enterScopeIdx = dump.indexOf("fun enterScope")
    val addInteractionIdx = dump.indexOf("fun addInteraction")
    val tryIdx = dump.indexOf("TRY")
    val realGreetCallIdx = dump.indexOf("fun greet (name: kotlin.String): kotlin.Unit declared in <root>.Greeter")
    val leaveScopeIdx = dump.indexOf("fun leaveScope")
    val checkExceptionThrownIdx = dump.indexOf("fun checkExceptionThrown")

    verifyAll {
      // interaction scope is the outer bracket: setThrownException(null)/enterScope/the built
      // addInteraction statement all precede the try{} wrapping the when block's own statements.
      setThrownExceptionNullIdx > 0
      enterScopeIdx > setThrownExceptionNullIdx
      addInteractionIdx > enterScopeIdx
      tryIdx > addInteractionIdx
      realGreetCallIdx > tryIdx
      // leaveScope() is the first statement of the rewritten then block, before thrown(Type)'s own
      // rewritten check.
      leaveScopeIdx > realGreetCallIdx
      checkExceptionThrownIdx > leaveScopeIdx
    }
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/807")
  @MigratedFrom("org.spockframework.smoke.StaticMethodsInSpecifications#may not contain interactions")
  fun `may not contain interactions`() {
    `when`
    val result = transform(
      kotlin(
        "StaticInteraction.kt",
        """
        import io.github.pshevche.spockk.lang.any
        import io.github.pshevche.spockk.lang.times

        interface Adder {
          fun add(elem: String)
        }

        class StaticInteraction : spock.lang.Specification() {
          fun foo() {
            val list = Mock(Adder::class.java)

            io.github.pshevche.spockk.lang.`when`
            list.add("elem")

            io.github.pshevche.spockk.lang.then
            elementAdded(list)
          }

          companion object {
            @JvmStatic
            fun elementAdded(list: Adder) {
              1 * list.add(any())
            }
          }
        }
        """.trimIndent()
      )
    )

    then
    !result.isSuccess()
    result.compilation.messages.contains("Interactions cannot be declared in static scope")
  }
}
