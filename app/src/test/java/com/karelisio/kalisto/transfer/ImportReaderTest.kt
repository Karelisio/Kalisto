package com.karelisio.kalisto.transfer

import com.karelisio.kalisto.exchange.ImportException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ImportReaderTest {

    @Test
    fun `lit sous la limite et refuse au-dela`() {
        val bytes = ByteArray(1000) { 'a'.code.toByte() }
        assertArrayEquals(bytes, ImportReader.readLimited(bytes.inputStream(), 1000))
        val e = assertThrows(ImportException::class.java) { ImportReader.readLimited(bytes.inputStream(), 999) }
        assertEquals("fichier trop volumineux (plus de 0 Mo)", e.message)
    }

    @Test
    fun `retire le BOM et refuse un fichier vide`() {
        assertEquals("{}", ImportReader.decode(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) + "{}".toByteArray()))
        assertThrows(ImportException::class.java) { ImportReader.decode(" \n".toByteArray()) }
    }
}
