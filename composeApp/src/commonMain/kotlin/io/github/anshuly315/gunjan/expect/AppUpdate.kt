package io.github.anshuly315.gunjan.expect

import com.maxrave.domain.data.model.update.UpdateFile

/** The file of a release that fits this device, or null when it has none or can't install one itself. */
expect fun updateFileFor(files: List<UpdateFile>): UpdateFile?

/**
 * Downloads [file], checks it and opens the system's install question.
 * Returns null once that question is open, otherwise what the user should know.
 */
expect suspend fun downloadAndInstall(
    file: UpdateFile,
    onProgress: (Float) -> Unit,
): String?
