package app.lockleaf

import android.app.Application
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import app.lockleaf.pdf.PdfLocker
import app.lockleaf.pdf.PdfState
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class MainViewModelTest {

    @get:Rule val tmp = TemporaryFolder()
    private val dispatcher = UnconfinedTestDispatcher()
    private lateinit var vm: MainViewModel

    @Before fun setUp() {
        Dispatchers.setMain(dispatcher)
        vm = MainViewModel(ApplicationProvider.getApplicationContext<Application>(), dispatcher)
    }

    @After fun tearDown() = Dispatchers.resetMain()

    private fun pdf(name: String = "report.pdf"): File = tmp.newFile(name).also { f ->
        PDDocument().use { it.addPage(PDPage()); it.save(f) }
    }

    @Test fun `opening a plain pdf shows it as open`() {
        vm.open(Uri.fromFile(pdf()))
        val ready = vm.state.value.screen as Screen.Ready
        assertEquals("report.pdf", ready.doc.name)
        assertEquals(PdfState.Open(1), ready.doc.state)
    }

    @Test fun `sealing produces a locked copy named -locked`() {
        vm.open(Uri.fromFile(pdf()))
        vm.seal("secret")
        val done = vm.state.value.screen as Screen.Done
        assertTrue(done.sealed)
        assertEquals("report-locked.pdf", done.output.name)
        assertEquals(PdfState.Sealed, PdfLocker.inspect(done.output))
    }

    @Test fun `wrong password keeps the user on the form and counts attempts`() {
        val locked = tmp.newFile("locked.pdf")
        PdfLocker.lock(pdf(), locked, "right")
        vm.open(Uri.fromFile(locked))
        vm.unseal("wrong")
        vm.unseal("wrong again")
        assertEquals(2, (vm.state.value.screen as Screen.Ready).wrongAttempts)

        vm.unseal("right")
        val done = vm.state.value.screen as Screen.Done
        assertEquals("locked-unlocked.pdf", done.output.name)
    }

    @Test fun `non-pdf goes back to empty with a message`() {
        val junk = tmp.newFile("notes.pdf").apply { writeText("not a pdf") }
        vm.open(Uri.fromFile(junk))
        assertEquals(Screen.Empty, vm.state.value.screen)
        assertNotNull(vm.state.value.message)
    }

    @Test fun `saving copies the output to the chosen location`() {
        vm.open(Uri.fromFile(pdf()))
        vm.seal("secret")
        val target = tmp.newFile("saved.pdf")
        vm.saveTo(Uri.fromFile(target))
        assertEquals(PdfState.Sealed, PdfLocker.inspect(target))
        assertEquals("Saved.", vm.state.value.message)
    }

    @Test fun `output names strip previous suffixes`() {
        assertEquals("a-locked.pdf", MainViewModel.outputName("a-unlocked.pdf", sealed = true))
        assertEquals("a-unlocked.pdf", MainViewModel.outputName("a-locked.PDF", sealed = false))
    }
}
