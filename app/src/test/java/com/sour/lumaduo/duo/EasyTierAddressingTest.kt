// SPDX-License-Identifier: GPL-3.0-only
package com.sour.lumaduo.duo

import org.junit.Assert.assertEquals
import org.junit.Test

class EasyTierAddressingTest {
    @Test
    fun defaultDeviceAddressMapsToPcDotTwo() {
        assertEquals("10.0.0.2", EasyTierAddressing.hostIp("10.0.0.1"))
    }

    @Test
    fun deviceDotTwoMapsToPcDotOne() {
        assertEquals("10.126.126.1", EasyTierAddressing.hostIp("10.126.126.2"))
    }

    @Test
    fun cidrSuffixAndSpacesAreIgnored() {
        assertEquals("10.126.126.1", EasyTierAddressing.hostIp(" 10.126.126.2/24 "))
    }

    @Test
    fun otherLastOctetsMapToDotOne() {
        assertEquals("192.168.50.1", EasyTierAddressing.hostIp("192.168.50.20"))
    }

    @Test
    fun invalidAddressFallsBackToTheDefaultPair() {
        assertEquals("10.0.0.2", EasyTierAddressing.hostIp(""))
        assertEquals("10.0.0.2", EasyTierAddressing.hostIp("not-an-ip"))
        assertEquals("10.0.0.2", EasyTierAddressing.hostIp("10.0.0.999"))
    }

    @Test
    fun deviceFallbackSanitizesInvalidInput() {
        assertEquals("10.0.0.1", EasyTierAddressing.deviceIpOrFallback("  "))
        assertEquals("10.0.0.1", EasyTierAddressing.deviceIpOrFallback("10.0.0"))
        assertEquals("10.126.126.2", EasyTierAddressing.deviceIpOrFallback("10.126.126.2/24"))
    }
}
