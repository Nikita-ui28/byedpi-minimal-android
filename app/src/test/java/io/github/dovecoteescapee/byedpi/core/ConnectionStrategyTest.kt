package io.github.dovecoteescapee.byedpi.core

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class ConnectionStrategyTest {
    @Test
    fun autoUsesByeDpiNativeFallbackArguments() {
        val strategy = ConnectionStrategy.fromName("auto")

        assertArrayEquals(
            arrayOf("ciadpi", "--disorder", "1", "--auto=torst", "--tlsrec", "1+s"),
            ByeDpiProxyCmdPreferences(strategy.arguments).args,
        )
    }

    @Test
    fun manualStrategiesUseTheirSelectedArguments() {
        assertEquals(
            listOf("ciadpi", "--split", "1+s"),
            ByeDpiProxyCmdPreferences(ConnectionStrategy.fromName("split").arguments).args.toList(),
        )
        assertEquals(
            listOf("ciadpi", "--disorder", "1"),
            ByeDpiProxyCmdPreferences(ConnectionStrategy.fromName("disorder").arguments).args.toList(),
        )
        assertEquals(
            listOf("ciadpi", "--fake", "-1", "--ttl", "8"),
            ByeDpiProxyCmdPreferences(ConnectionStrategy.fromName("fake").arguments).args.toList(),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun unknownStrategyIsRejected() {
        ConnectionStrategy.fromName("unknown")
    }
}
