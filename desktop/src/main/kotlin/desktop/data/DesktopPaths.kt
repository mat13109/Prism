package desktop.data

import java.io.File

/**
 * Prism Desktop keeps its library under XDG_DATA_HOME on Linux and %LOCALAPPDATA% on Windows.
 * The test task sets `prism.data` to isolate both the library and the account key.
 */
object DesktopPaths {
    const val DATA_PROPERTY = "prism.data"

    /** The data folder, made if missing. */
    val dataDir: File get() = resolve().apply { mkdirs() }

    /** The database, the phone's file name (`prism.db`), with its -wal and -shm beside it. */
    val databaseFile: File get() = File(dataDir, "prism.db")

    /** Copies kept before anything replaces the database (a phone library brought in). */
    val keptDir: File get() = File(dataDir, "kept").apply { mkdirs() }

    /** Scratch space (a backup being read), emptied by whoever made it. */
    val workDir: File get() = File(dataDir, "work").apply { mkdirs() }

    /** Flatpak supplies private XDG directories. A relative XDG value is invalid. */
    internal fun resolve(
        property: String? = System.getProperty(DATA_PROPERTY),
        localAppData: String? = System.getenv("LOCALAPPDATA"),
        home: String = System.getProperty("user.home", "."),
        linux: Boolean = System.getProperty("os.name") == "Linux",
        xdgDataHome: String? = System.getenv("XDG_DATA_HOME"),
    ): File = when {
        !property.isNullOrBlank() -> File(property)
        linux -> xdgDir(xdgDataHome, File(home, ".local/share"))
        !localAppData.isNullOrBlank() -> File(localAppData, "Prism")
        else -> File(home, ".prism")
    }

    /** Separate from the library and its backups. Tests and isolated runs keep everything under prism.data. */
    internal val linuxConfigDir: File get() =
        System.getProperty(DATA_PROPERTY)?.takeIf { it.isNotBlank() }?.let { File(it, "config") }
            ?: xdgDir(System.getenv("XDG_CONFIG_HOME"), File(System.getProperty("user.home"), ".config"))

    private fun xdgDir(value: String?, fallback: File) =
        File(value?.let(::File)?.takeIf { it.isAbsolute } ?: fallback, "prism")
}
