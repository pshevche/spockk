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

import io.github.pshevche.spockk.lang.expect
import org.spockframework.mock.MockUtil
import spock.lang.Specification

abstract class InheritedMockFieldBase : Specification() {
  var list: List<*> = Mock(List::class.java)
}

class InheritedMockFieldSpec : InheritedMockFieldBase() {
  fun `mock-initialized field in superclass keeps accessors`() {
    expect
    MockUtil().isMock(list)
  }
}

abstract class InheritedMockValFieldBase : Specification() {
  val list: List<*> = Mock(List::class.java)
}

class InheritedMockValFieldSpec : InheritedMockValFieldBase() {
  fun `mock-initialized val field in superclass keeps accessors`() {
    expect
    MockUtil().isMock(list)
  }
}
