package com.consolelauncher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentsCodecTest {

    @Test
    fun `decode de string vazia retorna lista vazia`() {
        assertTrue(RecentsCodec.decode("").isEmpty())
        assertTrue(RecentsCodec.decode("   ").isEmpty())
    }

    @Test
    fun `encode e decode preservam pacote e timestamp`() {
        val entries = listOf(
            RecentEntry("com.exemplo.jogo", 1_700_000_000_000L),
            RecentEntry("com.exemplo.app", 1_700_000_500_000L)
        )
        val restored = RecentsCodec.decode(RecentsCodec.encode(entries))
        assertEquals(entries, restored)
    }

    @Test
    fun `decode ignora entradas corrompidas`() {
        val raw = "com.ok.jogo|1700000000000;lixo;com.sem.tempo|abc;|1700000000000"
        val decoded = RecentsCodec.decode(raw)
        assertEquals(1, decoded.size)
        assertEquals("com.ok.jogo", decoded.first().packageName)
    }

    @Test
    fun `push coloca o pacote no topo e remove duplicata`() {
        val existing = listOf(
            RecentEntry("a", 1L),
            RecentEntry("b", 2L),
            RecentEntry("c", 3L)
        )
        val updated = RecentsCodec.push(existing, "c", 10L)
        assertEquals(listOf("c", "a", "b"), updated.map { it.packageName })
        assertEquals(10L, updated.first().timestamp)
    }

    @Test
    fun `push respeita o limite maximo de itens`() {
        val full = (1..RecentsCodec.MAX_RECENTS).map { RecentEntry("pkg$it", it.toLong()) }
        val updated = RecentsCodec.push(full, "novo", 999L)
        assertEquals(RecentsCodec.MAX_RECENTS, updated.size)
        assertEquals("novo", updated.first().packageName)
    }
}
