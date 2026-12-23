package com.maxrave.kotlinytmusicscraper.models.simpmusic

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Asset(
    @SerialName("browser_download_url")
    val browserDownloadUrl: String? = null,
    @SerialName("content_type")
    val contentType: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("download_count")
    val downloadCount: Int? = null,
    @SerialName("id")
    val id: Int? = null,
    @SerialName("label")
    val label: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("node_id")
    val nodeId: String? = null,
    @SerialName("size")
    val size: Int? = null,
    @SerialName("state")
    val state: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null,
    @SerialName("uploader")
    val uploader: Uploader? = null,
    /** "sha256:…", worked out by GitHub when the file was uploaded. */
    @SerialName("digest")
    val digest: String? = null,
    @SerialName("url")
    val url: String? = null,
)