package com.ptbox.osint.service

import com.ptbox.osint.dto.NewScanRequest
import com.ptbox.osint.model.Scan
import com.ptbox.osint.model.ScanStatus
import com.ptbox.osint.model.ScanTool
import com.ptbox.osint.repository.ScanRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito
import java.util.*

class ScanServiceTest {

    private val repository: ScanRepository = Mockito.mock(ScanRepository::class.java)

    private val runner: ScanRunner = object : ScanRunner {
        override fun supports(tool: ScanTool): Boolean {
            return tool == ScanTool.THE_HARVESTER
        }
        override fun runScan(scan: Scan): Scan {
            scan.status = ScanStatus.SUCCESS
            scan.startedAt = java.time.Instant.now()
            scan.finishedAt = java.time.Instant.now()
            scan.subdomains.add("a.example.com")
            scan.emails.add("test@example.com")
            return scan
        }
    }

    private val service = ScanService(repository, listOf(runner))

    @Test
    fun `createScan saves and returns summary`() {
        Mockito.`when`(repository.save(any(Scan::class.java))).thenAnswer { invocation ->
            val s = invocation.getArgument<Scan>(0)
            if (s.id == null) s.id = 123L
            s
        }

        val req = NewScanRequest(domain = "example.com", tool = ScanTool.THE_HARVESTER)

        val summary = service.createScan(req)

        assertEquals(123L, summary.id)
        assertEquals("example.com", summary.domain)
        assertEquals(ScanStatus.SUCCESS, summary.status)
        assertEquals(1, summary.subdomainCount)
        assertEquals(1, summary.emailCount)

        Mockito.verify(repository, Mockito.atLeast(2)).save(any(Scan::class.java))
    }

    @Test
    fun `deleteScan existing deletes`() {
        Mockito.`when`(repository.existsById(1L)).thenReturn(true)

        service.deleteScan(1L)

        Mockito.verify(repository).deleteById(1L)
    }

    @Test
    fun `deleteScan missing throws`() {
        Mockito.`when`(repository.existsById(2L)).thenReturn(false)

        val ex = assertThrows(IllegalArgumentException::class.java) {
            service.deleteScan(2L)
        }

        assertTrue(ex.message?.contains("Scan not found") ?: false)
    }

    @Test
    fun `getScan missing throws`() {
        Mockito.`when`(repository.findById(999L)).thenReturn(Optional.empty())

        val ex = assertThrows(IllegalArgumentException::class.java) {
            service.getScan(999L)
        }

        assertTrue(ex.message?.contains("Scan not found") ?: false)
    }
}
