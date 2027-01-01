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
import io.github.pshevche.spockk.fixtures.runtime.EngineTestKitUtils.execute
import io.github.pshevche.spockk.fixtures.runtime.samples.featuremethods.OriginalNameSpec
import io.github.pshevche.spockk.fixtures.runtime.samples.featuremethods.SpecialCharactersNameSpec
import io.github.pshevche.spockk.lang.expect
import io.github.pshevche.spockk.lang.given
import io.github.pshevche.spockk.lang.then
import io.github.pshevche.spockk.lang.`when`
import org.junit.platform.engine.discovery.DiscoverySelectors.selectClass
import spock.lang.PendingFeature
import spock.lang.Specification

class FeatureMethods : Specification() {

  @PendingFeature(reason = "https://github.com/pshevche/spockk/issues/1184")
  @MigratedFrom("org.spockframework.smoke.FeatureMethods#cannot be called from user code")
  fun `cannot be called from user code`() {
    `when`
    featureMethod()

    then
    thrown(NoSuchMethodError::class.java)
  }

  @MigratedFrom("org.spockframework.smoke.FeatureMethods#don't make it into the class file with their original name")
  fun `don't make it into the class file with their original name`() {
    given
    val declaredMethodNames = javaClass.declaredMethods.map { it.name }

    expect
    "featureMethod" !in declaredMethodNames
  }

  @MigratedFrom("org.spockframework.smoke.FeatureMethods#are nevertheless reported with their original name")
  fun `are nevertheless reported with their original name`() {
    `when`
    val events = execute(selectClass(OriginalNameSpec::class.java))

    then
    events.started().list()[0].testDescriptor.displayName == "original name"
    events.finished().list()[0].testDescriptor.displayName == "original name"
  }

  @MigratedFrom("org.spockframework.smoke.FeatureMethods#can.have?names#con/tain!ing~any`char(act \\\\ers?!")
  fun `canhave?names#contain!ing~anychar(act ers?!`() {
    expect
    true
  }

  @MigratedFrom("org.spockframework.smoke.FeatureMethods#can have names containing any characters in embedded specs")
  fun `can have names containing any characters in embedded specs`() {
    `when`
    val events = execute(selectClass(SpecialCharactersNameSpec::class.java))

    then
    events.started().list()[0].testDescriptor.displayName == "canhave?names#contain!ing~anychar(act ers?!"
    events.finished().list()[0].testDescriptor.displayName == "canhave?names#contain!ing~anychar(act ers?!"
  }

  fun featureMethod() {
    expect
    true
  }
}
