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

    @Test
    fun numberedPresetsPreserveTheirByeDpiArguments() {
        val expectedArguments = listOf(
            "-s1 -o1 -Ar -o1 -At -f-1 -r1+s -As",
            "-o1 -o25+s -T3 -At",
            "-q1 -r25+s",
            "-d1 -s25+s -d30+s",
            "-s3+s -d20+s -s2 -d3",
            "-o1+s -d3+s -a2",
            "-f-1 --md5sig -r1+s -a2",
            "-o1 -a2",
        )

        expectedArguments.forEachIndexed { index, arguments ->
            val strategy = ConnectionStrategy.fromName("preset_${index + 1}")
            assertEquals(
                listOf("ciadpi") + arguments.split(" "),
                ByeDpiProxyCmdPreferences(strategy.arguments).args.toList(),
            )
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun unknownStrategyIsRejected() {
        ConnectionStrategy.fromName("unknown")
    }
}
