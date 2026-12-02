package app.lockleaf

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.lockleaf.pdf.NotAPdfException
import app.lockleaf.pdf.PdfLocker
import app.lockleaf.pdf.PdfState
import app.lockleaf.pdf.WrongPasswordException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class Doc(val name: String, val sizeBytes: Long, val state: PdfState, val file: File)

sealed interface Screen {
    data object Empty : Screen
    data object Loading : Screen
    /** [wrongAttempts] increments on each wrong password so the UI can react to every attempt. */
    data class Ready(val doc: Doc, val working: Boolean = false, val wrongAttempts: Int = 0) : Screen
    data class Done(val doc: Doc, val output: File, val sealed: Boolean) : Screen
}

data class UiState(val screen: Screen = Screen.Empty, val message: String? = null)

class MainViewModel(
    app: Application,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : AndroidViewModel(app) {

    // Needed for the default ViewModelProvider factory.
    constructor(app: Application) : this(app, Dispatchers.IO)

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val inDir get() = File(getApplication<Application>().cacheDir, "in")
    private val outDir get() = File(getApplication<Application>().cacheDir, "out")

    fun open(uri: Uri) {
        _state.value = UiState(Screen.Loading)
        viewModelScope.launch {
            val result = withContext(io) {
                runCatching {
                    inDir.deleteRecursively(); outDir.deleteRecursively(); inDir.mkdirs()
                    val name = displayName(uri)
                    val copy = File(inDir, "source.pdf")
                    val resolver = getApplication<Application>().contentResolver
                    (resolver.openInputStream(uri) ?: error("Cannot read file")).use { input ->
                        copy.outputStream().use { input.copyTo(it) }
                    }
                    Doc(name, copy.length(), PdfLocker.inspect(copy), copy)
                }
            }
            _state.value = result.fold(
                onSuccess = { UiState(Screen.Ready(it)) },
                onFailure = {
                    UiState(Screen.Empty, if (it is NotAPdfException) "That file isn't a PDF we can read." else "Couldn't open that file.")
                },
            )
        }
    }

    fun seal(password: String) = transform(sealed = true) { doc, out -> PdfLocker.lock(doc.file, out, password) }

    fun unseal(password: String) = transform(sealed = false) { doc, out -> PdfLocker.unlock(doc.file, out, password) }

    private fun transform(sealed: Boolean, action: (Doc, File) -> Unit) {
        val ready = _state.value.screen as? Screen.Ready ?: return
        if (ready.working) return
        _state.update { it.copy(screen = ready.copy(working = true)) }
        viewModelScope.launch {
            val result = withContext(io) {
                runCatching {
                    outDir.mkdirs()
                    val out = File(outDir, outputName(ready.doc.name, sealed))
                    action(ready.doc, out)
                    out
                }
            }
            result.fold(
                onSuccess = { _state.value = UiState(Screen.Done(ready.doc, it, sealed)) },
                onFailure = { e ->
                    _state.value = if (e is WrongPasswordException) {
                        UiState(ready.copy(wrongAttempts = ready.wrongAttempts + 1))
                    } else {
                        UiState(ready, "Something went wrong: ${e.message ?: "unknown error"}")
                    }
                },
            )
        }
    }

    /** Copies the finished file to a location the user picked. */
    fun saveTo(target: Uri) {
        val done = _state.value.screen as? Screen.Done ?: return
        viewModelScope.launch {
            val ok = withContext(io) {
                runCatching {
                    getApplication<Application>().contentResolver.openOutputStream(target)!!.use { out ->
                        done.output.inputStream().use { it.copyTo(out) }
                    }
                }.isSuccess
            }
            _state.update { it.copy(message = if (ok) "Saved." else "Couldn't save there. Try another folder.") }
        }
    }

    fun reset() {
        _state.value = UiState()
    }

    fun messageShown() = _state.update { it.copy(message = null) }

    private fun displayName(uri: Uri): String {
        val resolver = getApplication<Application>().contentResolver
        val fromProvider = runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
        val raw = fromProvider ?: uri.lastPathSegment ?: "document.pdf"
        // Names become file names in our cache, so drop anything that looks like a path.
        return raw.substringAfterLast('/').substringAfterLast('\\').ifBlank { "document.pdf" }
    }

    companion object {
        fun outputName(original: String, sealed: Boolean): String {
            val base = original.removeSuffix(".pdf").removeSuffix(".PDF")
                .removeSuffix("-locked").removeSuffix("-unlocked")
            return "$base-${if (sealed) "locked" else "unlocked"}.pdf"
        }
    }
}
