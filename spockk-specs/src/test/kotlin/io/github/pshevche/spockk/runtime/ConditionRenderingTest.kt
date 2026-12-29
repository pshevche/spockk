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

package io.github.pshevche.spockk.runtime

import io.github.pshevche.spockk.fixtures.coverage.MigratedFrom
import io.github.pshevche.spockk.fixtures.runtime.EngineTestKitUtils.failureMessage
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.ArithmeticExpressionSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.BackslashEscapingSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.BinaryOperatorSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.BooleanNegationSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.CastToBooleanSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.ChainedExpressionSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.CharValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.ClassLiteralSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.ClassLiteralWithCommentsSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.ClassValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.CollectionPropertySpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.ConstantsOnlySpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.ConstructorCallSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.ConstructorNamedArgumentsSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.CustomObjectDiffSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.DefaultToStringValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.EmptyListValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.EmptyStringValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.EmptyToStringValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.EnumValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.EnumWithToStringValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.ExclusiveRangeSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.ExplicitTargetCallSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.ImplicitTargetCallSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.InclusiveRangeSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.IndexAccessSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.InnerClassConstructorCallSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.IntegerEqualitySpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.JavaStaticFieldSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.JavaStaticMethodCallSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.ListAccessSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.ListValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.LogicalAndSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.LogicalOrSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.MapValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.MatcherLongSyntaxSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.MultiLineConditionSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.MultiLineStringValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.MultiLineToStringValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.NamedArgumentsCallSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.NestedVerifyInVerifyAllSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.NotOperatorSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.NullValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.PrefixIncrementSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.PropertyAccessSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SameNameClassesSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SetContainedSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SetContainingSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SetLargeLargeDifferencesSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SetLargeSmallDifferencesSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SetMissingAndExtraSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SetOnlyMissingSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SetValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SimpleComparisonSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SimpleConditionSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SingleLineToStringValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SpreadArgumentSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.SpreadIntoVarargsSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.StaticImportCallSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.StaticImportEnumSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.StaticImportFieldSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.StringEqualitySpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.StringEqualsMethodCallSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.StringMethodCallSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.StringValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.ThreeArgumentCallSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.ThrowingToStringValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.TopLevelMethodCallSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.TopLevelStaticCallSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.TypeCheckSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.TypeHintValueSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.UnaryMinusSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.UnaryPlusSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.VariableAsConditionSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.VariableExpressionSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.VerifyAllPropertyAccessSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.VerifyEachPropertyAccessSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.condition.VerifyPropertyAccessSpec
import io.github.pshevche.spockk.lang.cleanup
import io.github.pshevche.spockk.lang.expect
import io.github.pshevche.spockk.lang.given
import spock.lang.PendingFeature
import spock.lang.ResourceLock
import spock.lang.Specification
import java.util.TimeZone

class ConditionRenderingTest : Specification() {

