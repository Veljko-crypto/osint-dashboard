package com.ptbox.osint.dto

data class ScanDetailsResponse(
    val id: Long,
    val domain: String,
    val tool: String,
    val status: String,
    val createdAt: String,
    val startedAt: String?,
    val finishedAt: String?,
    val subdomains: List<String>,
    val emails: List<String>,
    val rawOutput: String?
)
