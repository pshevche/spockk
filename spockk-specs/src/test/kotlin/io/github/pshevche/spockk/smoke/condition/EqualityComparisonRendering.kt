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

package io.github.pshevche.spockk.smoke.condition

import io.github.pshevche.spockk.fixtures.coverage.MigratedFrom
import io.github.pshevche.spockk.fixtures.runtime.EngineTestKitUtils.failureMessage
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.DifferentRepresentationsEqualitySpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.EqualsMethodNoTypeHintsSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.NestedEqualityEqualValuesNoTypeHintsSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.NestedEqualityTypeHintsSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.NullVersusStringEqualitySpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SameLiteralRepresentationsEqualitySpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SameRenderedAndLiteralRepresentationsEqualitySpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SameRepresentationDifferentAnonymousTypesEqualitySpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SameRepresentationDifferentArrayTypesEqualitySpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SameRepresentationSameTypeEqualitySpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.TypeHintValueSpec
import io.github.pshevche.spockk.lang.expect
import spock.lang.PendingFeature
import spock.lang.Specification

class EqualityComparisonRendering : Specification() {

  @MigratedFrom("org.spockframework.smoke.condition.EqualityComparisonRendering#values with different representations")
  fun `values with different representations`() {
    expect
    failureMessage(DifferentRepresentationsEqualitySpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == y
      || |  |
      |1 |  2
      |  false
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.EqualityComparisonRendering#values with same representations and same types")
  fun `values with same representations and same types`() {
    val rendering = failureMessage(SameRepresentationSameTypeEqualitySpec::class)
      .replace(Regex("(?<=@)[0-9a-f]+"), "X")
    expect
    rendering ==
      """
      |Condition not satisfied:
      |
      |x == y
      || |  |
      || |  Fred (io.github.pshevche.spockk.fixtures.runtime.samples.condition.EqualityPerson@X)
      || false
      |Fred (io.github.pshevche.spockk.fixtures.runtime.samples.condition.EqualityPerson@X)
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.EqualityComparisonRendering#values with same representations and different types")
  fun `values with same representations and different types`() {
    expect
    failureMessage(TypeHintValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == y
      || |  |
      || |  1 (java.lang.String)
      || false
      |1 (java.lang.Integer)
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.EqualityComparisonRendering#values with same representations and different array types")
  fun `values with same representations and different array types`() {
    expect
    failureMessage(SameRepresentationDifferentArrayTypesEqualitySpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == y
      || |  |
      || |  [1] (java.lang.String[])
      || false
      |[1] (int[])
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.EqualityComparisonRendering#values with same representations and different anonymous types")
  fun `values with same representations and different anonymous types`() {
    expect
    failureMessage(SameRepresentationDifferentAnonymousTypesEqualitySpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == y
      || |  |
      || |  foo (io.github.pshevche.spockk.fixtures.runtime.samples.condition.ConditionRenderingSpecsKt${'$'}secondFoo${'$'}1)
      || false
      |foo (io.github.pshevche.spockk.fixtures.runtime.samples.condition.ConditionRenderingSpecsKt${'$'}firstFoo${'$'}1)
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.EqualityComparisonRendering#values with same rendered and literal representations")
  fun `values with same rendered and literal representations`() {
    expect
    failureMessage(SameRenderedAndLiteralRepresentationsEqualitySpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == 123
      || |  |
      || |  123 (java.lang.Integer)
      || false
      |123 (java.lang.String)
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.EqualityComparisonRendering#values with same literal representations")
  fun `values with same literal representations`() {
    expect
    failureMessage(SameLiteralRepresentationsEqualitySpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == y
      || |  |
      || |  [0, 1] (java.util.LinkedHashSet)
      || false
      |[0, 1] (java.util.ArrayList)
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.EqualityComparisonRendering#null values")
  fun `null values`() {
    expect
    failureMessage(NullVersusStringEqualitySpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == y
      || |  |
      || |  null (java.lang.String)
      || false
      |null (void)
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/849")
  @MigratedFrom("org.spockframework.smoke.condition.EqualityComparisonRendering#type hints are also added for nested equality comparisons")
  fun `type hints are also added for nested equality comparisons`() {
    expect
    failureMessage(NestedEqualityTypeHintsSpec::class) ==
      """
      |Condition not satisfied:
      |
      |((x == y) as Any) is String
      | | | |  |  |
      | | | |  |  false
      | | | |  1 (java.lang.String)
      | | | false (java.lang.Boolean)
      | | 1 (java.lang.Integer)
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/849")
  @MigratedFrom("org.spockframework.smoke.condition.EqualityComparisonRendering#type hints are not added for nested equality comparisons if values are equal")
  fun `type hints are not added for nested equality comparisons if values are equal`() {
    expect
    failureMessage(NestedEqualityEqualValuesNoTypeHintsSpec::class) ==
      """
      |Condition not satisfied:
      |
      |((x == y) as Any) is String
      | | | |  |  |
      | | | |  |  false
      | | | |  [1]
      | | | true (java.lang.Boolean)
      | | [1]
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.EqualityComparisonRendering#type hints are not added when equals method is used (but only when equality operator is used)")
  fun `type hints are not added when equals method is used (but only when equality operator is used)`() {
    expect
    failureMessage(EqualsMethodNoTypeHintsSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x.equals(y)
      || |      |
      |1 false  1
      |
      """.trimMargin()
  }
}
