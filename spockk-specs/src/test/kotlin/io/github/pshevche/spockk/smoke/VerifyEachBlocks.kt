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

import io.github.pshevche.spockk.fixtures.coverage.MigratedFrom
import io.github.pshevche.spockk.lang.expect
import io.github.pshevche.spockk.lang.given
import io.github.pshevche.spockk.lang.then
import io.github.pshevche.spockk.lang.verifyEach
import io.github.pshevche.spockk.lang.`when`
import org.opentest4j.MultipleFailuresError
import org.spockframework.runtime.SpockAssertionError
import spock.lang.PendingFeature
import spock.lang.Specification

class VerifyEachBlocks : Specification() {

  @MigratedFrom("org.spockframework.smoke.VerifyEachBlocks#verifyEach succeeds")
  fun `verifyEach succeeds`() {
    given
    val range = 1..10

    expect
    verifyEach(range) {
      this > 0
    }
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/812")
  @MigratedFrom("org.spockframework.smoke.VerifyEachBlocks#verifyEach handles a single failed element verification")
  fun `verifyEach handles a single failed element verification`() {
    given
    val range = 1..10

    `when`
    verifyEach(range) {
      this < 10
    }

    then
    val e = thrown(SpockAssertionError::class.java)
    e.message ==
      """
      |Assertions failed for item[9] 10:
      |Condition not satisfied:
      |
      |this < 10
      ||    |
      |10   false
      |
      """.trimMargin()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/812")
  @MigratedFrom("org.spockframework.smoke.VerifyEachBlocks#verifyEach handles multiple failed element verifications")
  fun `verifyEach handles multiple failed element verifications`() {
    given
    val range = 1..10

    `when`
    verifyEach(range) {
      this % 2 == 0
    }

    then
    val e = thrown(MultipleFailuresError::class.java)
    e.message == oddItemFailures()
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/812")
  @MigratedFrom("org.spockframework.smoke.VerifyEachBlocks#rendering of the item can be customized with the namer")
  fun `rendering of the item can be customized with the namer`() {
    given
    val range = 1..10

    `when`
    verifyEach(range, { "int($it)" }) {
      this < 10
    }

    then
    val e = thrown(SpockAssertionError::class.java)
    e.message ==
      """
      |Assertions failed for item[9] int(10):
      |Condition not satisfied:
      |
      |this < 10
      ||    |
      |10   false
      |
      """.trimMargin()
  }

  @MigratedFrom("org.spockframework.smoke.VerifyEachBlocks#verifyEach fails handles exception")
  fun `verifyEach fails handles exception`() {
    given
    val range = 1..10

    `when`
    verifyEach(range) {
      if (this == 5) throw RuntimeException("x == $this").withoutStackTrace()
    }

    then
    val e = thrown(SpockAssertionError::class.java)
    e.message == "Assertions failed for item[4] 5:\njava.lang.RuntimeException: x == 5"
  }

  @MigratedFrom("org.spockframework.smoke.VerifyEachBlocks#verifyEach fails handles exceptions")
  fun `verifyEach fails handles exceptions`() {
    given
    val range = 1..10

    `when`
    verifyEach(range) {
      if (this in 5..6) throw RuntimeException("x == $this").withoutStackTrace()
    }

    then
    val e = thrown(MultipleFailuresError::class.java)
    e.message ==
      "Multiple Failures (2 failures)\n" +
      "\torg.spockframework.runtime.SpockAssertionError: Assertions failed for item[4] 5:\n" +
      "java.lang.RuntimeException: x == 5\n" +
      "\torg.spockframework.runtime.SpockAssertionError: Assertions failed for item[5] 6:\n" +
      "java.lang.RuntimeException: x == 6"
  }

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/1185")
  @MigratedFrom("org.spockframework.smoke.VerifyEachBlocks#verifyEach fails handles nested exceptions")
  fun `verifyEach fails handles nested exceptions`() {
    given
    val range = 1..10

    `when`
    verifyEach(range) {
      checks(this)
    }

    then
    val e = thrown(MultipleFailuresError::class.java)
    e.message ==
      "Multiple Failures (2 failures)\n" +
      "\torg.spockframework.runtime.SpockAssertionError: Assertions failed for item[4] 5:\n" +
      "Condition failed with Exception:\n\nchecks(this)\n|      |\n|      5\n" +
      "java.lang.RuntimeException: x == 5\n\n" +
      "\torg.spockframework.runtime.SpockAssertionError: Assertions failed for item[6] 7:\n" +
      "Condition not satisfied:\n\nx != 7\n| |\n7 false\n"
  }

  private fun oddItemFailures() = buildString {
    append("Multiple Failures (5 failures)")
    for (i in listOf(1, 3, 5, 7, 9)) {
      append("\n\torg.spockframework.runtime.SpockAssertionError: Assertions failed for item[${i - 1}] $i:\n")
      append("Condition not satisfied:\n\nthis % 2 == 0\n|    |   |\n$i    1   false\n")
    }
  }

  private fun checks(x: Int) {
    doCheck(x, ::nestedException)
    doCheck(x, ::nestedAssertion)
  }

  private fun doCheck(x: Int, consumer: (Int) -> Unit) = consumer(x)

  private fun nestedException(x: Int) {
    if (x == 5) throw RuntimeException("x == 5").withoutStackTrace()
  }

  private fun nestedAssertion(x: Int) {
    assert(x != 7)
  }

  private fun <T : Throwable> T.withoutStackTrace(): T = apply { stackTrace = emptyArray() }
}
