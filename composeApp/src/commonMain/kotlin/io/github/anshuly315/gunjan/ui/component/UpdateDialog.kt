package io.github.anshuly315.gunjan.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.maxrave.domain.data.model.update.UpdateData
import com.maxrave.domain.data.model.update.UpdateFile
import io.github.anshuly315.gunjan.expect.downloadAndInstall
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Offers a new build, downloads it here and hands it to the system to install. Music keeps playing until then. */
@Composable
fun UpdateDialog(
    update: UpdateData,
    file: UpdateFile,
    onClose: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var job by remember { mutableStateOf<Job?>(null) }
    var progress by remember { mutableStateOf<Float?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var downloaded by remember { mutableStateOf(false) }
    val busy = progress != null
    AlertDialog(
        // A tap outside must not throw away a half-finished download.
        properties = DialogProperties(dismissOnClickOutside = false, dismissOnBackPress = !busy),
        onDismissRequest = onClose,
        title = { Text("Update to build ${update.build}") },
        text = {
            Column(Modifier.fillMaxWidth()) {
                Text(
                    "${(file.size + 500_000) / 1_000_000} MB download. Your songs and settings stay as they are.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (update.body.isNotBlank()) {
                    Text(
                        update.body.trim(),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 12.dp).heightIn(max = 260.dp).verticalScroll(rememberScrollState()),
                    )
                }
                progress?.let { value ->
                    LinearProgressIndicator(progress = { value }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
                    Text(
                        if (value < 1f) "Downloading, ${(value * 100).toInt()}%" else "Checking the download",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                message?.let { Text(it, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 12.dp)) }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy,
                onClick = {
                    message = null
                    progress = 0f
                    job =
                        scope.launch {
                            try {
                                val problem = downloadAndInstall(file) { progress = it }
                                message = problem
                                downloaded = problem == null || problem.startsWith("Allow")
                            } finally {
                                progress = null
                            }
                        }
                },
            ) { Text(if (downloaded) "Install" else "Update") }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    job?.cancel()
                    onClose()
                },
            ) { Text(if (busy) "Cancel" else "Later") }
        },
    )
}
