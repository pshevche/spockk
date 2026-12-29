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

package io.github.pshevche.spockk.compilation

import com.google.auto.service.AutoService
import io.github.pshevche.spockk.compilation.collector.SpockkTransformationContextCollector
import io.github.pshevche.spockk.compilation.ir.IrIdentifiers.Spock.SPECIFICATION_FQN
import io.github.pshevche.spockk.compilation.shared.MutableSpockkTransformationContext
import io.github.pshevche.spockk.compilation.transformer.SpockkIrTransformer
import io.github.pshevche.spockk.compilation.transformer.ir.SpockkIrRewriterContext
import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.ir.InternalSymbolFinderAPI
import org.jetbrains.kotlin.ir.declarations.IrModuleFragment
import org.jetbrains.kotlin.ir.visitors.acceptVoid
import org.jetbrains.kotlin.name.ClassId

@AutoService(CompilerPluginRegistrar::class)
@OptIn(ExperimentalCompilerApi::class)
class SpockkCompilerPlugin : CompilerPluginRegistrar() {
  override val pluginId: String
    get() = SpockkCompilerPluginConfig.SPOCKK_COMPILER_PLUGIN_ID

  override val supportsK2: Boolean
    get() = true

  override fun ExtensionStorage.registerExtensions(configuration: CompilerConfiguration) {
    // Kotlin 2.4 changed ExtensionStorage.registerExtension to accept ExtensionPointDescriptor
    // instead of ProjectExtensionDescriptor. Reflection keeps one artifact loadable on 2.3 and 2.4+.
    val descriptor = IrGenerationExtension::class.java.getField("Companion").get(null)
    val registerExtension = ExtensionStorage::class.java.methods.single {
      it.name == "registerExtension" && it.parameterCount == 2
    }
    registerExtension.invoke(this, descriptor, SpockkIrGenerationExtension())
  }

  @OptIn(InternalSymbolFinderAPI::class)
  private class SpockkIrGenerationExtension : IrGenerationExtension {
    override fun generate(moduleFragment: IrModuleFragment, pluginContext: IrPluginContext) {
      if (hasSpockClasses(pluginContext)) {
        val context = MutableSpockkTransformationContext()
        moduleFragment.acceptVoid(SpockkTransformationContextCollector(context, pluginContext.irBuiltIns))
        if (context.hasSpecs()) {
          moduleFragment.transform(
            SpockkIrTransformer(SpockkIrRewriterContext(pluginContext), context.finalized()),
            null
          )
        }
      }
    }

    private fun hasSpockClasses(pluginContext: IrPluginContext): Boolean =
      pluginContext.irBuiltIns.symbolFinder.findClass(ClassId.topLevel(SPECIFICATION_FQN)) != null
  }
}
