package app.lockleaf.pdf

import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.encryption.AccessPermission
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException
import com.tom_roush.pdfbox.pdmodel.encryption.StandardProtectionPolicy
import java.io.File

/** What we know about a PDF before acting on it. */
sealed interface PdfState {
    val pageCount: Int?

    /** No encryption at all. Can be sealed. */
    data class Open(override val pageCount: Int) : PdfState

    /** Encrypted with an owner password only: opens freely but has restrictions. Can be unsealed without a password. */
    data class Restricted(override val pageCount: Int) : PdfState

    /** Needs a password to open. Page count is unknown until unlocked. */
    data object Sealed : PdfState {
        override val pageCount: Int? = null
    }
}

class WrongPasswordException : Exception("Wrong password")
class NotAPdfException(cause: Throwable) : Exception("Not a readable PDF", cause)

/**
 * Adds or removes PDF passwords. Works on files so PdfBox can use random access
 * and temp-file buffering instead of holding large documents in memory.
 */
object PdfLocker {

    fun inspect(file: File): PdfState = try {
        load(file, "").use { doc ->
            if (doc.isEncrypted) PdfState.Restricted(doc.numberOfPages) else PdfState.Open(doc.numberOfPages)
        }
    } catch (e: InvalidPasswordException) {
        PdfState.Sealed
    }

    /** Encrypts [input] with AES-256 so that [password] is required to open it. */
    fun lock(input: File, output: File, password: String) {
        require(password.isNotEmpty()) { "Password must not be empty" }
        load(input, "").use { doc ->
            check(!doc.isEncrypted) { "Document is already encrypted" }
            val policy = StandardProtectionPolicy(password, password, AccessPermission()).apply {
                encryptionKeyLength = 256
            }
            doc.protect(policy)
            doc.save(output)
        }
    }

    /** Removes all security from [input]. [password] may be empty for owner-password-only files. */
    fun unlock(input: File, output: File, password: String) {
        val doc = try {
            load(input, password)
        } catch (e: InvalidPasswordException) {
            throw WrongPasswordException()
        }
        doc.use {
            it.isAllSecurityToBeRemoved = true
            it.save(output)
        }
    }

    private fun load(file: File, password: String): PDDocument = try {
        PDDocument.load(file, password, MemoryUsageSetting.setupMixed(32L * 1024 * 1024))
    } catch (e: InvalidPasswordException) {
        throw e
    } catch (e: java.io.IOException) {
        throw NotAPdfException(e)
    }
}
