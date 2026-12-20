package com.ptbox.osint.controller

import com.ptbox.osint.dto.NewScanRequest
import com.ptbox.osint.dto.ScanDetailsResponse
import com.ptbox.osint.dto.ScanSummaryResponse
import com.ptbox.osint.service.ScanService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/scans")
@CrossOrigin(origins = ["*"])
class ScanController(
    private val scanService: ScanService
) {

    @PostMapping
    fun createScan(@Valid @RequestBody request: NewScanRequest): ResponseEntity<ScanSummaryResponse> =
        ResponseEntity.ok(scanService.createScan(request))

    @GetMapping
    fun listScans(): List<ScanSummaryResponse> =
        scanService.listScans()

    @GetMapping("/{id}")
    fun getScan(@PathVariable id: Long): ScanDetailsResponse =
        scanService.getScan(id)

    @DeleteMapping("/{id}")
    fun deleteScan(@PathVariable id: Long): ResponseEntity<Void> {
        scanService.deleteScan(id)
        return ResponseEntity.noContent().build()
    }
}
