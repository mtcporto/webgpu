package com.example.gemmawebgpu

internal enum class NativeBackend { GPU, CPU }
internal data class NativeInitialization<T>(val backend: NativeBackend, val value: T)

/** Model download is outside these attempts; only engine creation/initialization is retried. */
internal fun <T> initializeWithFallback(
    preferCpu: Boolean = false,
    initialize: (NativeBackend) -> T,
): NativeInitialization<T> {
    if (preferCpu) return NativeInitialization(NativeBackend.CPU, initialize(NativeBackend.CPU))
    val gpuFailure: Exception
    try {
        return NativeInitialization(NativeBackend.GPU, initialize(NativeBackend.GPU))
    } catch (failure: Exception) {
        gpuFailure = failure
    }
    try {
        return NativeInitialization(NativeBackend.CPU, initialize(NativeBackend.CPU))
    } catch (failure: Exception) {
        failure.addSuppressed(gpuFailure)
        throw failure
    }
}
