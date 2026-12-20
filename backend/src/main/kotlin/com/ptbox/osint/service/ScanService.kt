package com.ptbox.osint.service

import com.ptbox.osint.dto.NewScanRequest
import com.ptbox.osint.dto.ScanDetailsResponse
import com.ptbox.osint.dto.ScanSummaryResponse
import com.ptbox.osint.model.Scan
import com.ptbox.osint.model.ScanStatus
import com.ptbox.osint.repository.ScanRepository
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class ScanService(
    private val repository: ScanRepository,
    private val runners: List<ScanRunner>
) {

    private fun findRunner(tool: com.ptbox.osint.model.ScanTool): ScanRunner =
        runners.firstOrNull { it.supports(tool) }
            ?: throw IllegalArgumentException("No runner registered for tool $tool")

    fun createScan(request: NewScanRequest): ScanSummaryResponse {
        val scan = Scan().apply {
            domain = request.domain.trim()
            tool = request.tool
            status = ScanStatus.PENDING
            createdAt = Instant.now()
        }

        var saved = repository.save(scan)

        val runner = findRunner(saved.tool)

        saved = runner.runScan(saved)
        saved = repository.save(saved)

        return toSummary(saved)
    }

    fun listScans(): List<ScanSummaryResponse> =
        repository.findAll()
            .sortedByDescending { it.createdAt }
            .map { toSummary(it) }

    fun getScan(id: Long): ScanDetailsResponse {
        val scan = repository.findById(id)
            .orElseThrow { IllegalArgumentException("Scan not found: $id") }

        return ScanDetailsResponse(
            id = scan.id!!,
            domain = scan.domain,
            tool = scan.tool.name,
            status = scan.status.name,
            createdAt = scan.createdAt.toString(),
            startedAt = scan.startedAt?.toString(),
            finishedAt = scan.finishedAt?.toString(),
            subdomains = scan.subdomains,
            emails = scan.emails,
            rawOutput = scan.rawOutput
        )
    }

    fun deleteScan(id: Long) {
        if (!repository.existsById(id)) {
            throw IllegalArgumentException("Scan not found: $id")
        }
        repository.deleteById(id)
    }

    private fun toSummary(scan: Scan) = ScanSummaryResponse(
        id = scan.id!!,
        domain = scan.domain,
        tool = scan.tool,
        status = scan.status,
        createdAt = scan.createdAt,
        startedAt = scan.startedAt,
        finishedAt = scan.finishedAt,
        subdomainCount = scan.subdomains.size,
        emailCount = scan.emails.size
    )
}
