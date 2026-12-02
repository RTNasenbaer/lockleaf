package app.lockleaf.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.lockleaf.Doc
import app.lockleaf.Screen
import app.lockleaf.UiState
import app.lockleaf.pdf.PdfState
import app.lockleaf.ui.theme.LocalPalette
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun LockleafScreen(
    state: UiState,
    onPick: () -> Unit,
    onSeal: (String) -> Unit,
    onUnseal: (String) -> Unit,
    onSave: (suggestedName: String) -> Unit,
    onShare: () -> Unit,
    onReset: () -> Unit,
    onMessageShown: () -> Unit,
) {
    val snackbar = remember { SnackbarHostState() }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val showHint: () -> Unit = { scope.launch { snackbar.currentSnackbarData?.dismiss(); snackbar.showSnackbar("Press and hold to confirm.") } }

    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); onMessageShown() }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Wordmark()
            Spacer(Modifier.height(40.dp))
            AnimatedContent(
                targetState = state.screen,
                contentKey = { it::class },
                transitionSpec = {
                    (fadeIn(tween(260)) + slideInVertically(tween(320, easing = FastOutSlowInEasing)) { it / 12 })
                        .togetherWith(fadeOut(tween(160)))
                },
                label = "screen",
            ) { screen ->
                when (screen) {
                    Screen.Empty -> EmptyScreen(onPick)
                    Screen.Loading -> LoadingScreen()
                    is Screen.Ready -> ReadyScreen(screen, onSeal, onUnseal, onPick, showHint)
                    is Screen.Done -> DoneScreen(screen, onSave, onShare, onReset)
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp))
    }
}

@Composable
private fun Wordmark() {
    val p = LocalPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Seal(p.wax, p.waxDeep, p.paper, Modifier.size(26.dp))
        Spacer(Modifier.width(10.dp))
        Text("Lockleaf", style = MaterialTheme.typography.titleLarge, color = p.ink)
    }
}

@Composable
private fun Headline(title: String, body: String, accent: Color) {
    Text(title, style = MaterialTheme.typography.displayMedium, color = accent)
    Spacer(Modifier.height(10.dp))
    Text(body, style = MaterialTheme.typography.bodyLarge, color = LocalPalette.current.inkSoft)
    Spacer(Modifier.height(28.dp))
}

@Composable
private fun EmptyScreen(onPick: () -> Unit) {
    val p = LocalPalette.current
    Column {
        Headline("Seal or free\nany PDF.", "Add a password to a PDF, or remove one you know.", p.ink)
        DocSheet(
            Modifier
                .clickable(onClickLabel = "Choose a PDF", onClick = onPick)
                .testTag("pick"),
            height = 260.dp,
            showLines = false,
        ) {
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Choose a PDF", style = MaterialTheme.typography.headlineMedium, color = p.ink)
                Spacer(Modifier.height(6.dp))
                Text("or share one to Lockleaf", style = MaterialTheme.typography.bodyMedium, color = p.inkSoft)
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Files never leave this phone. Lockleaf has no internet access.",
            style = MaterialTheme.typography.labelMedium,
            color = p.inkSoft,
        )
    }
}

@Composable
private fun LoadingScreen() {
    val p = LocalPalette.current
    Column {
        Headline("Reading…", "Checking whether this file is sealed.", p.ink)
        DocSheet {
            CircularProgressIndicator(Modifier.align(Alignment.Center), color = p.inkSoft, strokeWidth = 2.dp)
        }
    }
}

private fun formatSize(bytes: Long): String = when {
    bytes >= 1_048_576 -> "%.1f MB".format(bytes / 1_048_576.0)
    bytes >= 1024 -> "${bytes / 1024} KB"
    else -> "$bytes B"
}

private fun metadata(doc: Doc): String {
    val pages = doc.state.pageCount?.let { if (it == 1) "1 page" else "$it pages" } ?: "pages hidden"
    return "$pages · ${formatSize(doc.sizeBytes)}"
}

/** The document card, with a seal that stamps on or cracks off. */
@Composable
private fun DocumentCard(name: String, meta: String, sealed: Boolean, faintSeal: Boolean = false, animateChange: Boolean = false, shakeKey: Int = 0) {
    val p = LocalPalette.current
    val stamp = remember { Animatable(if (animateChange && sealed) 0f else 1f) }
    val crack = remember { Animatable(if (animateChange && !sealed) 0f else if (sealed) 0f else 1f) }
    val shake = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        if (animateChange && sealed) stamp.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow))
        if (animateChange && !sealed) crack.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(shakeKey) {
        if (shakeKey > 0) {
            for (x in listOf(14f, -12f, 9f, -6f, 3f, 0f)) shake.animateTo(x, tween(45))
        }
    }

    DocSheet(Modifier.offset { IntOffset(shake.value.dp.roundToPx(), 0) }) {
        Column(Modifier.padding(start = 24.dp, top = 22.dp, end = 56.dp)) {
            Text("PDF", style = MaterialTheme.typography.labelMedium, color = p.inkSoft)
            Spacer(Modifier.height(6.dp))
            Text(name, style = MaterialTheme.typography.titleLarge, color = p.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Text(
            meta,
            style = MaterialTheme.typography.labelMedium,
            color = p.inkSoft,
            modifier = Modifier.align(Alignment.BottomStart).padding(24.dp),
        )
        val showSeal = sealed || faintSeal || (animateChange && crack.value < 1f)
        if (showSeal) {
            val s = stamp.value
            Seal(
                wax = p.wax, deep = p.waxDeep, hole = p.sheet,
                crack = if (sealed) 0f else crack.value,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 16.dp)
                    .size(96.dp)
                    .graphicsLayer {
                        val scale = 1.8f - 0.8f * s
                        scaleX = scale; scaleY = scale
                        alpha = (if (faintSeal) 0.35f else 1f) * s.coerceIn(0f, 1f)
                        rotationZ = -12f
                    },
            )
        }
    }
}

