package com.ptbox.osint.repository

import com.ptbox.osint.model.Scan
import org.springframework.data.jpa.repository.JpaRepository

interface ScanRepository : JpaRepository<Scan, Long>
