package desktop.video

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The FFmpeg Prism ships is the LGPL build (GPL-3.0-compatible), never one with GPL-only or non-free parts (no x264,
 * x265, FDK-AAC), and only the host x64 natives are on the classpath.
 */
class FfmpegLicenseTest {
    @Test
    fun theLgplBuild() {
        assertEquals("LGPL version 3 or later", Ffmpeg.license())
        val conf = Ffmpeg.configuration()
        assertFalse(conf, conf.contains("--enable-gpl"))
        assertFalse(conf, conf.contains("--enable-nonfree"))
        for (gplOnly in listOf("libx264", "libx265", "libfdk", "libxvid", "librubberband", "frei0r")) assertFalse(gplOnly, conf.contains(gplOnly))
    }

    @Test
    fun onlyHostNatives() {
        val jars = System.getProperty("java.class.path").split(java.io.File.pathSeparator).map { java.io.File(it).name }
        val natives = jars.filter { it.startsWith("ffmpeg-") || it.startsWith("javacpp-") }
        val platform = org.bytedeco.javacpp.Loader.getPlatform()
        for (lib in listOf("ffmpeg", "javacpp")) {
            assertTrue(natives.toString(), natives.any { it.startsWith("$lib-") && it.endsWith("-$platform.jar") })
        }
        assertFalse("no GPL build: $natives", natives.any { it.contains("-gpl") })
        for (other in listOf("linux", "macosx", "android", "ios", "windows", "windows-x86.jar").filterNot { platform.startsWith(it) }) assertFalse("$other: $natives", natives.any { it.contains(other) })
    }

    @Test
    fun nativesUnpackIntoTheDataFolderNotTheHome() {
        Ffmpeg.require()
        val cache = System.getProperty("org.bytedeco.javacpp.cachedir")
        assertTrue(cache, cache.startsWith(System.getProperty("prism.data")))
    }
}