@Composable
private fun PasswordField(value: String, onValue: (String) -> Unit, label: String, visible: Boolean, onToggle: (() -> Unit)?, error: String? = null, last: Boolean, tag: String) {
    val p = LocalPalette.current
    val focus = LocalFocusManager.current
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = if (last) ImeAction.Done else ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }, onDone = { focus.clearFocus() }),
        trailingIcon = onToggle?.let {
            {
                IconButton(onClick = it) {
                    Icon(if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, if (visible) "Hide password" else "Show password")
                }
            }
        },
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = p.ink, unfocusedBorderColor = p.rule,
            focusedLabelColor = p.ink, cursorColor = p.ink,
        ),
        modifier = Modifier.fillMaxWidth().testTag(tag),
    )
}

@Composable
private fun ReadyScreen(
    screen: Screen.Ready,
    onSeal: (String) -> Unit,
    onUnseal: (String) -> Unit,
    onPick: () -> Unit,
    showHint: () -> Unit,
) {
    val p = LocalPalette.current
    val doc = screen.doc
    var password by rememberSaveable { mutableStateOf("") }
    var repeat by rememberSaveable { mutableStateOf("") }
    var visible by rememberSaveable { mutableStateOf(false) }

    Column {
        when (doc.state) {
            is PdfState.Open -> Headline("Open.", "Anyone can read this file. Choose a password to seal it.", p.ink)
            is PdfState.Sealed -> Headline("Sealed.", "Enter its password to break the seal.", p.wax)
            is PdfState.Restricted -> Headline("Restricted.", "It opens without a password, but printing or copying may be blocked.", p.ink)
        }
        DocumentCard(
            name = doc.name,
            meta = metadata(doc),
            sealed = doc.state is PdfState.Sealed,
            faintSeal = doc.state is PdfState.Restricted,
            shakeKey = screen.wrongAttempts,
        )
        Spacer(Modifier.height(28.dp))

        when (doc.state) {
            is PdfState.Open -> {
                val mismatch = repeat.isNotEmpty() && repeat != password
                PasswordField(password, { password = it }, "New password", visible, { visible = !visible }, last = false, tag = "password")
                Spacer(Modifier.height(8.dp))
                PasswordField(repeat, { repeat = it }, "Repeat password", visible, null, if (mismatch) "Passwords don't match." else null, last = true, tag = "repeat")
                Spacer(Modifier.height(4.dp))
                Text("There is no way to recover a lost password. Keep it somewhere safe.", style = MaterialTheme.typography.bodyMedium, color = p.inkSoft)
                Spacer(Modifier.height(20.dp))
                HoldButton(
                    label = if (screen.working) "Sealing…" else "Hold to seal",
                    color = p.wax, onColor = p.sheet,
                    enabled = !screen.working && password.isNotEmpty() && password == repeat,
                    onTapHint = showHint,
                    onConfirmed = { onSeal(password) },
                    modifier = Modifier.testTag("seal"),
                )
            }
            is PdfState.Sealed -> {
                val error = if (screen.wrongAttempts > 0) "That password didn't open it. Check caps lock and try again." else null
                PasswordField(password, { password = it }, "Password", visible, { visible = !visible }, error, last = true, tag = "password")
                Spacer(Modifier.height(20.dp))
                HoldButton(
                    label = if (screen.working) "Breaking seal…" else "Hold to break seal",
                    color = p.verdigris, onColor = p.sheet,
                    enabled = !screen.working && password.isNotEmpty(),
                    onTapHint = showHint,
                    onConfirmed = { onUnseal(password) },
                    modifier = Modifier.testTag("unseal"),
                )
            }
            is PdfState.Restricted -> {
                HoldButton(
                    label = if (screen.working) "Removing limits…" else "Hold to remove limits",
                    color = p.verdigris, onColor = p.sheet,
                    enabled = !screen.working,
                    onTapHint = showHint,
                    onConfirmed = { onUnseal("") },
                    modifier = Modifier.testTag("unseal"),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onPick, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Choose another PDF", color = p.inkSoft)
        }
    }
}

@Composable
private fun DoneScreen(screen: Screen.Done, onSave: (String) -> Unit, onShare: () -> Unit, onReset: () -> Unit) {
    val p = LocalPalette.current
    val outName = screen.output.name
    Column {
        if (screen.sealed) {
            Headline("Sealed.", "A locked copy is ready. Your original is unchanged.", p.wax)
        } else {
            Headline("Free.", "An unlocked copy is ready. Your original is unchanged.", p.verdigris)
        }
        DocumentCard(
            name = outName,
            meta = formatSize(screen.output.length()),
            sealed = screen.sealed,
            animateChange = true,
        )
        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { onSave(outName) },
                colors = ButtonDefaults.buttonColors(containerColor = p.ink, contentColor = p.paper),
                modifier = Modifier.weight(1f).height(56.dp).testTag("save"),
            ) { Text("Save copy") }
            OutlinedButton(
                onClick = onShare,
                modifier = Modifier.weight(1f).height(56.dp),
            ) { Text("Share", color = p.ink) }
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onReset, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Start over", color = p.inkSoft)
        }
    }
}
