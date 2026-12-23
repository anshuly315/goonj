package com.maxrave.domain.data.model.update

data class UpdateData(
    val tagName: String,
    val releaseTime: String?,
    val body: String,
    val files: List<UpdateFile> = emptyList(),
) {
    /** Goonj's releases are tagged "build-125". Null for any other tag. */
    val build: Int? get() = tagName.removePrefix("build-").toIntOrNull()?.takeIf { tagName.startsWith("build-") }
}

/** One downloadable file of a release. [sha256] is what the finished download has to add up to. */
data class UpdateFile(
    val name: String,
    val url: String,
    val size: Long,
    val sha256: String,
)
