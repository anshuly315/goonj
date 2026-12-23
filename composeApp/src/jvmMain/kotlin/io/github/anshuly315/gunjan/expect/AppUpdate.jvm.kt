package io.github.anshuly315.gunjan.expect

import com.maxrave.domain.data.model.update.UpdateFile

// Desktop keeps opening the releases page.
actual fun updateFileFor(files: List<UpdateFile>): UpdateFile? = null

actual suspend fun downloadAndInstall(
    file: UpdateFile,
    onProgress: (Float) -> Unit,
): String? = "Updates are installed from the releases page on this device"
