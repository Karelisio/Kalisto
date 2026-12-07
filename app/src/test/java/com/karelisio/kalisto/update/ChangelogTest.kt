package com.karelisio.kalisto.update

import org.junit.Assert.assertEquals
import org.junit.Test

class ChangelogTest {

    @Test
    fun `titres, puces, gras, code et liens rendus en texte`() {
        val md = """
            ## 0.2.0

            - **Import** depuis la [version web](https://x)
            * Mise à jour `in-app`
            Corrections diverses.
        """.trimIndent()
        assertEquals(
            listOf(
                ChangelogLine.Heading("0.2.0"),
                ChangelogLine.Bullet("Import depuis la version web"),
                ChangelogLine.Bullet("Mise à jour in-app"),
                ChangelogLine.Paragraph("Corrections diverses."),
            ),
            Changelog.parse(md),
        )
    }

    @Test
    fun `changelog vide`() {
        assertEquals(emptyList<ChangelogLine>(), Changelog.parse("\n  \n"))
    }
}
