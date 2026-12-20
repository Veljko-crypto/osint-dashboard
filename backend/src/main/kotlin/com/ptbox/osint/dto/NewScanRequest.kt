package com.ptbox.osint.dto

import com.ptbox.osint.model.ScanTool
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class NewScanRequest(
    @field:NotBlank
    val domain: String,

    @field:NotNull
    val tool: ScanTool = ScanTool.THE_HARVESTER,

    val notes: String? = null
)
