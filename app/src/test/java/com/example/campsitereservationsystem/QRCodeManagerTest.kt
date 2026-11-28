
/*
 * QRCodeManagerTest.kt
 * Here we test the generation and decoding of QR Codes.
 */

package com.example.campsitereservationsystem

import com.example.campsitereservationsystem.EntrantPath.QRCodeManager
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class QRCodeManagerTest {

    private lateinit var manager: QRCodeManager

    @Before
    fun setUp() {
        manager = QRCodeManager()
    }

    // US 02.02.01 - We check that each campsite has unique QR content.
    @Test
    fun testGenerateQRContent() {
        val qr1 = manager.generateContent("001")
        val qr2 = manager.generateContent("002")

        assertEquals("cypher://campsite/001", qr1)
        assertNotEquals(qr1, qr2)
    }

    // US 01.12.01 - We check that we get the correct campsite ID.
    @Test
    fun testDecodeQRCode() {
        val content = manager.generateContent("001")

        assertEquals("001", manager.decodeQRCode(content))
    }

    // We check that invalid QR Codes are rejected.
    @Test
    fun testInvalidQRCode() {
        assertNull(manager.decodeQRCode("invalid"))
        assertNull(manager.decodeQRCode("cypher://campsite/"))
    }
}
