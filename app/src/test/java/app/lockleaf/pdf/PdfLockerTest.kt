package app.lockleaf.pdf

import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.encryption.AccessPermission
import com.tom_roush.pdfbox.pdmodel.encryption.StandardProtectionPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class PdfLockerTest {

    @get:Rule val tmp = TemporaryFolder()

    private fun plainPdf(pages: Int = 2): File = tmp.newFile("plain.pdf").also { f ->
        PDDocument().use { doc -> repeat(pages) { doc.addPage(PDPage()) }; doc.save(f) }
    }

    @Test fun `plain pdf is open with page count`() {
        assertEquals(PdfState.Open(2), PdfLocker.inspect(plainPdf()))
    }

    @Test fun `lock then unlock round-trips`() {
        val locked = tmp.newFile("locked.pdf")
        PdfLocker.lock(plainPdf(3), locked, "hunter2")
        assertEquals(PdfState.Sealed, PdfLocker.inspect(locked))

        val unlocked = tmp.newFile("unlocked.pdf")
        PdfLocker.unlock(locked, unlocked, "hunter2")
        assertEquals(PdfState.Open(3), PdfLocker.inspect(unlocked))
    }

    @Test fun `locked file uses AES-256`() {
        val locked = tmp.newFile("locked.pdf")
        PdfLocker.lock(plainPdf(), locked, "pw")
        PDDocument.load(locked, "pw").use { assertEquals(256, it.encryption.length) }
    }

    @Test fun `unicode passwords work`() {
        val locked = tmp.newFile("locked.pdf")
        PdfLocker.lock(plainPdf(), locked, "Grüße-🔑-密码")
        PdfLocker.unlock(locked, tmp.newFile("out.pdf"), "Grüße-🔑-密码")
    }

    @Test fun `wrong password is reported`() {
        val locked = tmp.newFile("locked.pdf")
        PdfLocker.lock(plainPdf(), locked, "right")
        assertThrows(WrongPasswordException::class.java) {
            PdfLocker.unlock(locked, tmp.newFile("out.pdf"), "wrong")
        }
    }

    @Test fun `owner-only restrictions are detected and removable without password`() {
        val restricted = tmp.newFile("restricted.pdf")
        PDDocument().use { doc ->
            doc.addPage(PDPage())
            doc.protect(StandardProtectionPolicy("owner", "", AccessPermission().apply { setCanPrint(false) }))
            doc.save(restricted)
        }
        assertEquals(PdfState.Restricted(1), PdfLocker.inspect(restricted))

        val out = tmp.newFile("out.pdf")
        PdfLocker.unlock(restricted, out, "")
        assertEquals(PdfState.Open(1), PdfLocker.inspect(out))
    }

    @Test fun `garbage is not a pdf`() {
        val junk = tmp.newFile("junk.pdf").apply { writeText("hello, not a pdf") }
        assertThrows(NotAPdfException::class.java) { PdfLocker.inspect(junk) }
    }

    @Test fun `empty password is rejected when locking`() {
        assertThrows(IllegalArgumentException::class.java) {
            PdfLocker.lock(plainPdf(), tmp.newFile("x.pdf"), "")
        }
    }
}
