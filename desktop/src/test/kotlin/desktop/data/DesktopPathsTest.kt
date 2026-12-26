package desktop.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DesktopPathsTest {
    @Test
    fun theDataFolderIsLocalAppDataPrism() {
        assertEquals(File("C:\\Users\\someone\\AppData\\Local", "Prism"),
            DesktopPaths.resolve(linux = false, property = null, localAppData = "C:\\Users\\someone\\AppData\\Local", home = "C:\\Users\\someone"))
    }

    @Test
    fun theSystemPropertyWins() {
        assertEquals(File("D:\\elsewhere"), DesktopPaths.resolve(property = "D:\\elsewhere", localAppData = "C:\\x", home = "C:\\y"))
    }

    @Test
    fun withoutLocalAppDataItStaysInTheHomeFolder() {
        assertEquals(File("/home/someone", ".prism"), DesktopPaths.resolve(linux = false, property = null, localAppData = null, home = "/home/someone"))
    }

    @Test
    fun linuxFollowsTheSandboxDataHome() {
        fun dir(xdg: String?, property: String? = null) =
            DesktopPaths.resolve(property, "unused", "/home/deck", linux = true, xdgDataHome = xdg)
        assertEquals(File("/sandbox/data/prism"), dir("/sandbox/data"))
        assertEquals(File("/home/deck/.local/share/prism"), dir(null))
        assertEquals(dir(null), dir("relative"))
        assertEquals(File("/override"), dir("/sandbox/data", "/override"))
    }

    /** The test task points prism.data into the build folder: no test writes to the real one. */
    @Test
    fun testsNeverUseTheRealFolder() {
        val real = System.getenv("LOCALAPPDATA")?.let { File(it, "Prism").canonicalPath }
        val now = DesktopPaths.dataDir.canonicalPath
        assertTrue(now, now.replace('\\', '/').contains("/build/test-data"))
        if (real != null) assertFalse(now.startsWith(real))
        assertEquals(File(DesktopPaths.dataDir, "prism.db"), DesktopPaths.databaseFile)
    }

    /**
     * Uninstalling (and so every update) deletes the whole install folder, so it can't be the data folder or hold it:
     * the installer's default for this app, `%LOCALAPPDATA%\Prism`, is where the library and the sign-in are.
     */
    @Test
    fun theInstallerNeverPutsPrismInItsDataFolder() {
        val build = File("build.gradle.kts").readText()
        val local = File("C:/Users/someone/AppData/Local")
        val named = Regex("""installationPath = "([^"]+)"""").find(build)?.groupValues?.get(1)
        val install = File(local, named ?: Regex("""packageName = "([^"]+)"""").find(build)!!.groupValues[1])
        val data = DesktopPaths.resolve(linux = false, property = null, localAppData = local.path, home = "C:/Users/someone")
        assertFalse("$install is removed on uninstall and holds $data", data.startsWith(install))
        assertFalse("$data holds the program in $install", install.startsWith(data))
    }
}
