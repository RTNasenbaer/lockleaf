package app.lockleaf

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.content.FileProvider
import androidx.core.content.IntentCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.lockleaf.ui.LockleafScreen
import app.lockleaf.ui.theme.LockleafTheme

class MainActivity : ComponentActivity() {

    private val vm: MainViewModel by viewModels()

    private val pick = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(vm::open)
    }
    private val save = registerForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        uri?.let(vm::saveTo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) handle(intent)
        setContent {
            LockleafTheme {
                val state by vm.state.collectAsStateWithLifecycle()
                LockleafScreen(
                    state = state,
                    onPick = { pick.launch(arrayOf("application/pdf")) },
                    onSeal = vm::seal,
                    onUnseal = vm::unseal,
                    onSave = { name -> save.launch(name) },
                    onShare = ::share,
                    onReset = vm::reset,
                    onMessageShown = vm::messageShown,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    /** Files opened or shared from other apps. */
    private fun handle(intent: Intent?) {
        val uri: Uri? = when (intent?.action) {
            Intent.ACTION_VIEW -> intent.data
            Intent.ACTION_SEND -> IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
            else -> null
        }
        uri?.let(vm::open)
    }

    private fun share() {
        val done = vm.state.value.screen as? Screen.Done ?: return
        val uri = FileProvider.getUriForFile(this, "$packageName.files", done.output)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(send, null))
    }
}
