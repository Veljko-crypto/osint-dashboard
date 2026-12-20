package com.ptbox.osint.dto

import com.ptbox.osint.model.ScanStatus
import com.ptbox.osint.model.ScanTool
import java.time.Instant

data class ScanSummaryResponse(
    val id: Long,
    val domain: String,
    val tool: ScanTool,
    val status: ScanStatus,
    val createdAt: Instant,
    val startedAt: Instant?,
    val finishedAt: Instant?,
    val subdomainCount: Int,
    val emailCount: Int
)
