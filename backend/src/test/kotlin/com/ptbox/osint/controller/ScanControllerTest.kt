package com.ptbox.osint.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.ptbox.osint.dto.NewScanRequest
import com.ptbox.osint.dto.ScanDetailsResponse
import com.ptbox.osint.dto.ScanSummaryResponse
import com.ptbox.osint.service.ScanService
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import java.time.Instant

@WebMvcTest(ScanController::class)
class ScanControllerTest {

    @Autowired
    lateinit var mvc: MockMvc

    @Autowired
    lateinit var mapper: ObjectMapper

    @MockBean
    lateinit var service: ScanService

    @Test
    fun `listScans returns list`() {
        val s = ScanSummaryResponse(
            id = 1L,
            domain = "example.com",
            tool = com.ptbox.osint.model.ScanTool.THE_HARVESTER,
            status = com.ptbox.osint.model.ScanStatus.PENDING,
            createdAt = Instant.now(),
            startedAt = null,
            finishedAt = null,
            subdomainCount = 0,
            emailCount = 0
        )

        Mockito.`when`(service.listScans()).thenReturn(listOf(s))

        mvc.perform(get("/api/scans"))
            .andExpect(status().isOk)
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$[0].domain").value("example.com"))
    }

    @Test
    fun `getScan returns details`() {
        val d = ScanDetailsResponse(
            id = 2L,
            domain = "example.org",
            tool = "THE_HARVESTER",
            status = "SUCCESS",
            createdAt = Instant.now().toString(),
            startedAt = Instant.now().toString(),
            finishedAt = Instant.now().toString(),
            subdomains = listOf("a.example.org"),
            emails = listOf("x@example.org"),
            rawOutput = "raw"
        )

        Mockito.`when`(service.getScan(2L)).thenReturn(d)

        mvc.perform(get("/api/scans/2"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.domain").value("example.org"))
            .andExpect(jsonPath("$.subdomains[0]").value("a.example.org"))
    }

    @Test
    fun `deleteScan returns no content`() {
        Mockito.doNothing().`when`(service).deleteScan(3L)

        mvc.perform(delete("/api/scans/3"))
            .andExpect(status().isNoContent)

        Mockito.verify(service).deleteScan(3L)
    }

    @Test
    fun `createScan accepts request`() {
        val req = NewScanRequest(domain = "new.com", tool = com.ptbox.osint.model.ScanTool.THE_HARVESTER)
        val resp = ScanSummaryResponse(
            id = 5L,
            domain = "new.com",
            tool = com.ptbox.osint.model.ScanTool.THE_HARVESTER,
            status = com.ptbox.osint.model.ScanStatus.PENDING,
            createdAt = Instant.now(),
            startedAt = null,
            finishedAt = null,
            subdomainCount = 0,
            emailCount = 0
        )

        Mockito.`when`(service.createScan(req)).thenReturn(resp)

        mvc.perform(post("/api/scans")
            .contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(req)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(5))
            .andExpect(jsonPath("$.domain").value("new.com"))
    }
}
