package com.ptbox.osint.model

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "scan")
open class Scan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    open var id: Long? = null

    open var domain: String = ""

    @Enumerated(EnumType.STRING)
    open var tool: ScanTool = ScanTool.THE_HARVESTER

    @Enumerated(EnumType.STRING)
    open var status: ScanStatus = ScanStatus.PENDING

    open var createdAt: Instant = Instant.now()
    open var startedAt: Instant? = null
    open var finishedAt: Instant? = null

    @ElementCollection
    open var subdomains: MutableList<String> = mutableListOf()

    @ElementCollection
    open var emails: MutableList<String> = mutableListOf()

    @Lob
    open var rawOutput: String? = null
}
