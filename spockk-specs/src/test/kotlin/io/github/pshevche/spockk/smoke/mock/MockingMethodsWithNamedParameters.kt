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

package io.github.pshevche.spockk.smoke.mock

import io.github.pshevche.spockk.fixtures.coverage.MigratedFrom
import io.github.pshevche.spockk.lang.Mock
import io.github.pshevche.spockk.lang.then
import io.github.pshevche.spockk.lang.times
import io.github.pshevche.spockk.lang.`when`
import spock.lang.Specification

/**
 * Original spec exercises Groovy's syntax sugar for specifying a Map argument either as an explicit map or as flat named parameters.
 * There is no equivalent syntax in Kotlin, so we exercise the Kotlin's named arguments syntax, which is a bit different.
 */
class MockingMethodsWithNamedParameters : Specification() {

  @MigratedFrom("org.spockframework.smoke.mock.MockingMethodsWithNamedParameters#basic usage")
  fun `basic usage`() {
    val collaborator = Mock(NamedParametersCollaborator::class.java)

    `when`
    collaborator.method(arg2 = 2, arg1 = 1)

    then
    1 * collaborator.method(1, 2)
  }
}

interface NamedParametersCollaborator {
  fun method(arg1: Int = 0, arg2: Int = 0)
}