  fun `simple comparison`() {
    expect
    failureMessage(SimpleComparisonSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x > y
      || | |
      |5 | 10
      |  false
      |
      """.trimMargin()
  }

  fun `integer equality`() {
    expect
    failureMessage(IntegerEqualitySpec::class) ==
      """
      |Condition not satisfied:
      |
      |1 == 2
      |  |
      |  false
      |
      """.trimMargin()
  }

  fun `null value`() {
    expect
    failureMessage(NullValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x != null
      || |
      || false
      |null
      |
      """.trimMargin()
  }

  fun `string value`() {
    expect
    failureMessage(StringValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == null
      || |
      || false
      |hello
      |
      """.trimMargin()
  }

  fun `boolean negation`() {
    expect
    failureMessage(BooleanNegationSpec::class) ==
      """
      |Condition not satisfied:
      |
      |!flag
      |||
      ||true
      |false
      |
      """.trimMargin()
  }

  fun `string method call`() {
    expect
    failureMessage(StringMethodCallSpec::class) ==
      """
      |Condition not satisfied:
      |
      |str.startsWith("xyz")
      ||   |
      ||   false
      |hello
      |
      """.trimMargin()
  }

  fun `string equals method call`() {
    expect
    failureMessage(StringEqualsMethodCallSpec::class) ==
      """
      |Condition not satisfied:
      |
      |str.equals("xyz")
      ||   |
      ||   false
      |hello
      |
      """.trimMargin()
  }

  fun `property access`() {
    expect
    failureMessage(PropertyAccessSpec::class) ==
      """
      |Condition not satisfied:
      |
      |str.length == 3
      ||   |      |
      ||   5      false
      |hello
      |
      """.trimMargin()
  }

  fun `arithmetic expression`() {
    expect
    failureMessage(ArithmeticExpressionSpec::class) ==
      """
      |Condition not satisfied:
      |
      |a + b == 4
      || | | |
      |1 3 2 false
      |
      """.trimMargin()
  }

  fun `logical and`() {
    // left is false, so && short-circuits: right is never evaluated and has no recorded value.
    expect
    failureMessage(LogicalAndSpec::class) ==
      """
      |Condition not satisfied:
      |
      |left && right
      ||    |
      ||    false
      |false
      |
      """.trimMargin()
  }

  fun `logical or`() {
    // left is false, so || must evaluate right too; both operands are recorded.
    expect
    failureMessage(LogicalOrSpec::class) ==
      """
      |Condition not satisfied:
      |
      |left || right
      ||    |  |
      |false|  false
      |     false
      |
      """.trimMargin()
  }

  fun `list access`() {
    expect
    failureMessage(ListAccessSpec::class) ==
      """
      |Condition not satisfied:
      |
      |list[0] == 10
      ||   |   |
      ||   1   false
      |[1, 2, 3]
      |
      """.trimMargin()
  }

  fun `chained expression`() {
    expect
    failureMessage(ChainedExpressionSpec::class) ==
      """
      |Condition not satisfied:
      |
      |list[0].length == 10
      ||   |   |      |
      ||   abc 3      false
      |[abc, def]
      |
      """.trimMargin()
  }

  fun `string equality`() {
    expect
    failureMessage(StringEqualitySpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == y
      || |  |
      || |  kotlin
      || false
      || 6 differences (0% similarity)
      || (sp)o(ckk-)
      || (k-)o(tlin)
      |spockk
      |
      """.trimMargin()
  }

  fun `char value`() {
    expect
    failureMessage(CharValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == null
      || |
      |c false
      |
      """.trimMargin()
  }

  fun `empty string value`() {
    expect
    failureMessage(EmptyStringValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == null
      || |
      || false
      |""
      |
      """.trimMargin()
  }

  fun `multi-line string value`() {
    expect
    failureMessage(MultiLineStringValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == null
      || |
      || false
      |one
      |two
      |three
      |four
      |
      """.trimMargin()
  }

  fun `list value`() {
    expect
    failureMessage(ListValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == null
      || |
      || false
      |[1, 2, 3]
      |
      """.trimMargin()
  }

  fun `empty list value`() {
    expect
    failureMessage(EmptyListValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == null
      || |
      || false
      |[]
      |
      """.trimMargin()
  }

  fun `map value`() {
    expect
    failureMessage(MapValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == null
      || |
      || false
      |[a:1, b:2]
      |
      """.trimMargin()
  }

  fun `set value`() {
    expect
    failureMessage(SetValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == null
      || |
      || false
      |[1, 2, 3]
      |
      """.trimMargin()
  }

  fun `single-line toString`() {
    expect
    failureMessage(SingleLineToStringValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == null
      || |
      || false
      |single line
      |
      """.trimMargin()
  }

  fun `multi-line toString`() {
    expect
    failureMessage(MultiLineToStringValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == null
      || |
      || false
      |mul
      |tiple
      |   lines
      |
      """.trimMargin()
  }

  fun `empty toString falls back to default object representation`() {
    expect
    failureMessage(EmptyToStringValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == null
      || |
      || false
      |${EmptyToStringValueSpec.capturedInstance.objectToString()}
      |
      """.trimMargin()
  }

  fun `throwing toString falls back to default object representation`() {
    expect
    failureMessage(ThrowingToStringValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == null
      || |
      || false
      |${ThrowingToStringValueSpec.capturedInstance.objectToString()} (renderer threw UnsupportedOperationException)
      |
      """.trimMargin()
  }

  fun `default toString is dumped`() {
    val expectedPattern = Regex(
      """^Condition not satisfied:\n\nx == null\n\| \|\n\| false\n""" +
        """<io\.github\.pshevche\.spockk\.fixtures\.runtime\.samples\.condition\.DefaultToString@[0-9a-f]+ a=4>\n$"""
    )
    expect
    expectedPattern.matches(failureMessage(DefaultToStringValueSpec::class))
  }

  fun `enum value`() {
    expect
    failureMessage(EnumValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == null
      || |
      || false
      |RED
      |
      """.trimMargin()
  }

  fun `enum value with toString`() {
    expect
    failureMessage(EnumWithToStringValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == null
      || |
      || false
      |I'm a value
      |
      """.trimMargin()
  }

  fun `class value`() {
    expect
    failureMessage(ClassValueSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == null
      || |
      || false
      |class java.lang.String
      |
      """.trimMargin()
  }

  fun `type hint for values with same representation but different types`() {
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

  fun `custom objects without toString are dumped on both sides`() {
    val expectedPattern = Regex(
      """^Condition not satisfied:\n\nb1 == b2\n\|  \|  \|\n""" +
        """\|  \|  <io\.github\.pshevche\.spockk\.fixtures\.runtime\.samples\.condition\.Bean@[0-9a-f]+ integer=2 string=fun2>\n""" +
        """\|  false\n""" +
        """<io\.github\.pshevche\.spockk\.fixtures\.runtime\.samples\.condition\.Bean@[0-9a-f]+ integer=1 string=fun>\n$"""
    )
    expect
    expectedPattern.matches(failureMessage(CustomObjectDiffSpec::class))
  }

  fun `implicit target inside verify is not itself recorded`() {
    expect
    failureMessage(VerifyPropertyAccessSpec::class) ==
      """
      |Condition not satisfied:
      |
      |length == 3
      ||      |
      |5      false
      |
      """.trimMargin()
  }

  fun `implicit target inside verifyAll is not itself recorded`() {
    expect
    failureMessage(VerifyAllPropertyAccessSpec::class) ==
      """
      |Condition not satisfied:
      |
      |length == 3
      ||      |
      |5      false
      |
      """.trimMargin()
  }

  fun `implicit target inside nested verify-in-verifyAll is not itself recorded`() {
    expect
    failureMessage(NestedVerifyInVerifyAllSpec::class) ==
      """
      |Condition not satisfied:
      |
      |length == 3
      ||      |
      |5      false
      |
      """.trimMargin()
  }

  fun `verifyEach reports the same condition diagram per failing item`() {
    val message = failureMessage(VerifyEachPropertyAccessSpec::class)

    expect
    message.contains("Assertions failed for item[0] hello:")
    message.contains("Assertions failed for item[1] hi:")
    message.contains(
      """
      |Condition not satisfied:
      |
      |length == 3
      ||      |
      |5      false
      """.trimMargin()
    )
    message.contains(
      """
      |Condition not satisfied:
      |
      |length == 3
      ||      |
      |2      false
      """.trimMargin()
    )
  }

  @MigratedFrom("org.spockframework.smoke.condition.SetComparisonRendering#Set differences with missing and extra are displayed")
  fun `Set differences with missing and extra are displayed`() {
    expect
    failureMessage(SetMissingAndExtraSpec::class) ==
      """
      |Condition not satisfied:
      |
      |a == b
      || |  |
      || |  [2, 3, 4]
      || false
      || 2 differences (66% similarity, 1 missing, 1 extra)
      || missing: [4]
      || extra: [1]
      |[1, 2, 3]
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.SetComparisonRendering#Set difference with only missing is displayed")
  fun `Set difference with only missing is displayed`() {
    expect
    failureMessage(SetOnlyMissingSpec::class) ==
      """
      |Condition not satisfied:
      |
      |a == b
      || |  |
      || |  [1, 2, 3, 4]
      || false
      || 1 difference (75% similarity, 1 missing, 0 extra)
      || missing: [4]
      || extra: []
      |[1, 2, 3]
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.SetComparisonRendering#Set differences for larger Set with small differences")
  fun `Set differences for larger Set with small differences`() {
    expect
    failureMessage(SetLargeSmallDifferencesSpec::class) ==
      """
      |Condition not satisfied:
      |
      |a == b
      || |  |
      || |  [6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20]
      || false
      || 10 differences (66% similarity, 5 missing, 5 extra)
      || missing: [16, 17, 18, 19, 20]
      || extra: [1, 2, 3, 4, 5]
      |[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15]
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.SetComparisonRendering#Set differences for larger Set with large differences")
  fun `Set differences for larger Set with large differences`() {
    expect
    failureMessage(SetLargeLargeDifferencesSpec::class) ==
      """
      |Condition not satisfied:
      |
      |a == b
      || |  |
      || |  [16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30]
      || false
      || 30 differences (0% similarity, 15 missing, 15 extra)
      || missing/extra: too many to render
      |[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15]
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.SetComparisonRendering#Set differences for contained sets")
  fun `Set differences for contained sets`() {
    expect
    failureMessage(SetContainedSpec::class) ==
      """
      |Condition not satisfied:
      |
      |a == b
      || |  |
      || |  [5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20]
      || false
      || 10 differences (37% similarity, 10 missing, 0 extra)
      || missing: [5, 6, 7, 8, 9, 16, 17, 18, 19, 20]
      || extra: []
      |[10, 11, 12, 13, 14, 15]
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.SetComparisonRendering#Set differences for containing sets")
  fun `Set differences for containing sets`() {
    expect
    failureMessage(SetContainingSpec::class) ==
      """
      |Condition not satisfied:
      |
      |a == b
      || |  |
      || |  [10, 11, 12, 13, 14, 15]
      || false
      || 10 differences (37% similarity, 0 missing, 10 extra)
      || missing: []
      || extra: [5, 6, 7, 8, 9, 16, 17, 18, 19, 20]
      |[5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20]
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/875")
  @MigratedFrom("org.spockframework.smoke.condition.MatcherConditionRendering#long syntax")
  fun `long syntax`() {
    expect
    failureMessage(MatcherLongSyntaxSpec::class) ==
      """
      |Condition not satisfied:
      |
      |that(x, equalTo(43))
      ||    |
      ||    42
      |false
      |
      |Expected: <43>
      |     but: was <42>
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#simple condition")
  fun `simple condition`() {
    expect
    failureMessage(SimpleConditionSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x == 1
      || |
      |2 false
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#multi-line condition")
  fun `multi-line condition`() {
    expect
    failureMessage(MultiLineConditionSpec::class) ==
      """
      |Condition not satisfied:
      |
      |1 + 2 == 4 - 2
      |  |   |    |
      |  3   |    2
      |      false
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#MethodCallExpression with implicit target")
  fun `MethodCallExpression with implicit target`() {
    expect
    failureMessage(ImplicitTargetCallSpec::class) ==
      """
      |Condition not satisfied:
      |
      |one(a)
      ||   |
      ||   1
      |false
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#MethodCallExpression with explicit target")
  fun `MethodCallExpression with explicit target`() {
    expect
    failureMessage(ExplicitTargetCallSpec::class) ==
      """
      |Condition not satisfied:
      |
      |a.get(b) == null
      || |   |  |
      || 1   0  false
      |[1]
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#top-level MethodCallExpression")
  fun `top-level MethodCallExpression`() {
    expect
    failureMessage(TopLevelMethodCallSpec::class) ==
      """
      |Condition not satisfied:
      |
      |a.get(b)
      || |   |
      || |   0
      || false
      |[false]
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#StaticMethodCallExpression")
  fun `StaticMethodCallExpression`() {
    expect
    failureMessage(StaticImportCallSpec::class) ==
      """
      |Condition not satisfied:
      |
      |min(a, b) == null
      ||   |  |  |
      |1   1  2  false
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#top-level StaticMethodCallExpression")
  fun `top-level StaticMethodCallExpression`() {
    expect
    failureMessage(TopLevelStaticCallSpec::class) ==
      """
      |Condition not satisfied:
      |
      |parseBoolean(a)
      ||            |
      |false        no
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#BinaryExpression")
  fun `BinaryExpression`() {
    expect
    failureMessage(BinaryOperatorSpec::class) ==
      """
      |Condition not satisfied:
      |
      |a * b != 0
      || | | |
      |0 0 1 false
      |
      """.trimMargin()
    failureMessage(IndexAccessSpec::class) ==
      """
      |Condition not satisfied:
      |
      |a[b]
      ||||
      |||0
      ||false
      |[false]
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#BooleanExpression")
  fun `BooleanExpression`() {
    expect
    failureMessage(VariableAsConditionSpec::class) ==
      """
      |Condition not satisfied:
      |
      |a
      ||
      |false
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#VariableExpression")
  fun `VariableExpression`() {
    expect
    failureMessage(VariableExpressionSpec::class) ==
      """
      |Condition not satisfied:
      |
      |x
      ||
      |false
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#RangeExpression")
  fun `RangeExpression`() {
    expect
    failureMessage(InclusiveRangeSpec::class) ==
      """
      |Condition not satisfied:
      |
      |(a..b) == null
      | |  |  |
      | 1  2  false
      |
      """.trimMargin()
    failureMessage(ExclusiveRangeSpec::class) ==
      """
      |Condition not satisfied:
      |
      |(a..<b) == null
      | |   |  |
      | 1   2  false
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#ConstantExpression")
  fun `ConstantExpression`() {
    expect
    failureMessage(ConstantsOnlySpec::class) ==
      """
      |Condition not satisfied:
      |
      |"abc" == "abd"
      |      |
      |      false
      |      1 difference (66% similarity)
      |      ab(c)
      |      ab(d)
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#SpreadExpression")
  fun `SpreadExpression`() {
    expect
    failureMessage(SpreadArgumentSpec::class) ==
      """
      |Condition not satisfied:
      |
      |two(*a)
      ||    |
      ||    [1, 2]
      |false
      |
      """.trimMargin()
    failureMessage(SpreadIntoVarargsSpec::class) ==
      """
      |Condition not satisfied:
      |
      |intArrayOf(1, *a).isEmpty()
      ||              |  |
      |[1, 2, 3]      |  false
      |               [2, 3]
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#NotExpression")
  fun `NotExpression`() {
    expect
    failureMessage(NotOperatorSpec::class) ==
      """
      |Condition not satisfied:
      |
      |!a
      |||
      ||true
      |false
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#CastExpression")
  fun `CastExpression`() {
    expect
    failureMessage(CastToBooleanSpec::class) ==
      """
      |Condition not satisfied:
      |
      |a as Boolean
      ||
      |false
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#ArgumentListExpression")
  fun `ArgumentListExpression`() {
    expect
    failureMessage(ThreeArgumentCallSpec::class) ==
      """
      |Condition not satisfied:
      |
      |three(a, b, c)
      ||     |  |  |
      |false 1  2  3
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#statically imported field")
  fun `statically imported field`() {
    expect
    failureMessage(StaticImportFieldSpec::class) ==
      """
      |Condition not satisfied:
      |
      |MAX_VALUE == 0
      ||         |
      ||         false
      |2147483647
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#properly escape backslashes in rendering")
  fun `properly escape backslashes in rendering`() {
    expect
    failureMessage(BackslashEscapingSpec::class) ==
      """
      |Condition not satisfied:
      |
      |":\":\\" == null
      |         |
      |         false
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/848")
  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#MethodCallExpression invoking static method")
  fun `MethodCallExpression invoking static method`() {
    expect
    failureMessage(JavaStaticMethodCallSpec::class) ==
      """
      |Condition not satisfied:
      |
      |Math.max(a, b) == null
      ||    |   |  |  |
      ||    2   1  2  false
      |class java.lang.Math
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/848")
  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#PropertyExpression")
  fun `PropertyExpression`() {
    expect
    failureMessage(CollectionPropertySpec::class) ==
      """
      |Condition not satisfied:
      |
      |a.empty == true
      || |     |
      || false false
      |[9]
      |
      """.trimMargin()
    failureMessage(JavaStaticFieldSpec::class) ==
      """
      |Condition not satisfied:
      |
      |Integer.MIN_VALUE == null
      ||       |         |
      ||       |         false
      ||       -2147483648
      |class java.lang.Integer
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/847")
  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#PrefixExpression")
  fun `PrefixExpression`() {
    expect
    failureMessage(PrefixIncrementSpec::class) ==
      """
      |Condition not satisfied:
      |
      |++x == null
      ||   |
      |1   false
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/847")
  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#UnaryMinusExpression")
  fun `UnaryMinusExpression`() {
    expect
    failureMessage(UnaryMinusSpec::class) ==
      """
      |Condition not satisfied:
      |
      |-a == null
      ||| |
      ||1 false
      |-1
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/847")
  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#UnaryPlusExpression")
  fun `UnaryPlusExpression`() {
    expect
    failureMessage(UnaryPlusSpec::class) ==
      """
      |Condition not satisfied:
      |
      |+a == null
      ||| |
      ||1 false
      |1
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/840")
  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#statically imported enum value")
  fun `statically imported enum value`() {
    expect
    failureMessage(StaticImportEnumSpec::class) ==
      """
      |Condition not satisfied:
      |
      |BLOCKED == null
      |        |
      |        false
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/948")
  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#MethodCallExpression with named arguments")
  fun `MethodCallExpression with named arguments`() {
    expect
    failureMessage(NamedArgumentsCallSpec::class) ==
      """
      |Condition not satisfied:
      |
      |person.eat(what = steak, where = tokyo)
      ||      |          |              |
      |p      false      steak          tokyo
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/843")
  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#ConstructorCallExpression")
  fun `ConstructorCallExpression`() {
    expect
    failureMessage(ConstructorCallSpec::class) ==
      """
      |Condition not satisfied:
      |
      |ArrayList<Int>(a) == null
      ||              |  |
      |[]             1  false
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/843")
  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#ConstructorCallExpression for non-static inner class")
  fun `ConstructorCallExpression for non-static inner class`() {
    expect
    failureMessage(InnerClassConstructorCallSpec::class) ==
      """
      |Condition not satisfied:
      |
      |NonStaticInnerClass() == null
      ||                     |
      |nsi                   false
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/843")
  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#ConstructorCallExpression with named arguments")
  fun `ConstructorCallExpression with named arguments`() {
    expect
    failureMessage(ConstructorNamedArgumentsSpec::class) ==
      """
      |Condition not satisfied:
      |
      |Person2(name = fred, age = fredsAge) == null
      ||              |           |         |
      |p              fred        25        false
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/849")
  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#ClassExpression")
  fun `ClassExpression`() {
    expect
    failureMessage(ClassLiteralSpec::class) ==
      """
      |Condition not satisfied:
      |
      |List::class.java == String::class.java
      ||                |  |
      ||                |  class java.lang.String
      ||                false
      |interface java.util.List
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/849")
  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#ClassExpression with dot-containing comments")
  fun `ClassExpression with dot-containing comments`() {
    expect
    failureMessage(ClassLiteralWithCommentsSpec::class) ==
      """
      |Condition not satisfied:
      |
      |java.util./*.awt.*/List::class.java == java.lang.String::class.java
      |                   |                |            |
      |                   |                false        class java.lang.String
      |                   interface java.util.List
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/849")
  @ResourceLock("TimeZone.default")
  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#instanceof expression")
  fun `instanceof expression`() {
    given
    val defaultTimeZone = TimeZone.getDefault()
    TimeZone.setDefault(TimeZone.getTimeZone("UTC"))

    expect
    failureMessage(TypeCheckSpec::class) ==
      """
      |Condition not satisfied:
      |
      |date is Date
      ||    |  |
      ||    |  class java.sql.Date
      ||    false
      |Thu Jan 01 00:00:00 UTC 1970 (java.util.Date)
      |
      """.trimMargin()

    cleanup
    TimeZone.setDefault(defaultTimeZone)
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/849")
  @ResourceLock("TimeZone.default")
  @MigratedFrom("org.spockframework.smoke.condition.ConditionRendering#ClassExpression with different classes with same name")
  fun `ClassExpression with different classes with same name`() {
    given
    val defaultTimeZone = TimeZone.getDefault()
    TimeZone.setDefault(TimeZone.getTimeZone("UTC"))

    expect
    failureMessage(SameNameClassesSpec::class) ==
      """
      |Condition not satisfied:
      |
      |date.javaClass == Date::class.java
      ||    |         |  |
      ||    |         |  class java.sql.Date
      ||    |         false
      ||    class java.util.Date
      |Thu Jan 01 00:00:00 UTC 1970
      |
      """.trimMargin()

    cleanup
    TimeZone.setDefault(defaultTimeZone)
  }
}
