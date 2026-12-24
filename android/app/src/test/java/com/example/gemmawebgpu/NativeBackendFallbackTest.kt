package com.example.gemmawebgpu
import org.junit.Assert.*
import org.junit.Test

class NativeBackendFallbackTest {
    @Test fun gpuSuccessDoesNotUseCpu() {
        val tried = mutableListOf<NativeBackend>()
        val result = initializeWithFallback { tried.add(it); "ready" }
        assertEquals(listOf(NativeBackend.GPU), tried)
        assertEquals(NativeBackend.GPU, result.backend)
        assertEquals("ready", result.value)
    }
    @Test fun gpuFailureFallsBackToCpu() {
        val tried = mutableListOf<NativeBackend>()
        val result = initializeWithFallback {
            tried.add(it)
            if (it == NativeBackend.GPU) error("Failed to create engine")
            "ready"
        }
        assertEquals(listOf(NativeBackend.GPU, NativeBackend.CPU), tried)
        assertEquals(NativeBackend.CPU, result.backend)
    }
    @Test fun cpuPreferenceAvoidsRetryingGpu() {
        val tried = mutableListOf<NativeBackend>()
        val result = initializeWithFallback(true) { tried.add(it); "ready" }
        assertEquals(listOf(NativeBackend.CPU), tried)
        assertEquals(NativeBackend.CPU, result.backend)
    }
    @Test fun bothFailureReportsCpuAndPreservesGpuFailure() {
        try {
            initializeWithFallback { error(it.name) }
            fail("Expected exception")
        } catch (failure: IllegalStateException) {
            assertEquals("CPU", failure.message)
            assertEquals("GPU", failure.suppressed.single().message)
        }
    }
}
