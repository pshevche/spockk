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

package io.github.pshevche.spockk.fixtures.runtime

import org.junit.platform.engine.DiscoverySelector
import org.junit.platform.engine.TestExecutionResult
import org.junit.platform.engine.discovery.DiscoverySelectors.selectClass
import org.junit.platform.launcher.PostDiscoveryFilter
import org.junit.platform.testkit.engine.EngineExecutionResults
import org.junit.platform.testkit.engine.EngineTestKit
import org.junit.platform.testkit.engine.Events
import kotlin.reflect.KClass

object EngineTestKitUtils {
  fun execute(vararg selectors: DiscoverySelector): Events =
    EngineTestKit.engine("spock").selectors(*selectors).execute().testEvents().debug()

  fun execute(selector: DiscoverySelector, filter: PostDiscoveryFilter): Events =
    EngineTestKit.engine("spock").selectors(selector).filters(filter).execute().testEvents().debug()

  fun failureMessage(clazz: KClass<*>): String =
    execute(selectClass(clazz.java)).failed().list().single()
      .getRequiredPayload(TestExecutionResult::class.java)
      .throwable.orElseThrow().message ?: ""

  fun executeAll(vararg selectors: DiscoverySelector): EngineExecutionResults =
    EngineTestKit.engine("spock").selectors(*selectors).execute()

  fun executeAndCollectFailures(selector: DiscoverySelector): List<Throwable> =
    executeAll(selector)
      .allEvents()
      .finished()
      .list()
      .mapNotNull { it.getPayload(TestExecutionResult::class.java).flatMap { r -> r.throwable }.orElse(null) }
}
