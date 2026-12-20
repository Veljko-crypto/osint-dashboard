package com.ptbox.osint.service

import com.ptbox.osint.model.Scan
import com.ptbox.osint.model.ScanTool

interface ScanRunner {
    fun supports(tool: ScanTool): Boolean

    fun runScan(scan: Scan): Scan
}
