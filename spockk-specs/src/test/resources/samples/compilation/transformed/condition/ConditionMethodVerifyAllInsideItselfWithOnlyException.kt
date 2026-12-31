@org.spockframework.runtime.model.SpecMetadata(filename = "ConditionMethodVerifyAllInsideItselfWithOnlyException.kt", line = 1)
class ConditionMethodVerifyAllInsideItselfWithOnlyException : spock.lang.Specification() {
  @org.spockframework.runtime.model.FeatureMetadata(
    ordinal = 0,
    name = "some feature",
    line = 2,
    parameterNames = [],
    blocks = [org.spockframework.runtime.model.BlockMetadata(
      org.spockframework.runtime.model.BlockKind.EXPECT,
      [""]
    )]
  )
  fun `$spock_feature_0_0`() {
    val `$spock_valueRecorder` : org.spockframework.runtime.ValueRecorder = org.spockframework.runtime.ValueRecorder()
    val `$spock_errorCollector` : org.spockframework.runtime.ErrorCollector =
      org.spockframework.runtime.ErrorRethrower.INSTANCE
    org.spockframework.runtime.SpockRuntime.callBlockEntered(this, 0)
    io.github.pshevche.spockk.lang.verifyAll(listOf("")) {
      val `$spock_verifyAllErrorCollector` : org.spockframework.runtime.ErrorCollector = org.spockframework.runtime.ErrorCollector()
      try {
        try {
          io.github.pshevche.spockk.lang.verifyAll(listOf("")) {
            throw java.lang.Exception("foo")
          }
        }
        catch (`$spock_condition_throwable` : Throwable) {
          org.spockframework.runtime.SpockRuntime.groupConditionFailedWithException(`$spock_verifyAllErrorCollector`,
            `$spock_condition_throwable`)
        }
      }
      finally {
        `$spock_verifyAllErrorCollector`.validateCollectedErrors()
      }
    }
    org.spockframework.runtime.SpockRuntime.callBlockExited(this, 0)
  }
}
