package desktop.sing

import ai.onnxruntime.OrtEnvironment
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.zip.ZipFile

/** ONNX Runtime as the desktop carries it: only the host x64 libraries, and it starts from them (no model, no network). */
class SingEngineTest {
    private val jar: File = File(OrtEnvironment::class.java.protectionDomain.codeSource.location.toURI())

    @Test fun onlyTheHostLibrariesComeWithPrism() {
        val names = ZipFile(jar).use { z -> z.entries().asSequence().map { it.name }.toList() }
        val natives = names.filter { it.startsWith("ai/onnxruntime/native/") && !it.endsWith("/") }
        val platform = if (System.getProperty("os.name") == "Linux") "linux-x64" else "win-x64"
        val dir = "ai/onnxruntime/native/$platform/"
        assertTrue("engine: $natives", dir + System.mapLibraryName("onnxruntime") in natives)
        assertTrue("Java bridge: $natives", dir + System.mapLibraryName("onnxruntime4j_jni") in natives)
        assertTrue("unexpected platform: $natives", natives.all { it.startsWith(dir) })
        assertTrue("the Java classes are all there", names.count { it.endsWith(".class") } > 50)
        assertFalse("no signature files (it's repacked): $names", names.any { Regex("META-INF/[^/]+\\.(SF|DSA|RSA|EC)").matches(it) })
    }

    @Test fun theEngineStartsFromThem() {
        val env = OrtNetworks.environment()
        assertNotNull(env)
        assertTrue(OrtEnvironment.getAvailableProviders().isNotEmpty())
    }
}
