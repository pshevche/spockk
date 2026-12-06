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

package io.github.pshevche.spockk.smoke

import com.tschuchort.compiletesting.SourceFile.Companion.kotlin
import io.github.pshevche.spockk.compilation.TestDataFactory.specWithFeatureBody
import io.github.pshevche.spockk.fixtures.compilation.CompilationUtils.transform
import io.github.pshevche.spockk.fixtures.coverage.MigratedFrom
import io.github.pshevche.spockk.lang.then
import io.github.pshevche.spockk.lang.`when`
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import spock.lang.PendingFeature
import spock.lang.Specification

@OptIn(ExperimentalCompilerApi::class)
class ExpectBlocks : Specification() {

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/764")
  @MigratedFrom("org.spockframework.smoke.ExpectBlocks#may not contain exception conditions")
  fun `may not contain exception conditions`() {
    `when`
    val result =
      transform(
        specWithFeatureBody(
          """
          io.github.pshevche.spockk.lang.expect
          thrown(RuntimeException::class.java)
          """
            .trimIndent()
        )
      )

    then
    !result.isSuccess()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/765")
  @MigratedFrom("org.spockframework.smoke.ExpectBlocks#may not contain interactions")
  fun `may not contain interactions`() {
    `when`
    val result =
      transform(
        kotlin(
          "Spec.kt",
          """
          import io.github.pshevche.spockk.lang.returns

          class Spec : spock.lang.Specification() {
            fun `some feature`() {
              val l = Mock(java.util.List::class.java)
              io.github.pshevche.spockk.lang.expect
              l.size returns 5
            }
          }
          """
            .trimIndent()
        )
      )

    then
    !result.isSuccess()
    result.compilation.messages.contains("Spec.kt:7")
  }
}
