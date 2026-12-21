package io.github.anshuly315.gunjan.visualizer

import android.content.Context

/** One bundled preset: its group (the folder it sits in) and file. */
data class VisualizerPreset(
    val group: String,
    val file: String,
) {
    val name: String get() = file.removeSuffix(".milk")
    internal val assetPath: String get() = "$ROOT/$group/$file"

    internal companion object {
        const val ROOT = "visualizer"
    }
}

object VisualizerPresets {
    @Volatile
    private var cached: List<VisualizerPreset>? = null

    /** Every bundled preset, grouped as the pack groups them, in a stable order. */
    fun all(context: Context): List<VisualizerPreset> =
        cached ?: run {
            val assets = context.assets
            val list =
                (assets.list(VisualizerPreset.ROOT) ?: emptyArray()).sorted().flatMap { group ->
                    (assets.list("${VisualizerPreset.ROOT}/$group") ?: emptyArray())
                        .filter { it.endsWith(".milk") }
                        .sorted()
                        .map { VisualizerPreset(group, it) }
                }
            cached = list
            list
        }

    internal fun read(
        context: Context,
        preset: VisualizerPreset,
    ): String? =
        try {
            // MilkDrop files are 8-bit text from the Windows era; Latin-1 maps every byte.
            context.assets.open(preset.assetPath).use { String(it.readBytes(), Charsets.ISO_8859_1) }
        } catch (_: Exception) {
            null
        }
}
