/*
 * EntrantQRScanListScreen.kt
 *
 * This file is part of the View in our MVC architecture.
 * Here we display the QR scanner so the entrant can
 * scan a promotional QR Code and view campsite details.
 */

package com.example.campsitereservationsystem

import androidx.compose.runtime.Composable
import com.example.campsitereservationsystem.EntrantPath.QRCodeScannerScreen

@Composable
fun EntrantQRScanListScreen(
    onQRCodeScanned: (String) -> Unit,
    onBack: () -> Unit
) {
    // Here we reuse our QR scanner screen.
    QRCodeScannerScreen(
        onQRCodeScanned = onQRCodeScanned,
        onBack = onBack
    )
}