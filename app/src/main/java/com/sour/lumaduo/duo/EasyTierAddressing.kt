// SPDX-License-Identifier: GPL-3.0-only
package com.sour.lumaduo.duo

/**
 * The remote page treats the Android device and the PC as the two endpoints of a
 * /24 virtual network. The device keeps its configured address; the other endpoint
 * is derived instead of being hardcoded, so importing the PC config or switching
 * the device to .2 cannot leave the UI pointing at the device's own address.
 */
object EasyTierAddressing {
    private const val FALLBACK_DEVICE_IP = "10.0.0.1"
    private const val FALLBACK_HOST_IP = "10.0.0.2"

    fun hostIp(deviceIpv4: String): String {
        val address = deviceIpv4.trim().substringBefore('/').trim()
        val parts = address.split('.')
        if (parts.size != 4) return FALLBACK_HOST_IP
        val octets = parts.map { it.toIntOrNull()?.takeIf { value -> value in 0..255 } ?: return FALLBACK_HOST_IP }
        val hostLast = if (octets[3] == 1) 2 else 1
        return "${octets[0]}.${octets[1]}.${octets[2]}.$hostLast"
    }

    fun deviceIpOrFallback(deviceIpv4: String): String {
        val address = deviceIpv4.trim().substringBefore('/').trim()
        val parts = address.split('.')
        if (parts.size != 4) return FALLBACK_DEVICE_IP
        return if (parts.all { part -> part.toIntOrNull()?.let { it in 0..255 } == true }) {
            address
        } else {
            FALLBACK_DEVICE_IP
        }
    }
}
