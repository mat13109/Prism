package desktop.signin

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermissions

class LinuxProtectorTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun theKeyIsPrivateAndPersistsAcrossRuns() {
        assumeTrue(System.getProperty("os.name") == "Linux")
        val key = tmp.root.toPath().resolve("config/accounts.key")
        val plain = "example".toByteArray()
        val sealed = LinuxProtector("sign-in", key).protect(plain)
        assertEquals("rw-------", PosixFilePermissions.toString(Files.getPosixFilePermissions(key)))
        assertArrayEquals(plain, LinuxProtector("sign-in", key).unprotect(sealed))
        assertNull(LinuxProtector("pairings", key).unprotect(sealed))
        Files.setPosixFilePermissions(key, PosixFilePermissions.fromString("rw-r--r--"))
        assertNull(LinuxProtector("sign-in", key).unprotect(sealed))
        assertThrows(IllegalStateException::class.java) { LinuxProtector("sign-in", key).protect(plain) }
    }
}
