package com.ptbox.osint.service

import com.ptbox.osint.model.Scan
import com.ptbox.osint.model.ScanStatus
import com.ptbox.osint.model.ScanTool
import java.time.Instant
import org.springframework.stereotype.Component

@Component
class DemoRunner : ScanRunner {
    override fun supports(tool: ScanTool) = true

    override fun runScan(scan: Scan): Scan = scan.apply {
        startedAt = Instant.now()
        domain = "example.org"
        subdomains = mutableListOf("docs.example.org", "status.example.org")
        emails = mutableListOf("demo@example.org")
        rawOutput = "Synthetic report\ndocs.example.org\nstatus.example.org\ndemo@example.org"
        status = ScanStatus.SUCCESS
        finishedAt = Instant.now()
    }
}
