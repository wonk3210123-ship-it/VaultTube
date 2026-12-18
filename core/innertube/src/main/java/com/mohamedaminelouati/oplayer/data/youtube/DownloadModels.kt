package com.mohamedaminelouati.oplayer.data.youtube

enum class DownloadKind { VIDEO, AUDIO }

data class DownloadOption(
    val kind: DownloadKind,
    val label: String,
    val url: String,
    val suffix: String,
    val mime: String,
    val audioUrl: String? = null,
    val audioSuffix: String? = null,
    val height: Int = 0,
    val codec: String? = null,
    val estimatedBytes: Long = 0L,
)
