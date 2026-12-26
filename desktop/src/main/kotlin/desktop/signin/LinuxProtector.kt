package desktop.signin

import desktop.data.DesktopPaths
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.Path
import java.nio.file.attribute.PosixFilePermissions
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Gaming Mode can start without an unlocked desktop keyring. Keep a random key in the user's private config
 * directory, outside the data folder. Anyone able to read both directories can open the saved accounts.
 */
internal class LinuxProtector(
    purpose: String,
    private val keyFile: Path = DesktopPaths.linuxConfigDir.toPath().resolve("accounts.key"),
) : Protector {
    private val context = "Prism desktop · $purpose".toByteArray()

    override fun protect(plain: ByteArray): ByteArray {
        if (Files.notExists(keyFile, NOFOLLOW_LINKS)) createKey()
        val iv = ByteArray(12).also(random::nextBytes)
        return iv + cipher(Cipher.ENCRYPT_MODE, iv).doFinal(plain)
    }

    override fun unprotect(sealed: ByteArray): ByteArray? = runCatching {
        cipher(Cipher.DECRYPT_MODE, sealed.copyOfRange(0, 12)).doFinal(sealed, 12, sealed.size - 12)
    }.getOrNull()

    private fun cipher(mode: Int, iv: ByteArray): Cipher {
        check(Files.isRegularFile(keyFile, NOFOLLOW_LINKS) && Files.getPosixFilePermissions(keyFile) == privateFile)
        val key = Files.readAllBytes(keyFile)
        check(key.size == 32)
        return Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(mode, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv))
            updateAAD(context)
        }
    }

    private fun createKey() {
        Files.createDirectories(keyFile.parent, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rwx------")))
        val tmp = Files.createTempFile(keyFile.parent, ".key-", null, PosixFilePermissions.asFileAttribute(privateFile))
        try {
            Files.write(tmp, ByteArray(32).also(random::nextBytes))
            // Publish only a complete key, without replacing one another service just created.
            Files.createLink(keyFile, tmp)
        } catch (_: FileAlreadyExistsException) {
            // Use the winner's key.
        } finally {
            Files.deleteIfExists(tmp)
        }
    }

    private companion object {
        val privateFile = PosixFilePermissions.fromString("rw-------")
        val random = SecureRandom()
    }
}
