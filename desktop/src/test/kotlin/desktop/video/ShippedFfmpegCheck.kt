package desktop.video

import desktop.player.FfmpegAudioDecoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * FFmpeg as the app ships it (build.gradle.kts's ffmpegNatives: no filters, devices or command-line programs): it
 * loads, decodes a picture and a sound. In the normal test run (the whole natives jar) only the decoding is checked;
 * `shippedFfmpegTest` runs it with the trimmed jar alone, on the clips the tests made, and checks what was left out.
 */
class ShippedFfmpegCheck {
    private val shipped = System.getProperty("prism.shippedNatives") == "true"
    private val media = File(System.getProperty("prism.data") ?: "build/test-data", "test-media")

    /** A clip the tests made (in the shipped check there is no ffmpeg.exe to make one). */
    private fun clip(name: String, make: () -> File): File = if (shipped) File(media, name).also { assertTrue("made by the tests: $it", it.isFile) } else make()

    @Test
    fun theShippedPartsLoadAndDecode() {
        if (shipped) {
            val platform = org.bytedeco.javacpp.Loader.getPlatform()
            val dir = "org/bytedeco/ffmpeg/$platform/"
            val linux = platform.startsWith("linux-")
            fun lib(name: String, version: Int) = if (linux) "lib$name.so.$version" else "$name-$version.dll"
            val exe = if (linux) "" else ".exe"
            for (gone in listOf("ffmpeg$exe", "ffprobe$exe", lib("avfilter", 11), lib("avdevice", 62),
                System.mapLibraryName("jniavfilter"), System.mapLibraryName("jniavdevice"))) {
                assertNull("$gone is left out", javaClass.classLoader.getResource(dir + gone))
            }
            for (kept in listOf(lib("avcodec", 62), lib("avformat", 62), lib("avutil", 60), lib("swscale", 9), lib("swresample", 6))) {
                assertNotNull("$kept ships", javaClass.classLoader.getResource(dir + kept))
            }
        }
        assertTrue(Ffmpeg.ready())
        VideoStream(VideoSource.Link(clip("clip.mp4") { TestMedia.mp4 }.absolutePath), hardware = false).use { v ->
            var frames = 0
            val until = System.currentTimeMillis() + 10_000
            while (frames < 10 && System.currentTimeMillis() < until) {
                v.failure?.let { throw AssertionError("decoder failed", it) }
                val f = v.take(0) ?: run { Thread.sleep(5); null } ?: continue
                frames++; v.recycle(f)
            }
            assertEquals(10, frames)
        }
        FfmpegAudioDecoder(clip("tone.aac") { TestMedia.adtsTone }.absolutePath).use { d -> assertNotNull(d.read()) }
    }
}
